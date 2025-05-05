package com.example.money.data.repository

import com.example.money.data.models.Expense
import kotlinx.coroutines.flow.StateFlow
import java.io.File

interface ExpenseRepository {
    suspend fun readSmsExpenses(): List<Expense>
    suspend fun readDatabaseExpenses(): List<Expense>
    suspend fun saveExpenses(expenses: List<Expense>)
    suspend fun exportExpensesToCsv(): File
    suspend fun exportRawSmsToCsv(): File
    suspend fun exportLabeledDataCsv(): File
    val expenseFlow: StateFlow<List<Expense>>
    suspend fun refreshExpenses()
     //fun setPermission(granted: Boolean)
    fun setPermission(smsGranted: Boolean, notificationGranted: Boolean)

}
