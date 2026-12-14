package com.baizid.netbalance

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

/**
 * Auto-saves the data balance from operator SMS messages.
 * When the operator sends a balance SMS (after USSD check or pack purchase),
 * the GB/MB amount is parsed and saved automatically.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        for (message in messages) {
            val body = message.messageBody ?: continue
            val sender = message.originatingAddress ?: ""
            if (!BalanceParser.isOperatorSender(sender)) continue
            // Verify SMS time: ignore anything older than 7 days.
            val ageMs = System.currentTimeMillis() - message.timestampMillis
            if (ageMs > 7L * 24 * 60 * 60 * 1000) continue
            val mb = BalanceParser.parseMb(body)
            if (mb != null && mb > 0) {
                Prefs.saveBalanceMb(context, mb)
                // Verify and save pack expiry date if the SMS mentions one.
                BalanceParser.parseExpiryMillis(body)?.let { expiry ->
                    if (expiry > System.currentTimeMillis()) {
                        Settings.setExpiryMillis(context, expiry)
                    }
                }
                break
            }
        }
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
