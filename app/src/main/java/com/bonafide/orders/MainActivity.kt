package com.bonafide.orders

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bonafide.orders.data.sync.Notifier
import com.bonafide.orders.domain.model.ThemeMode
import com.bonafide.orders.presentation.navigation.AppRoot
import com.bonafide.orders.presentation.navigation.MainViewModel
import com.bonafide.orders.presentation.theme.BonafideTheme
import dagger.hilt.android.AndroidEntryPoint

// AppCompatActivity (not ComponentActivity) so the in-app Hindi/English switch works on every Android version.
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    /** Deep link from a notification: "order/{id}" or "reports". */
    private var launchRoute by mutableStateOf<String?>(null)

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* nothing to do either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        launchRoute = routeFrom(intent)
        askNotificationPermission()

        setContent {
            val vm: MainViewModel = hiltViewModel()
            val theme by vm.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            BonafideTheme(theme) {
                AppRoot(launchRoute = launchRoute, onLaunchRouteHandled = { launchRoute = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeFrom(intent)?.let { launchRoute = it }
    }

    private fun routeFrom(intent: Intent?): String? {
        intent ?: return null
        intent.getStringExtra(Notifier.EXTRA_ORDER_ID)?.let { return "order/$it" }
        return intent.getStringExtra(Notifier.EXTRA_ROUTE)
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
