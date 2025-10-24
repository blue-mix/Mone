//package com.example.money.notification
//
//import android.app.Notification
//import android.service.notification.NotificationListenerService
//import android.service.notification.StatusBarNotification
//import com.example.money.data.Database
//import com.example.money.parser.TransactionParser
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import java.time.LocalDateTime
//
//
//class TransactionNotificationListener : NotificationListenerService() {
//
//    private lateinit var parser: TransactionParser
//
//    override fun onCreate() {
//        super.onCreate()
//        parser = TransactionParser(Database.db)
//    }
//
//    override fun onNotificationPosted(sbn: StatusBarNotification) {
//        val pkg = sbn.packageName ?: return
//        val notification = sbn.notification ?: return
//        val extras = notification.extras
//        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
//        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
//        val timestamp = LocalDateTime.now() // Optionally use sbn.postTime
//
//        // Filter for bank/finance apps
//        if (!isFinancialNotification(pkg, title, text)) return
//
//        val parsed = parseTransaction(text) ?: return
//
//        val externalId = "$pkg-${title.hashCode()}-${text.hashCode()}".hashCode().toString()
//        CoroutineScope(Dispatchers.IO).launch {
//            parser.trySaveTransaction(
//                amount = parsed.amount,
//                note = parsed.note,
//                categoryName = parsed.category,
//                date = timestamp,
//                externalId = externalId,
//                source = "notification"
//            )
//        }
//    }
//
//    private fun isFinancialNotification(pkg: String, title: String, body: String): Boolean {
//        val financePackages = listOf("com.google.android.apps.nbu.paisa.user", "com.phonepe.app", "com.google.android.apps.messaging")
//        return financePackages.any { pkg.contains(it) } || body.contains("credited", ignoreCase = true) || body.contains("debited", ignoreCase = true)
//    }
//
//    private fun parseTransaction(body: String): ParsedTransaction? {
//        // Very basic example – you can refine it
//        val regex = Regex("""(?:INR|Rs\.?)\s?([\d,]+\.\d{2})""")
//        val match = regex.find(body)
//        val amount = match?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: return null
//        return ParsedTransaction(amount, "Auto-parsed", "Uncategorized")
//    }
//
//    data class ParsedTransaction(val amount: Double, val note: String, val category: String?)
//}
package com.example.money.notification

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.money.data.Database
import com.example.money.parser.TransactionParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class TransactionNotificationListener : NotificationListenerService() {

    private lateinit var parser: TransactionParser

    override fun onCreate() {
        super.onCreate()
        Log.d("TransactionNotif", "NotificationListenerService created")
        parser = TransactionParser(Database.db)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        val notification = sbn.notification ?: return
        val extras = notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val timestamp = LocalDateTime.now()

        Log.d("TransactionNotif", "Notification from: $pkg")
        Log.d("TransactionNotif", "Title: $title")
        Log.d("TransactionNotif", "Text: $text")

        // Filter for bank/finance notifications
        if (!isFinancialNotification(pkg, title, text)) {
            Log.d("TransactionNotif", "Not a financial notification – skipped")
            return
        }

        val parsed = parseTransaction(text)
        if (parsed == null) {
            Log.w("TransactionNotif", "Failed to parse transaction text: $text")
            return
        }

        val externalId = "$pkg-${title.hashCode()}-${text.hashCode()}".hashCode().toString()

        CoroutineScope(Dispatchers.IO).launch {
            Log.d("TransactionNotif", "Attempting to save parsed transaction")
            parser.trySaveTransaction(
                amount = parsed.amount,
                note = parsed.note,
                categoryName = parsed.category,
                date = timestamp,
                externalId = externalId,
                source = "notification"
            )
            Log.i("TransactionNotif", "Saved transaction: ₹${parsed.amount} - ${parsed.note}")
        }
    }

    private fun isFinancialNotification(pkg: String, title: String, body: String): Boolean {
        val financePackages = listOf(
            "com.google.android.apps.nbu.paisa.user",
            "com.phonepe.app",
            "com.google.android.apps.messaging"
        )
        val result = financePackages.any { pkg.contains(it) } ||
                body.contains("credited", ignoreCase = true) ||
                body.contains("debited", ignoreCase = true)

        Log.d("TransactionNotif", "isFinancialNotification: $result for pkg: $pkg")
        return result
    }

    private fun parseTransaction(body: String): ParsedTransaction? {
        val regex = Regex("""(?:INR|Rs\.?)\s?([\d,]+\.\d{2})""")
        val match = regex.find(body)

        if (match == null) {
            Log.w("TransactionNotif", "No amount found in body: $body")
            return null
        }

        val amount = match.groupValues[1].replace(",", "").toDoubleOrNull()
        if (amount == null) {
            Log.e("TransactionNotif", "Failed to convert amount to Double: ${match.groupValues[1]}")
            return null
        }

        Log.d("TransactionNotif", "Parsed amount: ₹$amount")
        return ParsedTransaction(amount, "Auto-parsed", "Uncategorized")
    }

    data class ParsedTransaction(val amount: Double, val note: String, val category: String?)
}
