package com.sentinel.shield.util

object Constants {
    const val CHANNEL_PROTECTION = "sentinel_protection"
    const val CHANNEL_ALERTS = "sentinel_alerts"
    const val CHANNEL_SCAN = "sentinel_scan"

    const val NOTIFICATION_ID_PROTECTION = 1001
    const val NOTIFICATION_ID_ALERT = 1002
    const val NOTIFICATION_ID_SCAN = 1003
    const val NOTIFICATION_ID_CONSENT = 1004

    const val PREFS_NAME = "sentinel_prefs"
    const val KEY_CONSENT = "user_consent"
    const val KEY_FIRST_LAUNCH = "first_launch"
    const val KEY_LAST_SCAN = "last_scan_time"
    const val KEY_THREAT_COUNT = "threat_count"
    const val KEY_PROTECTION_ENABLED = "protection_enabled"

    const val SCAN_INTERVAL_MS = 3600000L
    const val REAL_TIME_MONITOR = true

    const val APP_VERSION = "4.0"
    const val APP_AUTHOR = "eiad451"
    const val APP_COPYRIGHT = "© 2026 eiad451 — جميع الحقوق محفوظة"

    val SUSPICIOUS_PERMISSIONS = listOf(
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.INSTALL_PACKAGES",
        "android.permission.READ_SMS",
        "android.permission.SEND_SMS",
        "android.permission.RECORD_AUDIO",
        "android.permission.CAMERA",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION",
        "android.permission.READ_CONTACTS",
        "android.permission.READ_CALL_LOG",
        "android.permission.BIND_ACCESSIBILITY_SERVICE",
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.MANAGE_EXTERNAL_STORAGE"
    )

    val THREAT_SIGNATURES = mapOf(
        "com.any.antivirus" to "مضاد فيروسات مزيف",
        "com.clean.master" to "أداة تنظيف ضارة",
        "com.boost.speed" to "أداة تسريع مزيفة",
        "com.virus.cleaner" to "برنامج ضار",
        "com.security.free" to "برنامج أمان مزيف",
        "com.super.cleaner" to "أداة تنظيف ضارة",
        "com.phone.cleaner" to "أداة تنظيف مزيفة",
        "com.battery.saver" to "أداة توفير بطارية ضارة",
        "com.wifi.secure" to "أداة WiFi ضارة",
        "com.data.manager" to "أداة إدارة بيانات ضارة",
        "com.system.clean" to "أداة تنظيف النظام ضارة",
        "com.cooling.master" to "أداة تبريد مزيفة",
        "com.antivirus.free" to "مضاد فيروسات مزيف",
        "com.security.master" to "برنامج أمان مزيف",
        "com.phone.booster" to "أداة تسريع ضارة",
        "com.power.saver" to "أداة توفير طاقة ضارة",
        "com.network.secure" to "أداة شبكة ضارة",
        "com.ram.cleaner" to "أداة تنظيف رام ضارة",
        "com.cache.cleaner" to "أداة تنظيف كاش ضارة",
        "com.junk.cleaner" to "أداة تنظيف نفايات ضارة",
    )

    val MALICIOUS_CODE_PATTERNS = listOf(
        Regex("Process\\.su\\.exec"),
        Regex("Runtime\\.getRuntime\\(\\)\\.exec"),
        Regex("ProcessBuilder"),
        Regex("Superuser\\.getInstance"),
        Regex("system\\(\"su"),
        Regex("mount\\(\"remount"),
        Regex("chmod\\(\"777"),
        Regex("DexClassLoader"),
        Regex("PathClassLoader.*[.]dex"),
        Regex("dalvik\\.system\\.DexFile"),
        Regex("InvocationHandler.*Proxy"),
        Regex("Cipher\\.getInstance.*RSA"),
        Regex("SecretKeySpec.*\"AES\""),
        Regex("getDeviceId"),
        Regex("getSubscriberId"),
        Regex("getSimSerialNumber"),
        Regex("HttpURLConnection.*POST.*json"),
        Regex("SmsManager"),
        Regex("sendTextMessage"),
        Regex("ContentResolver.*delete.*sms"),
        Regex("MediaRecorder.*AudioSource"),
        Regex("Camera\\.open"),
        Regex("TelephonyManager.*listen"),
        Regex("PackageManager.*INSTALL_PACKAGES"),
        Regex("Settings\\.ACTION_REQUEST_INSTALL_PACKAGES"),
        Regex("startActivityForResult.*INSTALL"),
        Regex("Intent\\.ACTION_PACKAGE_ADDED"),
        Regex("abortBroadcast"),
        Regex("reflect\\.Method"),
        Regex("java\\.lang\\.reflect"),
        Regex("Class\\.forName"),
    )
}
