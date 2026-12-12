package com.bonafide.orders.data.remote

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.room.withTransaction
import com.bonafide.orders.data.local.BonafideDatabase
import com.bonafide.orders.data.local.dao.BowlDao
import com.bonafide.orders.data.local.dao.OrderDao
import com.bonafide.orders.data.remote.api.ApiService
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.repository.SettingsRepository
import com.bonafide.orders.domain.repository.SyncRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room is the source of truth. Local changes are flagged isSynced=false and uploaded to the backend;
 * changes made elsewhere (other phones, or a fresh install) are downloaded with a cursor and merged into Room.
 * Conflict rule: the record with the newer updatedAt wins.
 */
@Singleton
class SyncRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val session: SessionStore,
    private val auth: AuthRepository,
    private val settings: SettingsRepository,
    private val database: BonafideDatabase,
    private val orderDao: OrderDao,
    private val bowlDao: BowlDao,
) : SyncRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var pollJob: Job? = null
    private val pushLock = Mutex()
    private val pullLock = Mutex()

    override val pendingCount: Flow<Int> =
        combine(orderDao.observeUnsyncedCount(), bowlDao.observeUnsyncedCount()) { a, b -> a + b }

    override suspend fun pushPending(): Boolean {
        if (!session.hasToken) return false
        return try {
            withTimeoutOrNull(PUSH_TIMEOUT_MS) { pushLock.withLock { pushAll() } } == true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun pushAll(): Boolean {
        var allDone = true
        for (o in orderDao.unsynced()) {
            val items = orderDao.itemsFor(o.id)
            if (call { api.putOrder(o.id, o.toDto(items)) }) orderDao.markSynced(o.id, o.updatedAt) else allDone = false
        }
        for (b in bowlDao.unsynced()) {
            if (call { api.putBatch(b.id, b.toDto()) }) bowlDao.markSynced(b.id, b.updatedAt) else allDone = false
        }
        if (auth.currentUser.value?.isAdmin == true) settings.syncReportEmails()
        return allDone
    }

    /**
     * true = the server accepted it. A rejected record (400/403/404/409...) is skipped so it cannot block the rest;
     * network problems and 401/408/429/5xx abort the whole push so it is retried later.
     */
    private suspend fun call(block: suspend () -> Unit): Boolean = try {
        block()
        true
    } catch (e: HttpException) {
        val code = e.code()
        if (code in 400..499 && code != 401 && code != 408 && code != 429) false else throw e
    }

    override suspend fun pullChanges(): Boolean {
        if (!session.hasToken) return false
        return try {
            pullLock.withLock {
                var cursor = session.cursor
                repeat(MAX_PAGES) {
                    val page = api.pull(cursor)
                    apply(page.orders, page.batches)
                    val advanced = page.cursor > cursor
                    cursor = maxOf(cursor, page.cursor)
                    session.cursor = cursor
                    if (!page.hasMore || !advanced) return true
                }
                true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun apply(
        orders: List<com.bonafide.orders.data.remote.dto.OrderDto>,
        batches: List<com.bonafide.orders.data.remote.dto.BatchDto>,
    ) {
        for (dto in orders) {
            val (order, items) = dto.toEntities() ?: continue
            database.withTransaction {
                val local = orderDao.updatedAt(order.id)
                if (local == null || order.updatedAt > local) {
                    orderDao.upsertOrder(order)
                    orderDao.deleteItems(order.id)
                    orderDao.insertItems(items)
                }
            }
        }
        for (dto in batches) {
            val batch = dto.toEntity()
            val local = bowlDao.updatedAt(batch.id)
            if (local == null || batch.updatedAt > local) bowlDao.upsert(batch)
        }
    }

    /** While the app is on screen: refresh profile, upload pending changes and download others' changes every 15s. */
    @Synchronized
    override fun startListening() {
        stopListening()
        pollJob = scope.launch {
            ProcessLifecycleOwner.get().lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (isActive) {
                    withContext(Dispatchers.IO) {
                        auth.refreshProfile()
                        pushPending()
                        pullChanges()
                    }
                    delay(POLL_MS)
                }
            }
        }
    }

    @Synchronized
    override fun stopListening() {
        pollJob?.cancel()
        pollJob = null
    }

    private companion object {
        const val POLL_MS = 15_000L
        const val PUSH_TIMEOUT_MS = 90_000L // a sleeping free server can take ~1 minute to wake up
        const val MAX_PAGES = 50
    }
}
