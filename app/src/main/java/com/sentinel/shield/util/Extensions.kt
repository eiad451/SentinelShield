package com.sentinel.shield.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun PackageManager.getPackageInfoCompat(packageName: String, flags: Int = 0): PackageInfo? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION") getPackageInfo(packageName, flags)
        }
    } catch (e: Exception) { null }
}

fun Context.getInstalledPackagesCompat(flags: Int = 0): List<PackageInfo> {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(flags.toLong()))
    } else {
        @Suppress("DEPRECATION") packageManager.getInstalledPackages(flags)
    }
}

val Long.formattedSize: String
    get() {
        val bytes = this
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1048576 -> "%.1f KB".format(bytes / 1024.0)
            bytes < 1073741824 -> "%.1f MB".format(bytes / 1048576.0)
            else -> "%.2f GB".format(bytes / 1073741824.0)
        }
    }

val Long.formattedDate: String
    get() {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
        return sdf.format(Date(this))
    }

fun getAvailableStorage(): Long {
    return try {
        val stat = StatFs(Environment.getDataDirectory().path)
        stat.availableBlocksLong * stat.blockSizeLong
    } catch (e: Exception) { 0L }
}

fun getTotalStorage(): Long {
    return try {
        val stat = StatFs(Environment.getDataDirectory().path)
        stat.blockCountLong * stat.blockSizeLong
    } catch (e: Exception) { 0L }
}
