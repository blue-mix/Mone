package com.example.money.parser

import com.example.money.data.models.Category
import com.example.money.data.models.Expense
import com.example.money.data.models.Recurrence
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

class TransactionParser(private val realm: Realm) {

    suspend fun trySaveTransaction(
        amount: Double,
        note: String,
        categoryName: String?,
        date: LocalDateTime,
        externalId: String?,
        source: String
    ) = withContext(Dispatchers.IO) {
        if (externalId != null && realm.query<Expense>("externalId == $0", externalId).first().find() != null) {
            return@withContext // Prevent duplicate entry
        }

        val category = categoryName?.let {
            realm.query<Category>("name == $0", it).first().find()
        }

        realm.write {
            copyToRealm(
                Expense.create(
                    amount = amount,
                    recurrence = Recurrence.None,
                    date = date,
                    note = note,
                    category = category,
                    source = source,
                    externalId = externalId
                )
            )
        }
    }
}

// Usage Example (SMS or Notification):
// parser.trySaveTransaction(
//     amount = 499.99,
//     note = "Amazon Purchase",
//     categoryName = "Shopping",
//     date = LocalDateTime.now(),
//     externalId = "sms_1234567890_499.99",
//     source = "sms"
// )
