//package com.example.money.data.repository
//
//import android.content.Context
//import android.net.Uri
//import android.util.Log
//import android.widget.Toast
//import androidx.core.net.toUri
//import com.example.money.data.db
//import com.example.money.data.models.Expense
//import com.example.money.data.models.RawSms
//import com.example.money.data.models.Recurrence
//import com.example.money.utils.SmsParser
//import com.example.money.utils.mapMerchantToCategory
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.flow.SharingStarted
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.map
//import kotlinx.coroutines.flow.stateIn
//import kotlinx.coroutines.withContext
//import java.io.File
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
//class SmsExpenseRepository(private val context: Context) : ExpenseRepository {
//
//    override val expenseFlow: StateFlow<List<Expense>> =
//        db.query(Expense::class)
//            .asFlow()
//            .map { it.list }
//            .stateIn(
//                scope = CoroutineScope(Dispatchers.Default),
//                started = SharingStarted.WhileSubscribed(5000),
//                initialValue = emptyList()
//            )
//
//    private var hasPermission = false
//
//    override fun setPermission(granted: Boolean) {
//        Log.d("SMS_REPO", "Permission set to $granted")
//        hasPermission = granted
//    }
//
//    override suspend fun refreshExpenses() {
//        Log.d("SMS_REPO", "refreshExpenses() called")
//
//        if (!hasPermission) {
//            Log.d("SMS_REPO", "Permission not granted. Skipping SMS load")
//            return
//        }
//
//        val newSmsExpenses = readSmsExpenses()
//        if (newSmsExpenses.isNotEmpty()) {
//            withContext(Dispatchers.Main) {
//                Toast.makeText(
//                    context,
//                    "${newSmsExpenses.size} new SMS expenses added",
//                    Toast.LENGTH_LONG
//                ).show()
//            }
//        }
//    }
//
//    override suspend fun readSmsExpenses(): List<Expense> = withContext(Dispatchers.IO) {
//        Log.d("SMS_REPO", "Attempting to read SMS expenses")
//        val newExpenses = mutableListOf<Triple<Expense, String, String>>()
//        val uri: Uri = "content://sms/inbox".toUri()
//        val projection = arrayOf("_id", "address", "date", "body")
//
//        val cursor = context.contentResolver.query(uri, projection, null, null, "date DESC")
//        cursor?.use {
//            val indexId = it.getColumnIndex("_id")
//            val indexBody = it.getColumnIndex("body")
//
//            while (it.moveToNext()) {
//                val smsId = it.getLong(indexId).toString()
//                val smsBody = it.getString(indexBody)
//
//                val exists =
//                    db.query(Expense::class, "externalId == $0", smsId).first().find() != null
//                if (exists) continue
//
//                val parsed = SmsParser.parseSmsNew(smsBody)
//                if (parsed?.date != null) {
//                    val tempExpense = Expense.create(
//                        amount = if (parsed.type == "credit") parsed.amount else -parsed.amount,
//                        date = parsed.date.atStartOfDay(),
//                        recurrence = Recurrence.None,
//                        note = parsed.merchant,
//                        category = null,
//                        source = "sms",
//                        externalId = smsId
//                    )
//                    newExpenses.add(Triple(tempExpense, parsed.merchant, smsId))
//                }
//            }
//        }
//
//        if (newExpenses.isNotEmpty()) {
//            db.write {
//                newExpenses.forEach { (expense, merchant, smsId) ->
//                    val managedExpense = copyToRealm(
//                        Expense.create(
//                            amount = expense.amount,
//                            recurrence = expense.recurrence,
//                            date = expense.date,
//                            note = expense.note,
//                            category = null,
//                            source = expense.source,
//                            externalId = smsId
//                        )
//                    )
//
//                    val mappedCategory = mapMerchantToCategory(merchant, this)
//                    val managedCategory = copyToRealm(mappedCategory)
//                    managedExpense.category = managedCategory
//                }
//            }
//        }
//
//        return@withContext newExpenses.map { it.first }
//    }
//
//    override suspend fun readDatabaseExpenses(): List<Expense> = withContext(Dispatchers.IO) {
//        db.query(Expense::class).find()
//    }
//
//    override suspend fun saveExpenses(expenses: List<Expense>) = withContext(Dispatchers.IO) {
//        db.write {
//            expenses.forEach { fresh ->
//                val managedExpense = copyToRealm(
//                    Expense.create(
//                        amount = fresh.amount,
//                        recurrence = fresh.recurrence,
//                        date = fresh.date,
//                        note = fresh.note,
//                        category = null,
//                        source = fresh.source,
//                        externalId = fresh.externalId
//                    )
//                )
//                if (fresh.category != null) {
//                    managedExpense.category = fresh.category
//                }
//            }
//        }
//    }
//
//    override suspend fun exportExpensesToCsv(): File = withContext(Dispatchers.IO) {
//        val expenses = db.query(Expense::class).find()
//        val csv = StringBuilder().apply {
//            append("Amount,Date,Note,Category,Source\n")
//            expenses.forEach { exp ->
//                val line = listOf(
//                    exp.amount.toString(),
//                    exp.date.toString(),
//                    exp.note.replace(",", " "),
//                    exp.category?.name ?: "Uncategorized",
//                    exp.source
//                ).joinToString(",")
//                append("$line\n")
//            }
//        }
//
//        val file = File(context.getExternalFilesDir(null), "exported_expenses.csv")
//        file.writeText(csv.toString())
//        return@withContext file
//    }
//
//    override suspend fun exportLabeledDataCsv(): File {
//        val uri = "content://sms/inbox".toUri()
//        val projection = arrayOf("_id", "address", "date", "body")
//        val cursor = context.contentResolver.query(uri, projection, null, null, "date DESC")
//
//        val rows = mutableListOf<String>()
//        rows.add("Id,Address,Date,Body,Amount,Merchant,Type")
//
//        cursor?.use {
//            val idIdx = it.getColumnIndex("_id")
//            val addrIdx = it.getColumnIndex("address")
//            val dateIdx = it.getColumnIndex("date")
//            val bodyIdx = it.getColumnIndex("body")
//
//            while (it.moveToNext()) {
//                val id = it.getString(idIdx)
//                val address = it.getString(addrIdx)
//                val dateMillis = it.getLong(dateIdx)
//                val dateFormatted =
//                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(
//                        Date(dateMillis)
//                    )
//
//                val body = it.getString(bodyIdx)
//
//                val parsed = SmsParser.parseSmsNew(body)
//                if (parsed != null) {
//                    rows.add(
//                        listOf(
//                            id,
//                            address,
//                            dateFormatted,
//                            body.replace(",", " ").replace("\n", " "),
//                            parsed.amount.toString(),
//                            parsed.merchant.replace(",", " "),
//                            parsed.type
//                        ).joinToString(",")
//                    )
//                }
//            }
//        }
//
//        val file = File(context.getExternalFilesDir(null), "labeled_sms.csv")
//        file.writeText(rows.joinToString("\n"))
//        return file
//    }
//
//    override suspend fun exportRawSmsToCsv(): File = withContext(Dispatchers.IO) {
//        val uri = "content://sms/inbox".toUri()
//        val projection = arrayOf("_id", "address", "date", "body")
//
//        val rawSmsList = mutableListOf<RawSms>()
//        val cursor = context.contentResolver.query(uri, projection, null, null, "date DESC")
//
//        cursor?.use {
//            val idIdx = it.getColumnIndex("_id")
//            val addrIdx = it.getColumnIndex("address")
//            val dateIdx = it.getColumnIndex("date")
//            val bodyIdx = it.getColumnIndex("body")
//
//            while (it.moveToNext()) {
//                val sms = RawSms(
//                    id = it.getString(idIdx),
//                    address = it.getString(addrIdx),
//                    date = it.getLong(dateIdx),
//                    body = it.getString(bodyIdx)
//                )
//                rawSmsList.add(sms)
//            }
//        }
//
//        val csv = StringBuilder().apply {
//            append("Id,Address,Date,Body\n")
//            rawSmsList.forEach { sms ->
//                val dateStr = SimpleDateFormat(
//                    "yyyy-MM-dd HH:mm:ss",
//                    Locale.getDefault()
//                ).format(Date(sms.date))
//                append(
//                    "\"${sms.id}\",\"${sms.address}\",\"$dateStr\",\"${
//                        sms.body.replace(
//                            "\"",
//                            "\"\""
//                        )
//                    }\"\n"
//                )
//
//            }
//        }
//
//        val file = File(context.getExternalFilesDir(null), "raw_sms_export.csv")
//        file.writeText(csv.toString())
//        return@withContext file
//    }
//}

package com.example.money.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.net.toUri
import com.example.money.data.db
import com.example.money.data.models.Expense
import com.example.money.data.models.RawSms
import com.example.money.data.models.Recurrence
import com.example.money.utils.SmsParser
import com.example.money.utils.mapMerchantToCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmsExpenseRepository(private val context: Context) : ExpenseRepository {

    override val expenseFlow: StateFlow<List<Expense>> =
        db.query(Expense::class)
            .asFlow()
            .map { it.list }
            .stateIn(
                scope = CoroutineScope(Dispatchers.Default),
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private var canParseSms = false
    private var canParseNotification = false

    override fun setPermission(smsGranted: Boolean, notificationGranted: Boolean) {
        Log.d("SMS_REPO", "Permissions set - SMS: $smsGranted, Notification: $notificationGranted")
        canParseSms = smsGranted
        canParseNotification = notificationGranted
    }

    override suspend fun refreshExpenses() {
        Log.d("SMS_REPO", "refreshExpenses() called")

        if (!canParseSms && !canParseNotification) {
            Log.d("SMS_REPO", "No permissions granted. Skipping expense refresh")
            return
        }

        if (canParseSms) {
            val newSmsExpenses = readSmsExpenses()
            if (newSmsExpenses.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "${newSmsExpenses.size} new SMS expenses added",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // Notification-based parsing occurs in NotificationListenerService
    }

    override suspend fun readSmsExpenses(): List<Expense> = withContext(Dispatchers.IO) {
        Log.d("SMS_REPO", "Attempting to read SMS expenses")
        val newExpenses = mutableListOf<Triple<Expense, String, String>>()
        val uri: Uri = "content://sms/inbox".toUri()
        val projection = arrayOf("_id", "address", "date", "body")

        val cursor = context.contentResolver.query(uri, projection, null, null, "date DESC")
        cursor?.use {
            val indexId = it.getColumnIndex("_id")
            val indexBody = it.getColumnIndex("body")

            while (it.moveToNext()) {
                val smsId = it.getLong(indexId).toString()
                val smsBody = it.getString(indexBody)

                val exists =
                    db.query(Expense::class, "externalId == $0", smsId).first().find() != null
                if (exists) continue

                val parsed = SmsParser.parseSmsNew(smsBody)
                if (parsed?.date != null) {
                    val tempExpense = Expense.create(
                        amount = if (parsed.type == "credit") parsed.amount else -parsed.amount,
                        date = parsed.date.atStartOfDay(),
                        recurrence = Recurrence.None,
                        note = parsed.merchant,
                        category = null,
                        source = "sms",
                        externalId = smsId
                    )
                    newExpenses.add(Triple(tempExpense, parsed.merchant, smsId))
                }
            }
        }

        if (newExpenses.isNotEmpty()) {
            db.write {
                newExpenses.forEach { (expense, merchant, smsId) ->
                    val managedExpense = copyToRealm(
                        Expense.create(
                            amount = expense.amount,
                            recurrence = expense.recurrence,
                            date = expense.date,
                            note = expense.note,
                            category = null,
                            source = expense.source,
                            externalId = smsId
                        )
                    )

                    val mappedCategory = mapMerchantToCategory(merchant, this)
                    val managedCategory = copyToRealm(mappedCategory)
                    managedExpense.category = managedCategory
                }
            }
        }

        return@withContext newExpenses.map { it.first }
    }

    override suspend fun readDatabaseExpenses(): List<Expense> = withContext(Dispatchers.IO) {
        db.query(Expense::class).find()
    }

    override suspend fun saveExpenses(expenses: List<Expense>) = withContext(Dispatchers.IO) {
        db.write {
            expenses.forEach { fresh ->
                val managedExpense = copyToRealm(
                    Expense.create(
                        amount = fresh.amount,
                        recurrence = fresh.recurrence,
                        date = fresh.date,
                        note = fresh.note,
                        category = null,
                        source = fresh.source,
                        externalId = fresh.externalId
                    )
                )
                if (fresh.category != null) {
                    managedExpense.category = fresh.category
                }
            }
        }
    }

    override suspend fun exportExpensesToCsv(): File = withContext(Dispatchers.IO) {
        val expenses = db.query(Expense::class).find()
        val csv = StringBuilder().apply {
            append("Amount,Date,Note,Category,Source\n")
            expenses.forEach { exp ->
                val line = listOf(
                    exp.amount.toString(),
                    exp.date.toString(),
                    exp.note.replace(",", " "),
                    exp.category?.name ?: "Uncategorized",
                    exp.source
                ).joinToString(",")
                append("$line\n")
            }
        }

        val file = File(context.getExternalFilesDir(null), "exported_expenses.csv")
        file.writeText(csv.toString())
        return@withContext file
    }

    override suspend fun exportLabeledDataCsv(): File {
        val uri = "content://sms/inbox".toUri()
        val projection = arrayOf("_id", "address", "date", "body")
        val cursor = context.contentResolver.query(uri, projection, null, null, "date DESC")

        val rows = mutableListOf<String>()
        rows.add("Id,Address,Date,Body,Amount,Merchant,Type")

        cursor?.use {
            val idIdx = it.getColumnIndex("_id")
            val addrIdx = it.getColumnIndex("address")
            val dateIdx = it.getColumnIndex("date")
            val bodyIdx = it.getColumnIndex("body")

            while (it.moveToNext()) {
                val id = it.getString(idIdx)
                val address = it.getString(addrIdx)
                val dateMillis = it.getLong(dateIdx)
                val dateFormatted =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(
                        Date(dateMillis)
                    )

                val body = it.getString(bodyIdx)

                val parsed = SmsParser.parseSmsNew(body)
                if (parsed != null) {
                    rows.add(
                        listOf(
                            id,
                            address,
                            dateFormatted,
                            body.replace(",", " ").replace("\n", " "),
                            parsed.amount.toString(),
                            parsed.merchant.replace(",", " "),
                            parsed.type
                        ).joinToString(",")
                    )
                }
            }
        }

        val file = File(context.getExternalFilesDir(null), "labeled_sms.csv")
        file.writeText(rows.joinToString("\n"))
        return file
    }

    override suspend fun exportRawSmsToCsv(): File = withContext(Dispatchers.IO) {
        val uri = "content://sms/inbox".toUri()
        val projection = arrayOf("_id", "address", "date", "body")

        val rawSmsList = mutableListOf<RawSms>()
        val cursor = context.contentResolver.query(uri, projection, null, null, "date DESC")

        cursor?.use {
            val idIdx = it.getColumnIndex("_id")
            val addrIdx = it.getColumnIndex("address")
            val dateIdx = it.getColumnIndex("date")
            val bodyIdx = it.getColumnIndex("body")

            while (it.moveToNext()) {
                val sms = RawSms(
                    id = it.getString(idIdx),
                    address = it.getString(addrIdx),
                    date = it.getLong(dateIdx),
                    body = it.getString(bodyIdx)
                )
                rawSmsList.add(sms)
            }
        }

        val csv = StringBuilder().apply {
            append("Id,Address,Date,Body\n")
            rawSmsList.forEach { sms ->
                val dateStr = SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
                ).format(Date(sms.date))
                append(
                    "\"${sms.id}\",\"${sms.address}\",\"$dateStr\",\"$${sms.body.replace("\"", "\"\"")}\"\n"
                )
            }
        }

        val file = File(context.getExternalFilesDir(null), "raw_sms_export.csv")
        file.writeText(csv.toString())
        return@withContext file
    }
}
