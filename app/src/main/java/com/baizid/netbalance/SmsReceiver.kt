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
            val mb = BalanceParser.parseMb(body)
            if (mb != null && mb > 0) {
                Prefs.saveBalanceMb(context, mb)
                break
            }
        }
    }
}

object BalanceParser {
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
        // Prefer GB values; otherwise the largest MB value.
        val gb = matches.firstOrNull { it.groupValues[2].equals("GB", true) }
        if (gb != null) {
            return (gb.groupValues[1].toDoubleOrNull() ?: return null) * 1024
        }
        return matches.mapNotNull { it.groupValues[1].toDoubleOrNull() }.maxOrNull()
    }
}
