package com.sentinel.shield.engine

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.sentinel.shield.data.model.ScannedApp
import com.sentinel.shield.data.model.ThreatLevel
import com.sentinel.shield.data.model.ThreatLog
import com.sentinel.shield.data.repository.ShieldRepository
import com.sentinel.shield.util.Constants
import com.sentinel.shield.util.getInstalledPackagesCompat
import com.sentinel.shield.util.getPackageInfoCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.jar.JarFile
import java.util.zip.ZipFile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: ShieldRepository,
    private val heuristicAnalyzer: HeuristicAnalyzer,
    private val aiAnalyzer: AIAnalyzer
) {
    private val pm = context.packageManager

    suspend fun scanAllApps(onProgress: (Int, Int, String) -> Unit = { _, _, _ -> }): ScanResult = withContext(Dispatchers.IO) {
        var threatsFound = 0
        var threatsBlocked = 0
        var cleanCount = 0
        val detectedThreats = mutableListOf<ThreatLog>()

        val packages = pm.getInstalledPackagesCompat(PackageManager.GET_PERMISSIONS or PackageManager.GET_SIGNATURES)
        val total = packages.size

        packages.forEachIndexed { index, pkgInfo ->
            val progress = ((index + 1) * 100) / total
            val appName = pm.getApplicationLabel(pkgInfo.applicationInfo)?.toString() ?: pkgInfo.packageName
            onProgress(progress, total, appName)

            val result = analyzePackage(pkgInfo)
            repository.saveApp(result)

            when {
                result.threatLevel == ThreatLevel.CRITICAL || result.threatLevel == ThreatLevel.HIGH -> {
                    threatsFound++
                    val log = ThreatLog(
                        packageName = result.packageName,
                        appName = result.appName,
                        threatType = result.threatType,
                        threatLevel = result.threatLevel,
                        action = if (result.threatLevel == ThreatLevel.CRITICAL) "حظر تلقائي" else "تنبيه"
                    )
                    detectedThreats.add(log)
                    repository.logThreat(log)
                    if (result.threatLevel == ThreatLevel.CRITICAL) {
                        threatsBlocked++
                        repository.incrementThreatsBlocked()
                    }
                    repository.incrementThreatsFound()
                }
                result.threatLevel == ThreatLevel.MEDIUM || result.threatLevel == ThreatLevel.LOW -> {
                    threatsFound++
                    repository.logThreat(ThreatLog(
                        packageName = result.packageName, appName = result.appName,
                        threatType = result.threatType, threatLevel = result.threatLevel,
                        action = "مراقبة"
                    ))
                    repository.incrementThreatsFound()
                }
                else -> {
                    cleanCount++
                    repository.incrementCleanApps()
                }
            }
        }

        repository.incrementScans()

        ScanResult(
            totalScanned = total,
            threatsFound = threatsFound,
            threatsBlocked = threatsBlocked,
            cleanApps = cleanCount,
            detectedThreats = detectedThreats
        )
    }

    suspend fun analyzePackage(pkgInfo: PackageInfo): ScannedApp {
        val appName = pm.getApplicationLabel(pkgInfo.applicationInfo)?.toString() ?: pkgInfo.packageName
        val perms = pkgInfo.requestedPermissions ?: emptyArray()
        val suspiciousPerms = perms.count { it in Constants.SUSPICIOUS_PERMISSIONS }

        var score = 0
        val signatures = mutableListOf<String>()
        var threatType = ""

        // 1. Signature check
        val pkg = pkgInfo.packageName
        Constants.THREAT_SIGNATURES.entries.firstOrNull { pkg.contains(it.key) }?.let {
            score += 40
            threatType = it.value
            signatures.add("Signature: ${it.value}")
        }

        // 2. Permission analysis
        score += suspiciousPerms * 5
        if (suspiciousPerms >= 3) {
            threatType = if (threatType.isEmpty()) "صلاحيات خطيرة" else "$threatType + صلاحيات خطيرة"
            signatures.add("Permissions: $suspiciousPerms suspicious")
        }

        // 3. Heuristic analysis
        val apkPath = pkgInfo.applicationInfo?.sourceDir ?: ""
        if (apkPath.isNotEmpty()) {
            val heuristicScore = heuristicAnalyzer.analyze(apkPath)
            score += heuristicScore
            if (heuristicScore >= 20) {
                threatType = if (threatType.isEmpty()) "سلوك مشبوه" else "$threatType + سلوك مشبوه"
                signatures.add("Heuristic: +$heuristicScore")
            }
        }

        // 4. AI analysis
        if (apkPath.isNotEmpty()) {
            val aiScore = aiAnalyzer.analyze(apkPath)
            score += aiScore
            if (aiScore >= 15) {
                threatType = if (threatType.isEmpty()) "تحليل AI" else "$threatType + AI"
                signatures.add("AI: +$aiScore")
            }
        }

        // 5. Install source check
        val installer = pm.getInstallerPackageName(pkg)
        if (installer == null && !isSystemApp(pkgInfo)) {
            score += 10
            signatures.add("Sideloaded: no installer")
        }
        if (installer == "com.android.vending" || installer == "com.google.android.feedback") {
            score -= 5
        }

        // Additional checks
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (pkgInfo.applicationInfo?.isCredentialEncryptedOutsidePolicy == true) {
                score += 5
            }
        }

        val threatLevel = when {
            score >= 50 -> ThreatLevel.CRITICAL
            score >= 35 -> ThreatLevel.HIGH
            score >= 20 -> ThreatLevel.MEDIUM
            score >= 10 -> ThreatLevel.LOW
            else -> ThreatLevel.SAFE
        }

        return ScannedApp(
            packageName = pkg,
            appName = appName,
            versionName = pkgInfo.versionName ?: "",
            versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION") pkgInfo.versionCode.toLong()
            },
            installTime = pkgInfo.firstInstallTime,
            threatLevel = threatLevel,
            threatType = threatType,
            score = score,
            permissions = perms.size,
            suspiciousPerms = suspiciousPerms,
            signatures = signatures.joinToString("; "),
            lastScanned = System.currentTimeMillis()
        )
    }

    private fun isSystemApp(pkgInfo: PackageInfo): Boolean {
        return pkgInfo.applicationInfo != null &&
                (pkgInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
    }

    data class ScanResult(
        val totalScanned: Int,
        val threatsFound: Int,
        val threatsBlocked: Int,
        val cleanApps: Int,
        val detectedThreats: List<ThreatLog>
    )
}
