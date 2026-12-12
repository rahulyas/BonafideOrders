package com.bonafide.orders.data.repository

import androidx.room.withTransaction
import com.bonafide.orders.data.local.BonafideDatabase
import com.bonafide.orders.data.local.dao.BowlDao
import com.bonafide.orders.data.local.dao.MenuDao
import com.bonafide.orders.data.local.dao.OrderDao
import com.bonafide.orders.data.local.entity.BowlBatchEntity
import com.bonafide.orders.data.local.entity.OrderEntity
import com.bonafide.orders.data.mapper.toDomain
import com.bonafide.orders.data.mapper.toEntity
import com.bonafide.orders.data.sync.SyncScheduler
import com.bonafide.orders.domain.model.AppError
import com.bonafide.orders.domain.model.BatchSummary
import com.bonafide.orders.domain.model.BowlSize
import com.bonafide.orders.domain.model.MenuItem
import com.bonafide.orders.domain.model.Order
import com.bonafide.orders.domain.model.OrderItem
import com.bonafide.orders.domain.model.OrderStatus
import com.bonafide.orders.domain.model.Resource
import com.bonafide.orders.domain.repository.BowlRepository
import com.bonafide.orders.domain.repository.MenuRepository
import com.bonafide.orders.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuRepositoryImpl @Inject constructor(private val dao: MenuDao) : MenuRepository {
    override fun observeMenu(): Flow<List<MenuItem>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun seedIfEmpty() {
        if (dao.count() == 0) dao.insertAll(MenuSeed.items)
    }
}

private class BowlShortageException(val size: BowlSize, val available: Int) : Exception()

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val db: BonafideDatabase,
    private val orderDao: OrderDao,
    private val bowlDao: BowlDao,
    private val scheduler: SyncScheduler,
) : OrderRepository {

    override fun observeOrders(): Flow<List<Order>> = orderDao.observeAll().map { l -> l.map { it.toDomain() } }

    override fun observeOrdersBetween(from: Long, to: Long): Flow<List<Order>> =
        orderDao.observeBetween(from, to).map { l -> l.map { it.toDomain() } }

    override fun observeOrder(id: String): Flow<Order?> = orderDao.observe(id).map { it?.toDomain() }

    override suspend fun placeOrder(
        customerName: String,
        items: List<OrderItem>,
        createdBy: String,
        createdByName: String,
    ): Resource<Order> = safeTx {
        val now = System.currentTimeMillis()
        val counts = bowlCounts(items)
        ensureStock(counts[BowlSize.BIG] ?: 0, counts[BowlSize.SMALL] ?: 0)

        val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val entity = OrderEntity(
            id = UUID.randomUUID().toString(),
            orderNumber = orderDao.countSince(startOfDay) + 1,
            customerName = customerName,
            status = OrderStatus.PENDING,
            createdBy = createdBy,
            createdByName = createdByName,
            createdAt = now,
            updatedAt = now,
        )
        orderDao.upsertOrder(entity)
        orderDao.insertItems(items.map { it.toEntity(entity.id) })
        orderDao.get(entity.id)!!.toDomain()
    }

    override suspend fun updateOrderItems(orderId: String, items: List<OrderItem>): Resource<Order> = safeTx {
        val existing = orderDao.get(orderId) ?: error("Order not found")
        // Only the extra bowls need to be in stock.
        val oldCounts = bowlCounts(existing.items.map { it.toDomain() })
        val newCounts = bowlCounts(items)
        ensureStock(
            (newCounts[BowlSize.BIG] ?: 0) - (oldCounts[BowlSize.BIG] ?: 0),
            (newCounts[BowlSize.SMALL] ?: 0) - (oldCounts[BowlSize.SMALL] ?: 0),
        )
        orderDao.deleteItems(orderId)
        orderDao.insertItems(items.map { it.toEntity(orderId) })
        orderDao.upsertOrder(existing.order.copy(updatedAt = System.currentTimeMillis(), isSynced = false))
        orderDao.get(orderId)!!.toDomain()
    }

    override suspend fun updateStatus(orderId: String, status: OrderStatus) {
        orderDao.updateStatus(orderId, status, System.currentTimeMillis())
        scheduler.requestSync()
    }

    private fun bowlCounts(items: List<OrderItem>): Map<BowlSize, Int> =
        items.filter { it.bowlSize != null }
            .groupBy { it.bowlSize!! }
            .mapValues { (_, v) -> v.sumOf { it.quantity } }

    private suspend fun ensureStock(needBig: Int, needSmall: Int) {
        if (needBig <= 0 && needSmall <= 0) return
        val batch = bowlDao.activeBatch()
            ?: throw BowlShortageException(if (needBig > 0) BowlSize.BIG else BowlSize.SMALL, 0)
        val used = bowlDao.usageFor(batch.id)
        val bigLeft = batch.bigTotal - (used?.bigUsed ?: 0)
        val smallLeft = batch.smallTotal - (used?.smallUsed ?: 0)
        if (needBig > bigLeft) throw BowlShortageException(BowlSize.BIG, bigLeft.coerceAtLeast(0))
        if (needSmall > smallLeft) throw BowlShortageException(BowlSize.SMALL, smallLeft.coerceAtLeast(0))
    }

    private suspend fun safeTx(block: suspend () -> Order): Resource<Order> = try {
        val order = db.withTransaction { block() }
        scheduler.requestSync()
        Resource.Success(order)
    } catch (e: BowlShortageException) {
        Resource.Error(AppError.BowlShortage(e.size, e.available))
    } catch (e: Exception) {
        Resource.Error(AppError.Unknown(e.message))
    }
}

@Singleton
class BowlRepositoryImpl @Inject constructor(
    private val db: BonafideDatabase,
    private val dao: BowlDao,
    private val scheduler: SyncScheduler,
) : BowlRepository {

    override fun observeSummaries(): Flow<List<BatchSummary>> =
        combine(dao.observeAll(), dao.observeUsage()) { batches, usage ->
            val byId = usage.associateBy { it.batchId }
            batches.map { b ->
                BatchSummary(b.toDomain(), byId[b.id]?.bigUsed ?: 0, byId[b.id]?.smallUsed ?: 0)
            }
        }

    override suspend fun startNewBatch(big: Int, small: Int, createdBy: String) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            dao.closeActive(now)
            dao.upsert(
                BowlBatchEntity(
                    id = UUID.randomUUID().toString(),
                    bigTotal = big,
                    smallTotal = small,
                    createdAt = now,
                    closedAt = null,
                    createdBy = createdBy,
                    updatedAt = now,
                )
            )
        }
        scheduler.requestSync()
    }
}
