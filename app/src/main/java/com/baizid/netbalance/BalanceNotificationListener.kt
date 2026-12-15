package com.baizid.netbalance

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationCompat
import android.service.notification.StatusBarNotification

/**
 * Auto-saves the data balance from operator SMS notifications.
 * Uses notification access instead of SMS permission, so Play Protect
 * does not block installation.
 */
class BalanceNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val bigText = extras.getCharSequence("android.bigText")?.toString() ?: ""
        val body = if (bigText.length > text.length) bigText else text
        if (body.isBlank()) return
        // Verify sender: notification title is the SMS sender name/number.
        if (!BalanceParser.isOperatorSender(title)) return
        // Verify time: ignore notifications older than 7 days.
        val ageMs = System.currentTimeMillis() - sbn.postTime
        if (ageMs > 7L * 24 * 60 * 60 * 1000) return
        val mb = BalanceParser.parseMb(body) ?: return
        if (mb <= 0) return
        Prefs.saveBalanceMb(this, mb)
        notifyBalanceSet(mb)
        BalanceParser.parseExpiryMillis(body)?.let { expiry ->
            if (expiry > System.currentTimeMillis()) {
                Settings.setExpiryMillis(this, expiry)
            }
        }
    }

    /** Tell the user immediately that auto balance was set. */
    private fun notifyBalanceSet(mb: Double) {
        val bn = Settings.isBangla(this)
        val amount = if (mb >= 1024) String.format("%.2f GB", mb / 1024)
        else String.format("%.0f MB", mb)
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                "netlo_alerts_v2", "NETLO Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
        )
        val openIntent = PendingIntent.getActivity(
            this, 10, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, "netlo_alerts_v2")
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(if (bn) "অটো ব্যালেন্স বসানো হয়েছে" else "Auto balance set")
            .setContentText(
                if (bn) "বাকি ডাটা: $amount"
                else "Remaining data: $amount"
            )
            .setSubText("NETLO")
            .setColor(0xFF0B3D2E.toInt())
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        nm.notify(2001, notification)
    }
}

object BalanceParser {

    /** Only trust SMS from operator senders (names or short codes). */
    fun isOperatorSender(sender: String): Boolean {
        val s = sender.lowercase()
        val names = listOf(
            "airtel", "robi", "grameenphone", "banglalink", "teletalk",
            "gp", "bl", "cirkle"
        )
        if (names.any { s.contains(it) }) return true
        // Short codes like 121, 123, 8444, 5000
        val digits = sender.filter { it.isDigit() }
        return digits.length in 3..6 && sender.all { it.isDigit() || it == '+' }
    }

    private val pattern = Regex(
        """(\d+(?:\.\d+)?)\s*(GB|MB)""",
        RegexOption.IGNORE_CASE
    )

    /** Returns the balance in MB found in an SMS text, or null. */
    fun parseMb(text: String): Double? {
        val lower = text.lowercase()
        // Only trust messages that look like balance/pack messages.
        val keywords = listOf(
            "balance", "remaining", "internet", "data", "pack",
            "ব্যালেন্স", "অবশিষ্ট", "ইন্টারনেট", "ডেটা", "প্যাক"
        )
        if (keywords.none { lower.contains(it) }) return null
        val matches = pattern.findAll(text).toList()
        if (matches.isEmpty()) return null
        // Convert all amounts to MB and keep only sane values (1 MB - 500 GB).
        val amounts = matches.mapNotNull { m ->
            val value = m.groupValues[1].toDoubleOrNull() ?: return@mapNotNull null
            val mb = if (m.groupValues[2].equals("GB", true)) value * 1024 else value
            if (mb in 1.0..512000.0) mb to m.range.first else null
        }
        if (amounts.isEmpty()) return null
        // Prefer the amount closest after a balance keyword.
        val keywordPositions = keywords.mapNotNull { kw ->
            val idx = lower.indexOf(kw)
            if (idx >= 0) idx else null
        }
        if (keywordPositions.isNotEmpty()) {
            val best = amounts.minByOrNull { (_, pos) ->
                keywordPositions.minOf { kw -> kotlin.math.abs(pos - kw) }
            }
            if (best != null) return best.first
        }
        return amounts.maxOf { it.first }
    }


    /** Parses an expiry date like 10/01/2027 or 10-01-2027 from SMS text. */
    fun parseExpiryMillis(text: String): Long? {
        val datePattern = Regex("""(\d{1,2})[/-](\d{1,2})[/-](\d{4})""")
        val match = datePattern.find(text) ?: return null
        return try {
            val day = match.groupValues[1].toInt()
            val month = match.groupValues[2].toInt()
            val year = match.groupValues[3].toInt()
            val cal = java.util.Calendar.getInstance()
            cal.set(year, month - 1, day, 23, 59, 59)
            cal.timeInMillis
        } catch (e: Exception) {
            null
        }
    }
}
