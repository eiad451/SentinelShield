package com.sentinel.shield.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import com.sentinel.shield.engine.ScanEngine
import com.sentinel.shield.notification.NotificationHelper
import com.sentinel.shield.util.Constants
import com.sentinel.shield.util.getPackageInfoCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ShieldAccessibilityService : AccessibilityService() {

    @Inject lateinit var scanEngine: ScanEngine
    @Inject lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val monitoredPackages = mutableSetOf<String>()

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                    AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            notificationTimeout = 100
        }
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.packageName == null) return
        val pkg = event.packageName.toString()

        if (pkg == packageName) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                if (pkg !in monitoredPackages) {
                    monitoredPackages.add(pkg)
                    scope.launch {
                        analyzeForegroundApp(pkg)
                    }
                }
            }
        }
    }

    private suspend fun analyzeForegroundApp(pkg: String) {
        try {
            val pkgInfo = packageManager.getPackageInfoCompat(pkg)
            if (pkgInfo != null) {
                val result = scanEngine.analyzePackage(pkgInfo)
                if (result.threatLevel.value >= 3) {
                    notificationHelper.showThreatAlert(
                        result.appName, result.threatType, result.threatLevel
                    )
                }
            }
        } catch (_: Exception) {}
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        monitoredPackages.clear()
        super.onDestroy()
    }
}
