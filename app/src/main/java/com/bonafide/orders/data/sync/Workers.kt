package com.bonafide.orders.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.bonafide.orders.R
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.repository.SyncRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncScheduler @Inject constructor(@ApplicationContext private val context: Context) {
    private val workManager get() = WorkManager.getInstance(context)
    private val online = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    /** Called after every local change. Runs as soon as there is internet, retries with backoff. */
    fun requestSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(online)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork("sync-now", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    /** Safety net: tries to push anything still pending every 15 minutes. */
    fun schedulePeriodic() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(online)
            .build()
        workManager.enqueueUniquePeriodicWork("sync-periodic", ExistingPeriodicWorkPolicy.KEEP, request)
    }

    /** Admin phone: sync everything and notify "daily report ready" at 23:30 every night. */
    fun scheduleDailyReport() {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(LocalTime.of(23, 30))
        if (!next.isAfter(now)) next = next.plusDays(1)
        val request = PeriodicWorkRequestBuilder<DailyReportWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(Duration.between(now, next))
            .build()
        workManager.enqueueUniquePeriodicWork("daily-report", ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun cancelDailyReport() {
        workManager.cancelUniqueWork("daily-report")
    }
}

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: SyncRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val pushed = sync.pushPending()
        sync.pullChanges()
        return if (pushed) Result.success() else Result.retry()
    }
}

/**
 * Fallback for the daily report: uploads the day's data to the server and reminds the admin that the report is ready.
 * (The backend sends the actual e-mail; this keeps working if the server's mail is not configured.)
 */
@HiltWorker
class DailyReportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sync: SyncRepository,
    private val auth: AuthRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val user = withTimeoutOrNull(10_000) { auth.currentUser.filterNotNull().first() }
        if (user?.isAdmin != true) return Result.success()
        sync.pushPending()
        sync.pullChanges()
        Notifier.show(
            context = applicationContext,
            id = 7001,
            channel = Notifier.CHANNEL_REPORTS,
            title = applicationContext.getString(R.string.report_ready_title),
            body = applicationContext.getString(R.string.report_ready_body),
            extras = mapOf(Notifier.EXTRA_ROUTE to "reports"),
        )
        return Result.success()
    }
}
