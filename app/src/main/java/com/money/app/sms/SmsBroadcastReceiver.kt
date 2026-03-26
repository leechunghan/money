package com.money.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.money.app.MoneyApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) return

        val app = context.applicationContext as? MoneyApplication ?: return
        val sender = messages.firstOrNull()?.originatingAddress
        val body = messages.joinToString(separator = "") { it.messageBody.orEmpty() }
        val parser = SmsTransactionParser(app.smsRules)
        val transaction = parser.parse(body = body, sender = sender) ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.addTransaction(transaction)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
