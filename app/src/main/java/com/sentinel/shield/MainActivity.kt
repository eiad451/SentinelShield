package com.sentinel.shield

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.sentinel.shield.data.database.ShieldDatabase
import com.sentinel.shield.data.model.*
import com.sentinel.shield.data.repository.ShieldRepository
import com.sentinel.shield.engine.ScanEngine
import com.sentinel.shield.notification.NotificationHelper
import com.sentinel.shield.service.ShieldService
import com.sentinel.shield.ui.screens.ConsentScreen
import com.sentinel.shield.ui.screens.MainScreen
import com.sentinel.shield.ui.theme.SentinelShieldTheme
import com.sentinel.shield.util.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var scanEngine: ScanEngine
    @Inject lateinit var notificationHelper: NotificationHelper

    private lateinit var repository: ShieldRepository
    private var shieldState by mutableStateOf(ShieldState())
    private var threats by mutableStateOf<List<ScannedApp>>(emptyList())
    private var stats by mutableStateOf(ShieldStats())
    private var hasConsent by mutableStateOf(false)
    private var showConsent by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* handled in checkPermissions */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = ShieldDatabase.getInstance(this)
        repository = ShieldRepository(db.shieldDao())

        hasConsent = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
            .getBoolean(Constants.KEY_CONSENT, false)

        showConsent = intent?.getBooleanExtra("show_consent", false) == true || !hasConsent

        setContent {
            SentinelShieldTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (!hasConsent || showConsent) {
                        ConsentScreen(
                            onAccept = {
                                grantConsent()
                                showConsent = false
                            },
                            onDecline = {
                                showConsent = false
                            }
                        )
                    } else {
                        MainScreen(
                            state = shieldState,
                            threats = threats,
                            stats = stats,
                            onStartScan = { startScan() },
                            onToggleProtection = { toggleProtection() },
                            onOpenThreat = { /* show details */ },
                            onRequestPermissions = { requestAllPermissions() },
                            hasConsent = hasConsent
                        )
                    }
                }
            }
        }

        if (hasConsent) {
            startShieldService()
            loadData()
        } else {
            notificationHelper.showConsentNotification()
        }
    }

    private fun grantConsent() {
        hasConsent = true
        getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putBoolean(Constants.KEY_CONSENT, true)
            .putBoolean(Constants.KEY_FIRST_LAUNCH, false)
            .apply()

        requestAllPermissions()
        startShieldService()
        loadData()
    }

    private fun requestAllPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = android.net.Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }

        if (permissions.isNotEmpty()) {
            permissionLauncher.launch(permissions.toTypedArray())
        }

        // Request battery optimization exemption
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = getSystemService(POWER_SERVICE) as android.os.PowerManager
            if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = android.net.Uri.parse("package:$packageName")
                }
                try { startActivity(intent) } catch (_: Exception) {}
            }
        }
    }

    private fun startShieldService() {
        val intent = Intent(this, ShieldService::class.java).apply {
            action = ShieldService.ACTION_START
        }
        startForegroundService(intent)
        shieldState = shieldState.copy(isActive = true)
    }

    private fun stopShieldService() {
        val intent = Intent(this, ShieldService::class.java).apply {
            action = ShieldService.ACTION_STOP
        }
        startService(intent)
        shieldState = shieldState.copy(isActive = false)
    }

    private fun startScan() {
        shieldState = shieldState.copy(isScanning = true, scanProgress = 0)
        notificationHelper.showScanProgress(0, "بدء الفحص...")

        lifecycleScope.launch {
            scanEngine.scanAllApps { progress, total, current ->
                shieldState = shieldState.copy(
                    scanProgress = progress,
                    totalApps = total,
                    scannedApps = (progress * total / 100),
                    currentApp = current
                )
                notificationHelper.showScanProgress(progress, current)
            }

            loadData()
            shieldState = shieldState.copy(isScanning = false)
            notificationHelper.showScanComplete(stats.threatsFound)
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                shieldState = shieldState.copy(
                    uptimeSeconds = stats.uptimeSeconds
                )
            } catch (_: Exception) {}
        }
        collectData()
    }

    private fun collectData() {
        lifecycleScope.launch {
            repository.threats.collect { t ->
                threats = t
            }
        }
        lifecycleScope.launch {
            repository.appCount.collect {}
        }
        lifecycleScope.launch {
            repository.threatCount.collect {}
        }
        lifecycleScope.launch {
            stats = repository.getStats()
        }
    }

    private fun toggleProtection() {
        if (shieldState.isActive) {
            stopShieldService()
        } else {
            startShieldService()
        }
    }
}
