package com.baizid.netbalance

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import android.os.Process
import java.util.Calendar

/** Usage history from Android NetworkStatsManager (needs Usage Access permission). */
object Stats {

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun manager(context: Context): NetworkStatsManager =
        context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager

    /** Total bytes (download + upload) for a network type in a time range. */
    fun usageBytes(context: Context, networkType: Int, start: Long, end: Long): Long {
        return try {
            val bucket = manager(context).querySummaryForDevice(
                networkType, null, start, end
            )
            bucket.rxBytes + bucket.txBytes
        } catch (e: Exception) {
            0
        }
    }

    fun startOfToday(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun todayMobile(context: Context): Long =
        usageBytes(context, ConnectivityManager.TYPE_MOBILE, startOfToday(), System.currentTimeMillis())

    fun todayWifi(context: Context): Long =
        usageBytes(context, ConnectivityManager.TYPE_WIFI, startOfToday(), System.currentTimeMillis())

    fun weekMobile(context: Context): Long {
        val start = startOfToday() - 6L * 24 * 60 * 60 * 1000
        return usageBytes(context, ConnectivityManager.TYPE_MOBILE, start, System.currentTimeMillis())
    }

    fun monthMobile(context: Context): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return usageBytes(
            context, ConnectivityManager.TYPE_MOBILE,
            cal.timeInMillis, System.currentTimeMillis()
        )
    }

    /** Mobile usage for each of the last 7 days, oldest first. */
    fun last7DaysMobile(context: Context): List<Long> {
        val today = startOfToday()
        val dayMs = 24L * 60 * 60 * 1000
        return (6 downTo 0).map { daysAgo ->
            val start = today - daysAgo * dayMs
            usageBytes(context, ConnectivityManager.TYPE_MOBILE, start, start + dayMs)
        }
    }

    data class AppUsage(val label: String, val packageName: String?, val bytes: Long, val timeMs: Long = 0L)

    /** Top apps by mobile data usage today. */
    fun topAppsToday(context: Context, limit: Int = 5): List<AppUsage> {
        return try {
            val stats: NetworkStats = manager(context).querySummary(
                ConnectivityManager.TYPE_MOBILE, null,
                startOfToday(), System.currentTimeMillis()
            )
            val byUid = mutableMapOf<Int, Long>()
            val bucket = NetworkStats.Bucket()
            while (stats.hasNextBucket()) {
                stats.getNextBucket(bucket)
                val total = bucket.rxBytes + bucket.txBytes
                if (total > 0) {
                    byUid[bucket.uid] = (byUid[bucket.uid] ?: 0) + total
                }
            }
            stats.close()
            val pm = context.packageManager
            // Foreground time per package today.
            val timeByPackage = mutableMapOf<String, Long>()
            try {
                val usm = context.getSystemService(
                    android.app.usage.UsageStatsManager::class.java
                )
                val usageStats = usm.queryUsageStats(
                    android.app.usage.UsageStatsManager.INTERVAL_DAILY,
                    startOfToday(), System.currentTimeMillis()
                )
                for (u in usageStats) {
                    if (u.totalTimeInForeground > 0) {
                        timeByPackage[u.packageName] =
                            (timeByPackage[u.packageName] ?: 0) + u.totalTimeInForeground
                    }
                }
            } catch (e: Exception) {
                // keep empty
            }
            val merged = mutableMapOf<String, AppUsage>()
            for ((uid, bytes) in byUid.entries) {
                var label = "System"
                var pkg: String? = null
                try {
                    val packages = pm.getPackagesForUid(uid)
                    if (!packages.isNullOrEmpty()) {
                        pkg = packages[0]
                        val info = pm.getApplicationInfo(pkg, 0)
                        label = pm.getApplicationLabel(info).toString()
                    }
                } catch (e: Exception) {
                    // keep System
                }
                val existing = merged[label]
                merged[label] = AppUsage(
                    label,
                    existing?.packageName ?: pkg,
                    (existing?.bytes ?: 0) + bytes,
                    (existing?.timeMs ?: 0) + (pkg?.let { timeByPackage[it] } ?: 0L)
                )
            }
            // Include every installed app, even with 0 usage today.
            try {
                val installed = pm.getInstalledApplications(0)
                for (info in installed) {
                    val label = pm.getApplicationLabel(info).toString()
                    if (!merged.containsKey(label)) {
                        merged[label] = AppUsage(
                            label, info.packageName, 0L,
                            timeByPackage[info.packageName] ?: 0L
                        )
                    }
                }
            } catch (e: Exception) {
                // keep usage-only list
            }
            merged.values.sortedByDescending { it.bytes }.take(limit)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
