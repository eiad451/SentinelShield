package com.sentinel.shield

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.sentinel.shield.util.Constants
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SentinelApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        instance = this
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                Constants.CHANNEL_PROTECTION,
                getString(R.string.notification_channel_protection),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "حماية مستمرة في الخلفية"
                setShowBadge(false)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                Constants.CHANNEL_ALERTS,
                getString(R.string.notification_channel_alerts),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات عند اكتشاف تهديدات"
                enableVibration(true)
                setShowBadge(true)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                Constants.CHANNEL_SCAN,
                getString(R.string.notification_channel_scan),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "حالة فحص التطبيقات"
                setShowBadge(false)
            }
        )
    }

    companion object {
        lateinit var instance: SentinelApp
            private set
    }
}
