package com.example.money.data.models

import java.util.UUID

data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val timestamp: Long,
    val merchant: String,
    val source: String, // "SMS" or "NOTIFICATION"
    val ingestionHash: String = "" // default empty, set by parser
)
