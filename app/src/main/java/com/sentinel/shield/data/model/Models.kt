package com.sentinel.shield.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scanned_apps")
data class ScannedApp(
    @PrimaryKey val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val installTime: Long,
    val threatLevel: ThreatLevel,
    val threatType: String = "",
    val score: Int = 0,
    val permissions: Int = 0,
    val suspiciousPerms: Int = 0,
    val signatures: String = "",
    val lastScanned: Long = System.currentTimeMillis()
)

@Entity(tableName = "threat_log")
data class ThreatLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val appName: String,
    val threatType: String,
    val threatLevel: ThreatLevel,
    val action: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "shield_stats")
data class ShieldStats(
    @PrimaryKey val id: Int = 1,
    val totalScans: Int = 0,
    val threatsFound: Int = 0,
    val threatsBlocked: Int = 0,
    val cleanApps: Int = 0,
    val lastScanTime: Long = 0,
    val uptimeSeconds: Long = 0,
    val version: String = "4.0"
)

enum class ThreatLevel(val value: Int, val label: String) {
    SAFE(0, "آمن"),
    LOW(1, "منخفض"),
    MEDIUM(2, "متوسط"),
    HIGH(3, "مرتفع"),
    CRITICAL(4, "خطير");

    companion object {
        fun fromValue(v: Int) = entries.firstOrNull { it.value == v } ?: SAFE
    }
}

enum class ScanStatus {
    IDLE, SCANNING, COMPLETED, ERROR
}

data class ShieldState(
    val isActive: Boolean = false,
    val isScanning: Boolean = false,
    val scanProgress: Int = 0,
    val totalApps: Int = 0,
    val scannedApps: Int = 0,
    val threatsFound: Int = 0,
    val threatsBlocked: Int = 0,
    val status: ScanStatus = ScanStatus.IDLE,
    val currentApp: String = "",
    val uptimeSeconds: Long = 0,
    val hasConsent: Boolean = false
)
