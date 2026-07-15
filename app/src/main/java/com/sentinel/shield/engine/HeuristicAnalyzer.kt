package com.sentinel.shield.engine

import com.sentinel.shield.util.Constants
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HeuristicAnalyzer @Inject constructor() {

    fun analyze(apkPath: String): Int {
        var score = 0
        try {
            val file = File(apkPath)
            if (!file.exists() || !file.name.endsWith(".apk")) return 0

            ZipFile(file).use { zip ->
                val entries = zip.entries().asSequence().toList()

                // Check for suspicious files
                val hasDex = entries.any { it.name.endsWith(".dex") }
                val hasNativeLib = entries.any { it.name.contains("lib/") }
                val hasReflection = entries.any { it.name.contains("reflect") }

                if (!hasDex) score += 15

                // Scan manifest and smali files
                entries.filter { it.name.endsWith(".xml") || it.name.endsWith(".smali") }
                    .take(50)
                    .forEach { entry ->
                        try {
                            val content = zip.getInputStream(entry).readBytes()
                                .toString(Charsets.UTF_8)
                            score += analyzeContent(content, entry.name)
                        } catch (_: Exception) {}
                    }

                // Scan for specific patterns in all entries
                entries.filter { e ->
                    e.name.endsWith(".xml") || e.name.endsWith(".smali") ||
                    e.name.endsWith(".json") || e.name.endsWith(".html")
                }.take(100).forEach { entry ->
                    try {
                        val content = zip.getInputStream(entry).readBytes()
                            .toString(Charsets.UTF_8)
                        Constants.MALICIOUS_CODE_PATTERNS.forEach { pattern ->
                            if (pattern.containsMatchIn(content)) {
                                score += 10
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {}

        return score
    }

    private fun analyzeContent(content: String, name: String): Int {
        var s = 0

        // Check for obfuscated code
        if (content.contains("a.a.a") || content.contains("b.b.b") ||
            content.contains("Class.forName") || content.contains("Ljava.lang.reflect")) {
            s += 8
        }

        // Check for dynamic class loading (common in malware)
        if (content.contains("DexClassLoader") || content.contains("PathClassLoader")) {
            s += 12
        }

        // Check for native code abuse
        if (content.contains("Runtime.getRuntime") && content.contains("exec")) {
            s += 10
        }

        // Check for SMS intercepting
        if (content.contains("android.provider.Telephony.SMS_RECEIVED")) {
            s += 15
        }
        if (content.contains("content://sms") || content.contains("content://mms-sms")) {
            s += 10
        }

        // Check for call recording
        if (content.contains("MediaRecorder") && content.contains("VOICE_CALL")) {
            s += 15
        }
        if (content.contains("AudioSource.VOICE_UPLINK") || content.contains("AudioSource.VOICE_DOWNLINK")) {
            s += 20
        }

        // Check for accessibility abuse
        if (content.contains("AccessibilityService") && content.contains("performGlobalAction")) {
            s += 10
        }

        // Check for overlay attacks
        if (content.contains("TYPE_SYSTEM_OVERLAY") || content.contains("TYPE_APPLICATION_OVERLAY")) {
            s += 8
        }

        // Check for background location
        if (content.contains("ACCESS_BACKGROUND_LOCATION")) {
            s += 5
        }

        // Check for device admin abuse
        if (content.contains("android.app.admin.DeviceAdminReceiver")) {
            s += 5
        }

        return s
    }
}
