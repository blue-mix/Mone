//package com.example.money.viewmodels
//
//import android.content.Context
//import android.content.Intent
//import android.util.Log
//import androidx.core.content.FileProvider
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.money.data.datastore.UserPreferences
//import com.example.money.data.models.CategorySpending
//import com.example.money.data.models.Expense
//import com.example.money.data.models.Recurrence
//import com.example.money.data.models.TransactionFilterOption
//import com.example.money.data.repository.ExpenseRepository
//import com.example.money.utils.applyAllFilters
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.catch
//import kotlinx.coroutines.flow.update
//import kotlinx.coroutines.launch
//
//data class ExpensesState(
//    val isLoading: Boolean = true,
//    val errorMessage: String? = null,
//    val recurrence: Recurrence = Recurrence.Daily,
//    val allExpenses: List<Expense> = emptyList(),
//    val filteredExpenses: List<Expense> = emptyList(),
//    val transactionFilter: TransactionFilterOption = TransactionFilterOption.ALL,
//    val sumTotal: Double = 0.0,
//    val categorySpending: List<CategorySpending> = emptyList()
//)
//
//class ExpensesViewModel(
//    private val repo: ExpenseRepository,
//    private val appContext: Context
//) : ViewModel() {
//
//    private val _uiState = MutableStateFlow(ExpensesState())
//    val uiState: StateFlow<ExpensesState> = _uiState.asStateFlow()
//
//    init {
//        viewModelScope.launch {
//            try {
//                val granted = UserPreferences.getSmsPermission(appContext)
//                Log.d("ExpensesVM", "Permission granted = $granted")
//                repo.setPermission(granted)
//
//                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
//                refreshExpenses()
//                observeExpenses()
//            } catch (e: Exception) {
//                Log.e("ExpensesVM", "Error in init: ${e.localizedMessage}")
//                _uiState.update {
//                    it.copy(
//                        isLoading = false,
//                        errorMessage = "Initialization failed"
//                    )
//                }
//            }
//        }
//    }
//
//    private fun observeExpenses() {
//        viewModelScope.launch {
//            repo.expenseFlow
//                .catch { e ->
//                    Log.e("ExpensesVM", "Error collecting expenses: ${e.message}")
//                    _uiState.update {
//                        it.copy(
//                            isLoading = false,
//                            errorMessage = "Failed to load expenses"
//                        )
//                    }
//                }
//                .collect { expenses ->
//                    Log.d("ExpensesVM", "Collected ${expenses.size} expenses")
//                    _uiState.update {
//                        it.copy(
//                            allExpenses = expenses,
//                            isLoading = false,
//                            errorMessage = null
//                        )
//                    }
//                    applyAllFilters()
//                }
//        }
//    }
//
//    fun setPermissionGranted(granted: Boolean) {
//        viewModelScope.launch {
//            Log.i("ExpensesVM", "🔄 Permission manually set: $granted")
//            UserPreferences.saveSmsPermission(appContext, granted)
//            repo.setPermission(granted)
//            refreshExpenses()
//        }
//    }
//
//    private fun refreshExpenses() {
//        viewModelScope.launch {
//            try {
//                Log.d("ExpensesVM", "Refreshing expenses from repo")
//                repo.refreshExpenses()
//            } catch (e: SecurityException) {
//                Log.w("ExpensesVM", "SMS permission denied: ${e.message}")
//                _uiState.update { it.copy(errorMessage = "SMS permission denied") }
//            } catch (e: Exception) {
//                Log.e("ExpensesVM", "Unexpected error in refresh: ${e.message}")
//                _uiState.update { it.copy(errorMessage = "Failed to refresh expenses") }
//            }
//        }
//    }
//
//    fun setTransactionFilter(filter: TransactionFilterOption) {
//        _uiState.update { it.copy(transactionFilter = filter) }
//        applyAllFilters()
//    }
//
//    fun setRecurrence(recurrence: Recurrence) {
//        _uiState.update { it.copy(recurrence = recurrence) }
//        applyAllFilters()
//    }
//
//    private fun applyAllFilters() {
//        val state = _uiState.value
//        val (filtered, sum) = applyAllFilters(
//            state.allExpenses,
//            state.transactionFilter,
//            state.recurrence
//        )
//
//        _uiState.update {
//            it.copy(
//                filteredExpenses = filtered,
//                sumTotal = sum
//            )
//        }
//    }
//}
package com.example.money.viewmodels

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.money.data.datastore.UserPreferences
import com.example.money.data.models.CategorySpending
import com.example.money.data.models.Expense
import com.example.money.data.models.Recurrence
import com.example.money.data.models.TransactionFilterOption
import com.example.money.data.repository.ExpenseRepository
import com.example.money.utils.applyAllFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ExpensesState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val recurrence: Recurrence = Recurrence.Daily,
    val allExpenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val transactionFilter: TransactionFilterOption = TransactionFilterOption.ALL,
    val sumTotal: Double = 0.0,
    val categorySpending: List<CategorySpending> = emptyList()
)

class ExpensesViewModel(
    private val repo: ExpenseRepository,
    private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesState())
    val uiState: StateFlow<ExpensesState> = _uiState.asStateFlow()

    val isSmsPermissionGranted = MutableStateFlow(false)
    val isNotificationPermissionGranted = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            try {
                val smsGranted = UserPreferences.getSmsPermission(appContext)
                val notifGranted = UserPreferences.getNotificationPermission(appContext)
                Log.d(
                    "ExpensesVM",
                    "Init permissions - SMS: $smsGranted, Notification: $notifGranted"
                )

                isSmsPermissionGranted.value = smsGranted
                isNotificationPermissionGranted.value = notifGranted

                repo.setPermission(smsGranted, notifGranted)

                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                refreshExpenses()
                observeExpenses()
            } catch (e: Exception) {
                Log.e("ExpensesVM", "Error in init: ${e.localizedMessage}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Initialization failed"
                    )
                }
            }
        }
    }

    private fun observeExpenses() {
        viewModelScope.launch {
            repo.expenseFlow
                .catch { e ->
                    Log.e("ExpensesVM", "Error collecting expenses: ${e.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Failed to load expenses"
                        )
                    }
                }
                .collect { expenses ->
                    Log.d("ExpensesVM", "Collected ${expenses.size} expenses")
                    _uiState.update {
                        it.copy(
                            allExpenses = expenses,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    applyAllFilters()
                }
        }
    }

    fun setPermissions(smsGranted: Boolean, notifGranted: Boolean) {
        viewModelScope.launch {
            Log.i(
                "ExpensesVM",
                "Permissions updated — SMS: $smsGranted, Notification: $notifGranted"
            )

            isSmsPermissionGranted.value = smsGranted
            isNotificationPermissionGranted.value = notifGranted

            UserPreferences.saveSmsPermission(appContext, smsGranted)
            UserPreferences.saveNotificationPermission(appContext, notifGranted)

            repo.setPermission(smsGranted, notifGranted)
            refreshExpenses()
        }
    }

    fun setPermissionGranted(granted: Boolean) {
        setPermissions(granted, isNotificationPermissionGranted.value)
    }

    private fun refreshExpenses() {
        viewModelScope.launch {
            try {
                Log.d("ExpensesVM", "Refreshing expenses from repo")
                repo.refreshExpenses()
            } catch (e: SecurityException) {
                Log.w("ExpensesVM", "SMS permission denied: ${e.message}")
                _uiState.update { it.copy(errorMessage = "SMS permission denied") }
            } catch (e: Exception) {
                Log.e("ExpensesVM", "Unexpected error in refresh: ${e.message}")
                _uiState.update { it.copy(errorMessage = "Failed to refresh expenses") }
            }
        }
    }

    fun setTransactionFilter(filter: TransactionFilterOption) {
        _uiState.update { it.copy(transactionFilter = filter) }
        applyAllFilters()
    }

    fun setRecurrence(recurrence: Recurrence) {
        _uiState.update { it.copy(recurrence = recurrence) }
        applyAllFilters()
    }

    private fun applyAllFilters() {
        val state = _uiState.value
        val (filtered, sum) = applyAllFilters(
            state.allExpenses,
            state.transactionFilter,
            state.recurrence
        )

        _uiState.update {
            it.copy(
                filteredExpenses = filtered,
                sumTotal = sum
            )
        }
        Log.d("ExpensesVM", "Filters applied — ${filtered.size} items, Total = $sum")
    }
}