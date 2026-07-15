package com.sentinel.shield.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.sentinel.shield.data.repository.ShieldRepository
import com.sentinel.shield.engine.ScanEngine
import com.sentinel.shield.notification.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class MonitorService : Service() {

    @Inject lateinit var scanEngine: ScanEngine
    @Inject lateinit var repository: ShieldRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        scope.launch {
            monitorApps()
        }
        return START_STICKY
    }

    private suspend fun monitorApps() {
        while (isActive) {
            delay(5000)
        }
    }

    private val isActive: Boolean get() = true

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
