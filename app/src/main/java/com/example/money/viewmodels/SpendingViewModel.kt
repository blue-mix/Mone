package com.example.money.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.money.data.models.CategorySpending
import com.example.money.data.models.Expense
import com.example.money.data.models.toCategorySpendingList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class TransactionFilterType { CREDIT, DEBIT }

data class SpendingUiState(
    val allExpenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val categories: List<CategorySpending> = emptyList(),
    val totalAmount: Double = 0.0,
    val fromDate: LocalDate = LocalDate.now().minusDays(30),
    val toDate: LocalDate = LocalDate.now(),
    val transactionFilter: TransactionFilterType = TransactionFilterType.DEBIT
)

class SpendingViewModel(
    private val expensesViewModel: ExpensesViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpendingUiState())
    val uiState: StateFlow<SpendingUiState> = _uiState.asStateFlow()

    init {
        observeExpenses()
    }

    private fun observeExpenses() {
        viewModelScope.launch {
            expensesViewModel.uiState.collect { expenseState ->
                val newExpenses = expenseState.allExpenses
                _uiState.update { it.copy(allExpenses = newExpenses) }

                // Apply current date and transaction filter after update
                applyDateFilter(
                    from = _uiState.value.fromDate,
                    to = _uiState.value.toDate,
                    filter = _uiState.value.transactionFilter
                )
            }
        }
    }

    private fun applyDateFilter(from: LocalDate, to: LocalDate, filter: TransactionFilterType) {
        val fromDateTime = from.atStartOfDay()
        val toDateTime = to.plusDays(1).atStartOfDay() // inclusive 'to' date

        val filtered = _uiState.value.allExpenses.filter { expense ->
            expense.date >= fromDateTime && expense.date < toDateTime
        }.filter {
            when (filter) {
                TransactionFilterType.DEBIT -> it.amount < 0
                TransactionFilterType.CREDIT -> it.amount > 0
            }
        }

        val categorySpending = filtered.toCategorySpendingList()
        val total = categorySpending.sumOf { it.amount }

        _uiState.update {
            it.copy(
                fromDate = from,
                toDate = to,
                transactionFilter = filter,
                filteredExpenses = filtered,
                categories = categorySpending,
                totalAmount = total
            )
        }
    }

    fun setDateRange(from: LocalDate, to: LocalDate) {
        applyDateFilter(from, to, _uiState.value.transactionFilter)
    }

    fun setTransactionTypeFilter(filter: TransactionFilterType) {
        applyDateFilter(_uiState.value.fromDate, _uiState.value.toDate, filter)
    }
}
