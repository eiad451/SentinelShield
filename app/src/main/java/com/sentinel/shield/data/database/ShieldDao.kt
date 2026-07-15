package com.sentinel.shield.data.database

import androidx.room.*
import com.sentinel.shield.data.model.ScannedApp
import com.sentinel.shield.data.model.ThreatLog
import com.sentinel.shield.data.model.ThreatLevel
import com.sentinel.shield.data.model.ShieldStats
import kotlinx.coroutines.flow.Flow

@Dao
interface ShieldDao {
    @Query("SELECT * FROM scanned_apps ORDER BY lastScanned DESC")
    fun getAllApps(): Flow<List<ScannedApp>>

    @Query("SELECT * FROM scanned_apps WHERE threatLevel >= :level ORDER BY score DESC")
    fun getThreats(level: Int = ThreatLevel.HIGH.value): Flow<List<ScannedApp>>

    @Query("SELECT * FROM scanned_apps WHERE packageName = :pkg")
    suspend fun getApp(pkg: String): ScannedApp?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: ScannedApp)

    @Query("DELETE FROM scanned_apps")
    suspend fun clearApps()

    @Query("SELECT COUNT(*) FROM scanned_apps")
    fun getAppCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scanned_apps WHERE threatLevel >= :level")
    fun getThreatCount(level: Int = ThreatLevel.MEDIUM.value): Flow<Int>

    @Query("SELECT * FROM threat_log ORDER BY timestamp DESC")
    fun getAllThreatLogs(): Flow<List<ThreatLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreatLog(log: ThreatLog)

    @Query("DELETE FROM threat_log")
    suspend fun clearThreatLogs()

    @Query("SELECT * FROM shield_stats WHERE id = 1")
    suspend fun getStats(): ShieldStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: ShieldStats)

    @Query("UPDATE shield_stats SET totalScans = totalScans + 1, lastScanTime = :time")
    suspend fun incrementScans(time: Long)

    @Query("UPDATE shield_stats SET threatsFound = threatsFound + 1 WHERE id = 1")
    suspend fun incrementThreatsFound()

    @Query("UPDATE shield_stats SET threatsBlocked = threatsBlocked + 1 WHERE id = 1")
    suspend fun incrementThreatsBlocked()

    @Query("UPDATE shield_stats SET cleanApps = cleanApps + 1 WHERE id = 1")
    suspend fun incrementCleanApps()

    @Query("UPDATE shield_stats SET uptimeSeconds = :uptime WHERE id = 1")
    suspend fun updateUptime(uptime: Long)

    @Query("SELECT COUNT(*) FROM threat_log WHERE timestamp > :since")
    suspend fun getRecentThreats(since: Long): Int
}
