package com.baizid.netbalance

import android.content.Context
import android.content.SharedPreferences
import android.net.TrafficStats

/** Simple storage for manual balance entry and operator choice. */
object Prefs {
    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences("data_monitor", Context.MODE_PRIVATE)

    /** Mobile data bytes (download + upload) measured by Android. */
    fun mobileBytes(): Long {
        val rx = TrafficStats.getMobileRxBytes()
        val tx = TrafficStats.getMobileTxBytes()
        return if (rx == TrafficStats.UNSUPPORTED.toLong() ||
            tx == TrafficStats.UNSUPPORTED.toLong()
        ) {
            val trx = TrafficStats.getTotalRxBytes()
            val ttx = TrafficStats.getTotalTxBytes()
            if (trx < 0 || ttx < 0) 0 else trx + ttx
        } else rx + tx
    }

    fun totalRx(): Long =
        TrafficStats.getTotalRxBytes().coerceAtLeast(0)

    fun totalTx(): Long =
        TrafficStats.getTotalTxBytes().coerceAtLeast(0)

    fun mobileRx(): Long {
        val v = TrafficStats.getMobileRxBytes()
        return if (v < 0) TrafficStats.getTotalRxBytes().coerceAtLeast(0) else v
    }

    fun mobileTx(): Long {
        val v = TrafficStats.getMobileTxBytes()
        return if (v < 0) TrafficStats.getTotalTxBytes().coerceAtLeast(0) else v
    }

    var operatorName: String
        get() = _operatorName
        set(value) { _operatorName = value }
    private var _operatorName: String = Operator.AIRTEL.name

    fun saveOperator(context: Context, operator: Operator) {
        prefs(context).edit().putString("operator", operator.name).apply()
    }

    fun loadOperator(context: Context): Operator {
        val name = prefs(context).getString("operator", Operator.AIRTEL.name)
        return Operator.entries.firstOrNull { it.name == name } ?: Operator.AIRTEL
    }

    /** Save remaining balance the user checked via USSD, in MB. */
    fun saveBalanceMb(context: Context, mb: Double) {
        prefs(context).edit()
            .putFloat("balance_mb", mb.toFloat())
            .putLong("balance_baseline_bytes", mobileBytes())
            .putLong("balance_set_at", System.currentTimeMillis())
            .apply()
        Settings.resetWarnings(context)
    }

    fun hasBalance(context: Context): Boolean =
        prefs(context).contains("balance_mb")

    /** Remaining MB = entered balance - usage measured since entry. Never negative. */
    fun remainingMb(context: Context): Double? {
        val p = prefs(context)
        if (!p.contains("balance_mb")) return null
        val entered = p.getFloat("balance_mb", 0f).toDouble()
        val baseline = p.getLong("balance_baseline_bytes", mobileBytes())
        val usedMb = (mobileBytes() - baseline).coerceAtLeast(0) / (1024.0 * 1024.0)
        return (entered - usedMb).coerceAtLeast(0.0)
    }

    fun enteredBalanceMb(context: Context): Double? {
        val p = prefs(context)
        return if (p.contains("balance_mb")) p.getFloat("balance_mb", 0f).toDouble() else null
    }
}

fun formatMb(mb: Double): String = when {
    mb >= 1024 -> String.format("%.2f GB", mb / 1024)
    mb >= 100 -> String.format("%.0f MB", mb)
    mb >= 10 -> String.format("%.1f MB", mb)
    else -> String.format("%.2f MB", mb)
}

fun formatBytes(bytes: Long): String = formatMb(bytes / (1024.0 * 1024.0))

fun formatSpeed(bytesPerSec: Long): String = when {
    bytesPerSec >= 1024 * 1024 -> String.format("%.1f MB/s", bytesPerSec / (1024.0 * 1024.0))
    bytesPerSec >= 1024 -> String.format("%.0f KB/s", bytesPerSec / 1024.0)
    else -> "0 KB/s"
}

/** Extra settings: language, pack expiry, warning thresholds already sent. */
object Settings {
    private fun prefs(context: Context) =
        context.getSharedPreferences("data_monitor", Context.MODE_PRIVATE)

    fun autoStart(context: Context): Boolean =
        prefs(context).getBoolean("auto_start", true)

    fun setAutoStart(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean("auto_start", enabled).apply()
    }

    fun isBangla(context: Context): Boolean =
        prefs(context).getBoolean("bangla", true)

    fun setBangla(context: Context, bangla: Boolean) {
        prefs(context).edit().putBoolean("bangla", bangla).apply()
    }

    /** Pack expiry time in millis, 0 = not set. */
    fun expiryMillis(context: Context): Long =
        prefs(context).getLong("expiry_millis", 0)

    fun setExpiryMillis(context: Context, millis: Long) {
        prefs(context).edit().putLong("expiry_millis", millis).apply()
    }

    fun warningSent(context: Context, threshold: Int): Boolean =
        prefs(context).getBoolean("warn_$threshold", false)

    fun markWarningSent(context: Context, threshold: Int) {
        prefs(context).edit().putBoolean("warn_$threshold", true).apply()
    }

    fun resetWarnings(context: Context) {
        prefs(context).edit()
            .putBoolean("warn_50", false)
            .putBoolean("warn_75", false)
            .putBoolean("warn_90", false)
            .putBoolean("expiry_warned", false)
            .apply()
    }

    fun expiryWarned(context: Context): Boolean =
        prefs(context).getBoolean("expiry_warned", false)

    fun markExpiryWarned(context: Context) {
        prefs(context).edit().putBoolean("expiry_warned", true).apply()
    }
}

/** Daily limit, pack purchase history. */
object Extras {
    private fun prefs(context: Context) =
        context.getSharedPreferences("data_monitor", Context.MODE_PRIVATE)

    fun dailyLimitMb(context: Context): Double =
        prefs(context).getFloat("daily_limit_mb", 0f).toDouble()

    fun setDailyLimitMb(context: Context, mb: Double) {
        prefs(context).edit().putFloat("daily_limit_mb", mb.toFloat()).apply()
    }

    fun limitWarnedDay(context: Context): Long =
        prefs(context).getLong("limit_warned_day", 0)

    fun markLimitWarned(context: Context, day: Long) {
        prefs(context).edit().putLong("limit_warned_day", day).apply()
    }

    fun nightRemindedDay(context: Context): Long =
        prefs(context).getLong("night_reminded_day", 0)

    fun markNightReminded(context: Context, day: Long) {
        prefs(context).edit().putLong("night_reminded_day", day).apply()
    }

    data class PackEntry(val time: Long, val mb: Double, val price: Int, val days: Int)

    fun packHistory(context: Context): List<PackEntry> {
        val raw = prefs(context).getString("pack_history", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { part ->
            val f = part.split(",")
            if (f.size == 4) PackEntry(
                f[0].toLongOrNull() ?: 0,
                f[1].toDoubleOrNull() ?: 0.0,
                f[2].toIntOrNull() ?: 0,
                f[3].toIntOrNull() ?: 0
            ) else null
        }.sortedByDescending { it.time }
    }

    fun addPackEntry(context: Context, mb: Double, price: Int, days: Int) {
        val entry = "${System.currentTimeMillis()},$mb,$price,$days"
        val old = prefs(context).getString("pack_history", "") ?: ""
        val updated = if (old.isBlank()) entry else "$entry;$old"
        prefs(context).edit().putString("pack_history", updated).apply()
    }
}
