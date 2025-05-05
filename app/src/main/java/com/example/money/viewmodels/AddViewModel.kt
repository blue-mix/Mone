package com.example.money.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.money.data.db
import com.example.money.data.models.Category
import com.example.money.data.models.Expense
import com.example.money.data.models.Recurrence
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.RealmResults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

data class AddScreenState(
    val amount: String = "",
    val recurrence: Recurrence = Recurrence.None,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val category: Category? = null,
    val categories: RealmResults<Category>? = null,
    val isSubmitting: Boolean = false,
    val error: String? = null
)

class AddViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddScreenState())
    val uiState: StateFlow<AddScreenState> = _uiState.asStateFlow()

    init {
        _uiState.update { currentState ->
            currentState.copy(
                categories = db.query<Category>().find()
            )
        }
    }


    fun setAmount(amount: String) {
        var parsed = amount.toDoubleOrNull()

        if (amount.isEmpty()) {
            parsed = 0.0
        }

        if (parsed != null) {
            _uiState.update { currentState ->
                currentState.copy(
                    amount = amount.trim().ifEmpty { "0" },
                )
            }
        }
    }

    fun setRecurrence(recurrence: Recurrence) {
        _uiState.update { currentState ->
            currentState.copy(
                recurrence = recurrence,
            )
        }
    }

    fun setDate(date: LocalDate) {
        _uiState.update { currentState ->
            currentState.copy(
                date = date,
            )
        }
    }

    fun setNote(note: String) {
        _uiState.update { currentState ->
            currentState.copy(
                note = note,
            )
        }
    }

    fun setCategory(category: Category) {
        _uiState.update { currentState ->
            currentState.copy(
                category = category,
            )
        }
    }

    private fun isValidSubmission(): Boolean {
        val amount = _uiState.value.amount.toDoubleOrNull() ?: return false
        return amount > 0.0 && _uiState.value.category != null
    }

//    fun submitExpense() {
//        if (_uiState.value.category != null) {
//            viewModelScope.launch(Dispatchers.IO) {
//                val now = LocalDateTime.now()
//                db.write {
//                    this.copyToRealm(
//                        Expense.create(
//                            _uiState.value.amount.toDouble(),
//                            _uiState.value.recurrence,
//                            _uiState.value.date.atTime(now.hour, now.minute, now.second),
//                            _uiState.value.note,
//                            this.query<Category>("_id == $0", _uiState.value.category!!._id)
//                                .find().first(),
//                        )
//                    )
//                }
//                _uiState.update { currentState ->
//                    currentState.copy(
//                        amount = "",
//                        recurrence = Recurrence.None,
//                        date = LocalDate.now(),
//                        note = "",
//                        category = null,
//                        categories = null
//                    )
//                }
//            }
//        }
//    }

    fun submitExpense() {
        val current = _uiState.value
        val amount = current.amount.toDoubleOrNull()

        if (amount == null || amount <= 0.0 || current.category == null) return

        _uiState.update { it.copy(isSubmitting = true, error = null) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val now = LocalDateTime.now()
                db.write {
                    this.copyToRealm(
                        Expense.create(
                            amount,
                            current.recurrence,
                            current.date.atTime(now.hour, now.minute, now.second),
                            current.note,
                            this.query<Category>("_id == $0", current.category._id).find().first()
                        )
                    )
                }

                _uiState.update {
                    it.copy(
                        amount = "",
                        recurrence = Recurrence.None,
                        date = LocalDate.now(),
                        note = "",
                        category = null,
                        categories = db.query<Category>().find(),
                        isSubmitting = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, error = "Failed to save expense.") }
            }
        }
    }


}