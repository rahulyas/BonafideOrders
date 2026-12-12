package com.bonafide.orders

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.bonafide.orders.data.sync.Notifier
import com.bonafide.orders.data.sync.SyncScheduler
import com.bonafide.orders.domain.model.Role
import com.bonafide.orders.domain.repository.AuthRepository
import com.bonafide.orders.domain.repository.SyncRepository
import com.bonafide.orders.domain.usecase.SeedMenuUseCase
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class BonafideApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var seedMenu: SeedMenuUseCase
    @Inject lateinit var auth: AuthRepository
    @Inject lateinit var sync: SyncRepository
    @Inject lateinit var scheduler: SyncScheduler

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        Notifier.createChannels(this)
        appScope.launch(Dispatchers.IO) { seedMenu() }

        // Start/stop everything that depends on being signed in (and on the role).
        appScope.launch {
            auth.currentUser
                .map { it?.uid to it?.role }
                .distinctUntilChanged()
                .collect { (uid, role) ->
                    val messaging = FirebaseMessaging.getInstance()
                    FirebaseCrashlytics.getInstance().setUserId(uid.orEmpty())
                    if (uid == null) {
                        sync.stopListening()
                        scheduler.cancelDailyReport()
                        messaging.unsubscribeFromTopic(ADMIN_TOPIC)
                    } else {
                        sync.startListening()
                        scheduler.schedulePeriodic()
                        scheduler.requestSync()
                        if (role == Role.ADMIN) {
                            // The backend pushes "new order" to this topic.
                            messaging.subscribeToTopic(ADMIN_TOPIC)
                            scheduler.scheduleDailyReport()
                        } else {
                            messaging.unsubscribeFromTopic(ADMIN_TOPIC)
                            scheduler.cancelDailyReport()
                        }
                    }
                }
        }
    }

    private companion object {
        const val ADMIN_TOPIC = "admin"
    }
}
