package com.example.money.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.money.data.models.Expense
import com.example.money.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.absoluteValue

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val incomeChangePercent: Double = 0.0,
    val expenseChangePercent: Double = 0.0,
    val incomeMonthly: List<Float> = emptyList(),
    val expenseMonthly: List<Float> = emptyList(),
    val monthLabels: List<String> = emptyList(),
    val recentExpenses: List<Expense> = emptyList()
)

class DashboardViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.expenseFlow.collectLatest { expenses ->
                updateDashboard(expenses)
            }
        }
    }

    private fun updateDashboard(expenses: List<Expense>) {
        val now = LocalDate.now()
        val todayStart = now.atStartOfDay()
        val last30 = todayStart.minusDays(30)
        val prev30 = last30.minusDays(30)

        val current = expenses.filter { it.date >= last30 && it.date < todayStart }
        val previous = expenses.filter { it.date >= prev30 && it.date < last30 }

        val incomeNow = current.filter { it.amount > 0 }.sumOf { it.amount }
        val incomeBefore = previous.filter { it.amount > 0 }.sumOf { it.amount }
        val expenseBefore = previous.filter { it.amount < 0 }.sumOf { it.amount.absoluteValue }
        val expenseNow = current.filter { it.amount < 0 }.sumOf { it.amount.absoluteValue }

        val (incomeMonthly, expenseMonthly, monthLabels) = calculateMonthlyBreakdown(expenses, now)

        _uiState.update {
            it.copy(
                totalIncome = incomeNow,
                totalExpense = expenseNow,
                incomeChangePercent = calculateChange(incomeBefore, incomeNow),
                expenseChangePercent = calculateChange(expenseBefore, expenseNow),
                incomeMonthly = incomeMonthly,
                expenseMonthly = expenseMonthly,
                monthLabels = monthLabels,
                recentExpenses = expenses.sortedByDescending { it.date }.take(5)
            )
        }

        Log.d(
            "DASHBOARD_VIEWMODEL", """
            ✅ Dashboard updated
            Income Now: $incomeNow, Before: $incomeBefore
            Expense Now: $expenseNow, Before: $expenseBefore
            Labels: $monthLabels
            Income: $incomeMonthly
            Expense: $expenseMonthly
        """.trimIndent()
        )
    }

    private fun calculateMonthlyBreakdown(
        expenses: List<Expense>,
        now: LocalDate
    ): Triple<List<Float>, List<Float>, List<String>> {
        val monthsBack = 3
        val formatter = DateTimeFormatter.ofPattern("MMM")

        val incomeMonthly = mutableListOf<Float>()
        val expenseMonthly = mutableListOf<Float>()
        val monthLabels = mutableListOf<String>()

        for (i in monthsBack downTo 0) {
            val monthStart = now.minusMonths(i.toLong()).withDayOfMonth(1).atStartOfDay()
            val monthEnd = monthStart.plusMonths(1)

            monthLabels.add(monthStart.toLocalDate().format(formatter))

            incomeMonthly.add(
                expenses.filter { it.amount > 0 && it.date >= monthStart && it.date < monthEnd }
                    .sumOf { it.amount }.toFloat()
            )

            expenseMonthly.add(
                expenses.filter { it.amount < 0 && it.date >= monthStart && it.date < monthEnd }
                    .sumOf { it.amount.absoluteValue }.toFloat()
            )
        }

        return Triple(incomeMonthly, expenseMonthly, monthLabels)
    }

    private fun calculateChange(old: Double, new: Double): Double {
        return if (old == 0.0) {
            if (new == 0.0) 0.0 else 100.0
        } else {
            ((new - old) / old) * 100
        }
    }
}

