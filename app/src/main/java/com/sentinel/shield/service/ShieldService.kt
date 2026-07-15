package com.sentinel.shield.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import com.sentinel.shield.engine.ScanEngine
import com.sentinel.shield.data.repository.ShieldRepository
import com.sentinel.shield.notification.NotificationHelper
import com.sentinel.shield.util.Constants
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class ShieldService : Service() {

    @Inject lateinit var scanEngine: ScanEngine
    @Inject lateinit var repository: ShieldRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var scanJob: Job? = null
    private var uptimeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var startTime = 0L

    override fun onCreate() {
        super.onCreate()
        startTime = System.currentTimeMillis()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startShield()
            ACTION_STOP -> stopShield()
            ACTION_SCAN -> startScan()
        }
        return START_STICKY
    }

    private fun startShield() {
        notificationHelper.showProtectionNotification()
        startForeground(Constants.NOTIFICATION_ID_PROTECTION,
            createNotification())
        startUptimeTracking()
        startPeriodicScan()
    }

    private fun startPeriodicScan() {
        scanJob?.cancel()
        scanJob = scope.launch {
            while (isActive) {
                delay(Constants.SCAN_INTERVAL_MS)
                if (isActive) performScan()
            }
        }
    }

    private fun startUptimeTracking() {
        uptimeJob?.cancel()
        uptimeJob = scope.launch {
            while (isActive) {
                delay(60000)
                val uptime = (System.currentTimeMillis() - startTime) / 1000
                repository.updateUptime(uptime)
            }
        }
    }

    suspend fun performScan() {
        notificationHelper.showScanProgress(0, "بدء الفحص...")
        scanEngine.scanAllApps { progress, total, current ->
            notificationHelper.showScanProgress(progress, current)
        }
        val threats = repository.getRecentThreats(System.currentTimeMillis() - Constants.SCAN_INTERVAL_MS)
        notificationHelper.showScanComplete(threats)
        notificationHelper.removeScanNotification()
    }

    fun startScan() {
        scanJob?.cancel()
        scanJob = scope.launch {
            performScan()
        }
    }

    private fun stopShield() {
        scanJob?.cancel()
        uptimeJob?.cancel()
        notificationHelper.removeProtectionNotification()
        stopForeground(STOP_FOREGROUND_REMOVE)
        releaseWakeLock()
        stopSelf()
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SentinelShield:Wakelock"
        ).apply {
            acquire(60 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) it.release()
        }
    }

    private fun createNotification() =
        notificationHelper.showProtectionNotification()
        // Return the notification builder content

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.sentinel.shield.START"
        const val ACTION_STOP = "com.sentinel.shield.STOP"
        const val ACTION_SCAN = "com.sentinel.shield.SCAN"
    }
}
