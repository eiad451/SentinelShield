package com.sentinel.shield.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionGuard @Inject constructor(
    @ApplicationContext private val context: Context
) {
    data class PermissionInfo(
        val name: String,
        val granted: Boolean,
        val required: Boolean,
        val description: String
    )

    fun checkAllPermissions(): List<PermissionInfo> {
        return listOf(
            PermissionInfo("POST_NOTIFICATIONS",
                hasPermission(android.Manifest.permission.POST_NOTIFICATIONS),
                true, "للإشعارات والتحذيرات الأمنية"),
            PermissionInfo("FOREGROUND_SERVICE",
                true, true, "للتشغيل في الخلفية"),
            PermissionInfo("BATTERY_OPTIMIZATIONS",
                !isBatteryOptimizationEnabled(), true, "لضمان عدم إيقاف الخدمة"),
            PermissionInfo("SYSTEM_ALERT_WINDOW",
                canDrawOverlays(), false, "لإظهار التحذيرات العاجلة"),
            PermissionInfo("ACCESSIBILITY_SERVICE",
                isAccessibilityServiceEnabled(), false, "لمراقبة التطبيقات"),
            PermissionInfo("USAGE_STATS",
                hasUsageStatsPermission(), false, "لإحصائيات الاستخدام"),
            PermissionInfo("INSTALL_PACKAGES",
                hasPermission(android.Manifest.permission.REQUEST_INSTALL_PACKAGES),
                false, "لمنع تثبيت التطبيقات الضارة"),
            PermissionInfo("MANAGE_EXTERNAL_STORAGE",
                isExternalStorageManager(), false, "لفحص ملفات التخزين"),
        )
    }

    private fun hasPermission(perm: String): Boolean {
        return ContextCompat.checkSelfPermission(context, perm) ==
                PackageManager.PERMISSION_GRANTED
    }

    private fun isBatteryOptimizationEnabled(): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        return powerManager?.isIgnoringBatteryOptimizations(context.packageName) == false
    }

    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else true
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val service = "${context.packageName}/.service.ShieldAccessibilityService"
        return try {
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
            enabledServices?.contains(service) == true
        } catch (_: Exception) { false }
    }

    private fun hasUsageStatsPermission(): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? android.app.AppOpsManager
            val mode = appOps?.checkOpNoThrow(
                android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), context.packageName
            )
            mode == android.app.AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) { false }
    }

    private fun isExternalStorageManager(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            hasPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    fun getConsentText(): String {
        return "بموافقتي، أسمح لـ SentinelShield بـ:\n\n" +
            "🛡️ فحص جميع التطبيقات المثبتة بشكل دوري\n" +
            "🔍 مراقبة سلوك التطبيقات في الخلفية\n" +
            "🚫 حظر التطبيقات الضارة تلقائياً\n" +
            "📊 تحليل التهديدات بالذكاء الاصطناعي\n" +
            "🔔 إرسال إشعارات فورية عند اكتشاف خطر\n\n" +
            "🔒 جميع التحليلات تتم محلياً على الجهاز ولا تشارك البيانات"
    }

    companion object {
        const val PERMISSION_REQUEST_CODE = 100
        const val OVERLAY_REQUEST_CODE = 101
        const val BATTERY_REQUEST_CODE = 102
    }
}
