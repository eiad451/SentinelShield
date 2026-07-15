package com.sentinel.shield.data.repository

import com.sentinel.shield.data.database.ShieldDao
import com.sentinel.shield.data.model.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShieldRepository @Inject constructor(
    private val dao: ShieldDao
) {
    val allApps: Flow<List<ScannedApp>> = dao.getAllApps()
    val threats: Flow<List<ScannedApp>> = dao.getThreats()
    val appCount: Flow<Int> = dao.getAppCount()
    val threatCount: Flow<Int> = dao.getThreatCount()
    val threatLogs: Flow<List<ThreatLog>> = dao.getAllThreatLogs()

    suspend fun getApp(pkg: String) = dao.getApp(pkg)
    suspend fun saveApp(app: ScannedApp) = dao.insertApp(app)
    suspend fun clearApps() = dao.clearApps()

    suspend fun logThreat(log: ThreatLog) = dao.insertThreatLog(log)
    suspend fun clearLogs() = dao.clearThreatLogs()

    suspend fun getStats(): ShieldStats {
        return dao.getStats() ?: ShieldStats().also { dao.insertStats(it) }
    }

    suspend fun updateStats(totalScans: Int? = null, threatsFound: Int? = null,
                            threatsBlocked: Int? = null, cleanApps: Int? = null,
                            uptime: Long? = null) {
        val stats = getStats()
        dao.insertStats(stats.copy(
            totalScans = totalScans ?: stats.totalScans,
            threatsFound = threatsFound ?: stats.threatsFound,
            threatsBlocked = threatsBlocked ?: stats.threatsBlocked,
            cleanApps = cleanApps ?: stats.cleanApps,
            uptimeSeconds = uptime ?: stats.uptimeSeconds
        ))
    }

    suspend fun incrementScans() = dao.incrementScans(System.currentTimeMillis())
    suspend fun incrementThreatsFound() = dao.incrementThreatsFound()
    suspend fun incrementThreatsBlocked() = dao.incrementThreatsBlocked()
    suspend fun incrementCleanApps() = dao.incrementCleanApps()
    suspend fun updateUptime(uptime: Long) = dao.updateUptime(uptime)
    suspend fun getRecentThreats(since: Long) = dao.getRecentThreats(since)
}
