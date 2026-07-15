package com.sentinel.shield.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Build
import com.sentinel.shield.engine.ScanEngine
import com.sentinel.shield.notification.NotificationHelper
import com.sentinel.shield.util.getPackageInfoCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PackageReceiver : BroadcastReceiver() {

    @Inject lateinit var scanEngine: ScanEngine
    @Inject lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        val pkg = intent.data?.schemeSpecificPart ?: return

        when (intent.action) {
            Intent.ACTION_PACKAGE_ADDED -> {
                if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return
                scope.launch {
                    val pkgInfo = context.packageManager.getPackageInfoCompat(pkg)
                    if (pkgInfo != null) {
                        val result = scanEngine.analyzePackage(pkgInfo)
                        if (result.threatLevel.value >= 3) {
                            notificationHelper.showThreatAlert(
                                result.appName, result.threatType, result.threatLevel
                            )
                        }
                    }
                }
            }
            Intent.ACTION_PACKAGE_REMOVED -> {
                // Clean up data
            }
        }
    }
}
