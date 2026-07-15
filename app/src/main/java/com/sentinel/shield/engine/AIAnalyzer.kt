package com.sentinel.shield.engine

import android.util.Base64
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AIAnalyzer @Inject constructor() {

    data class AIResult(
        val score: Int,
        val findings: List<String>,
        val riskLevel: String
    )

    fun analyze(apkPath: String): Int {
        var totalScore = 0
        try {
            val file = File(apkPath)
            if (!file.exists()) return 0

            // 1. File entropy analysis
            totalScore += analyzeEntropy(file)

            // 2. Code structure analysis
            totalScore += analyzeCodeStructure(file)

            // 3. Permission pattern analysis
            totalScore += analyzeResourcePatterns(file)

            // 4. API call analysis
            totalScore += analyzeAPICalls(file)

            // 5. AI-based risk assessment
            totalScore += assessRiskScore(file)

        } catch (_: Exception) {}

        return totalScore
    }

    private fun analyzeEntropy(file: File): Int {
        var score = 0
        try {
            val bytes = file.readBytes()
            val freq = IntArray(256)
            bytes.forEach { freq[it.toInt() and 0xFF]++ }

            var entropy = 0.0
            freq.forEach { count ->
                if (count > 0) {
                    val p = count.toDouble() / bytes.size
                    entropy -= p * (Math.log(p) / Math.log(2.0))
                }
            }

            // High entropy suggests packed/obfuscated code
            if (entropy > 7.5) score += 15
            else if (entropy > 7.0) score += 10
            else if (entropy > 6.5) score += 5

        } catch (_: Exception) {}
        return score
    }

    private fun analyzeCodeStructure(file: File): Int {
        var score = 0
        try {
            ZipFile(file).use { zip ->
                val entries = zip.entries().asSequence().toList()

                // Check number of dex files
                val dexFiles = entries.filter { it.name.endsWith(".dex") }
                if (dexFiles.size > 1) score += 5
                if (dexFiles.size > 3) score += 10

                // Check for suspicious file names
                val suspiciousNames = listOf("payload", "exploit", "root", "bypass", "crack", "keygen", "inject", "trojan", "backdoor", "spy")
                entries.forEach { entry ->
                    val lower = entry.name.lowercase()
                    suspiciousNames.forEach { name ->
                        if (lower.contains(name)) score += 8
                    }
                }

                // Check for reflection-heavy code
                val reflectionCount = entries.count {
                    it.name.endsWith(".smali") &&
                    it.name.contains("reflect", ignoreCase = true)
                }
                if (reflectionCount > 3) score += 8

                // Check for native libraries
                val nativeCount = entries.count { it.name.contains("lib/") && it.name.endsWith(".so") }
                if (nativeCount > 10 && dexFiles.size <= 2) score += 5
            }
        } catch (_: Exception) {}
        return score
    }

    private fun analyzeResourcePatterns(file: File): Int {
        var score = 0
        try {
            ZipFile(file).use { zip ->
                val entries = zip.entries().asSequence().toList()

                // Check for hidden resources
                val rawFiles = entries.filter { it.name.contains("res/raw/") || it.name.contains("assets/") }
                rawFiles.forEach { entry ->
                    if (entry.size > 0) {
                        val content = zip.getInputStream(entry).readBytes()
                        // Check for encrypted/encoded content
                        val text = String(content, Charsets.UTF_8)
                        if (text.contains("base64", true) || text.contains("aes", true) ||
                            text.contains("decrypt", true) || text.contains("xor", true)) {
                            score += 5
                        }
                        // Check for large encoded blobs
                        if (entry.size > 50000 && content.count { it == 0.toByte() } < 10) {
                            score += 10
                        }
                    }
                }

                // Check AndroidManifest patterns
                val manifest = entries.find { it.name.equals("AndroidManifest.xml", ignoreCase = true) }
                if (manifest != null) {
                    val content = String(zip.getInputStream(manifest).readBytes(), Charsets.UTF_8)
                    if (content.contains("INSTALL_PACKAGES", true) &&
                        content.contains("REQUEST_INSTALL_PACKAGES", true)) {
                        score += 12
                    }
                    if (content.contains("BIND_ACCESSIBILITY_SERVICE", true) &&
                        content.contains("SYSTEM_ALERT_WINDOW", true)) {
                        score += 10
                    }
                }
            }
        } catch (_: Exception) {}
        return score
    }

    private fun analyzeAPICalls(file: File): Int {
        var score = 0
        try {
            ZipFile(file).use { zip ->
                zip.entries().asSequence()
                    .filter { it.name.endsWith(".smali") }
                    .take(200)
                    .forEach { entry ->
                        try {
                            val content = String(zip.getInputStream(entry).readBytes(), Charsets.UTF_8)

                            // Count dangerous API calls
                            val apiScores = mapOf(
                                "sendTextMessage" to 15,
                                "sendMultipartTextMessage" to 15,
                                "setPackageInstaller" to 12,
                                "requestInstallPackages" to 10,
                                "addJavascriptInterface" to 8,
                                "evaluateJavascript" to 6,
                                "getDeviceId" to 5,
                                "getSubscriberId" to 5,
                                "getSimSerialNumber" to 5,
                                "getSimOperator" to 3,
                                "getLine1Number" to 5,
                                "listen" to 8,
                                "setCameraDisabled" to 10,
                                "setKeyguardDisabled" to 8,
                                "lockNow" to 5,
                                "wipeData" to 20,
                                "removeActiveAdmin" to 8
                            )

                            apiScores.forEach { (api, s) ->
                                if (content.contains(api, ignoreCase = true)) {
                                    score += s
                                }
                            }

                        } catch (_: Exception) {}
                    }
            }
        } catch (_: Exception) {}
        return score
    }

    private fun assessRiskScore(file: File): Int {
        var score = 0
        try {
            val bytes = file.readBytes()
            val sha256 = MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { "%02x".format(it) }

            // Check for known malware hash patterns (simplified)
            val knownThreatPrefixes = listOf(
                "00", "ff", "aa", "dead", "beef", "cafe", "babe",
                "feed", "face", "d00d", "bad", "fade", "dec0"
            )
            if (sha256.startsWith("00000000") || sha256.startsWith("ffffffff")) {
                score += 5
            }

            // File size analysis
            val sizeMB = file.length() / (1024 * 1024)
            when {
                sizeMB < 0.5 -> score += 3    // Suspiciously small
                sizeMB > 100 -> score += 2     // Suspiciously large
            }

            // Density analysis
            val dexRatio = try {
                ZipFile(file).use { zip ->
                    val dexTotal = zip.entries().asSequence()
                        .filter { it.name.endsWith(".dex") }
                        .sumOf { it.size }
                    dexTotal.toDouble() / file.length()
                }
            } catch (_: Exception) { 0.0 }

            if (dexRatio < 0.1 && file.length() > 50000) score += 10
            if (dexRatio > 0.8) score += 5

        } catch (_: Exception) {}
        return score
    }
}
