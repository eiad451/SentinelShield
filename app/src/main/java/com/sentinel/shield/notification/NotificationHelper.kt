package com.sentinel.shield.notification

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.sentinel.shield.MainActivity
import com.sentinel.shield.R
import com.sentinel.shield.data.model.ThreatLevel
import com.sentinel.shield.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun showProtectionNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_PROTECTION)
            .setContentTitle("🛡️ SentinelShield نشط")
            .setContentText("الدرع الإلكتروني مفعل — تتم حماية جهازك الآن")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pi)
            .setSilent(true)
            .build()

        nm.notify(Constants.NOTIFICATION_ID_PROTECTION, notification)
    }

    fun showThreatAlert(appName: String, threatType: String, level: ThreatLevel) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_threats", true)
        }
        val pi = PendingIntent.getActivity(context, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val icon = when (level) {
            ThreatLevel.CRITICAL -> android.R.drawable.ic_dialog_alert
            ThreatLevel.HIGH -> android.R.drawable.stat_sys_warning
            else -> android.R.drawable.ic_dialog_info
        }

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ALERTS)
            .setContentTitle("🚨 تم اكتشاف تهديد!")
            .setContentText("$appName — $threatType")
            .setSmallIcon(icon)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("🔴 التطبيق: $appName\n⚠️ نوع التهديد: $threatType\n📊 مستوى الخطورة: ${level.label}\n\nاضغط لعرض التفاصيل"))
            .build()

        nm.notify(Constants.NOTIFICATION_ID_ALERT, notification)
    }

    fun showConsentNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("show_consent", true)
        }
        val pi = PendingIntent.getActivity(context, 2, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_SCAN)
            .setContentTitle("🔒 تفعيل الحماية المتقدمة")
            .setContentText("اضغط لتفعيل الحماية الكاملة لجهازك")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("مرحباً بك في SentinelShield!\n\n" +
                    "للحصول على حماية كاملة، يرجى تفعيل الدرع الإلكتروني.\n" +
                    "اضغط للموافقة على التفعيل والبدء في حماية جهازك."))
            .build()

        nm.notify(Constants.NOTIFICATION_ID_CONSENT, notification)
    }

    fun showScanProgress(progress: Int, current: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(context, 3, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_SCAN)
            .setContentTitle("🔍 فحص التطبيقات")
            .setContentText("$progress% — $current")
            .setSmallIcon(android.R.drawable.ic_menu_search)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setOngoing(true)
            .setProgress(100, progress, false)
            .build()

        nm.notify(Constants.NOTIFICATION_ID_SCAN, notification)
    }

    fun showScanComplete(threatsFound: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(context, 4, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val title = if (threatsFound > 0) "⚠️ تم العثور على $threatsFound تهديد"
        else "✅ الفحص كامل — جهازك آمن"

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_SCAN)
            .setContentTitle(title)
            .setContentText(if (threatsFound > 0) "اضغط لعرض التفاصيل" else "لا توجد تهديدات")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        nm.notify(Constants.NOTIFICATION_ID_SCAN, notification)
    }

    fun removeProtectionNotification() {
        nm.cancel(Constants.NOTIFICATION_ID_PROTECTION)
    }

    fun removeScanNotification() {
        nm.cancel(Constants.NOTIFICATION_ID_SCAN)
    }

    fun removeAlertNotification() {
        nm.cancel(Constants.NOTIFICATION_ID_ALERT)
    }
}
