package com.roytech.roadguard.usage

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Process
import androidx.core.content.ContextCompat

data class AppUsage(
    val name: String,
    val packageName: String,
    val rxBytes: Long,
    val txBytes: Long
) {
    val totalBytes get() = rxBytes + txBytes
}

object UsageStatsHelper {

    // Check if the user has granted Usage Access permission
    fun hasUsagePermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    // Fetch usage for the current day (Wi-Fi + Mobile combined)
    fun getTodayUsage(context: Context): List<AppUsage> {
        if (!hasUsagePermission(context)) return emptyList()

        val networkStatsManager = context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
        val pm = context.packageManager
        val usageList = mutableListOf<AppUsage>()

        // Get all installed apps
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN, null)
        intent.addCategory(android.content.Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, 0)

        val startOfDay = System.currentTimeMillis() - (24 * 60 * 60 * 1000) // Last 24 hours
        val endOfDay = System.currentTimeMillis()

        resolveInfos.forEach { info ->
            val pkg = info.activityInfo.packageName
            var totalRx = 0L
            var totalTx = 0L

            try {
                // Wi-Fi Stats
                val wifiStats = networkStatsManager.queryDetailsForUid(
                    ConnectivityManager.TYPE_WIFI, null, startOfDay, endOfDay, android.os.Process.myUid() // Actually query per UID
                )
                // Note: Querying per specific package requires getting the UID first.
                val uid = pm.getApplicationInfo(pkg, 0).uid
                
                val statsWifi = networkStatsManager.queryDetailsForUid(
                    ConnectivityManager.TYPE_WIFI, null, startOfDay, endOfDay, uid
                )
                statsWifi.use { stats ->
                    val bucket = NetworkStats.Bucket()
                    while (stats.hasNextBucket()) {
                        stats.getNextBucket(bucket)
                        totalRx += bucket.rxBytes
                        totalTx += bucket.txBytes
                    }
                }

                // Mobile Stats
                val statsMobile = networkStatsManager.queryDetailsForUid(
                    ConnectivityManager.TYPE_MOBILE, null, startOfDay, endOfDay, uid
                )
                statsMobile.use { stats ->
                    val bucket = NetworkStats.Bucket()
                    while (stats.hasNextBucket()) {
                        stats.getNextBucket(bucket)
                        totalRx += bucket.rxBytes
                        totalTx += bucket.txBytes
                    }
                }
            } catch (e: Exception) {
                // Ignore apps that throw security exceptions or have no data
            }

            if (totalRx > 0 || totalTx > 0) {
                usageList.add(
                    AppUsage(
                        name = info.loadLabel(pm).toString(),
                        packageName = pkg,
                        rxBytes = totalRx,
                        txBytes = totalTx
                    )
                )
            }
        }
        return usageList.sortedByDescending { it.totalBytes }
    }

    // Helper to format bytes into readable MB/GB
    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format("%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format("%.2f GB", gb)
    }
}