package com.deborebo.expensetracker.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.model.TransactionType
import com.deborebo.expensetracker.domain.usecase.category.GetCategoriesUseCase
import com.deborebo.expensetracker.domain.usecase.transaction.AddTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AddTransactionUiState(
    val categories: List<Category> = emptyList(),
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val selectedCategoryId: Long? = null,
    val amount: String = "",
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransaction: AddTransactionUseCase,
    private val getCategories: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
    }

    fun onTypeChanged(type: TransactionType) {
        _uiState.update { it.copy(selectedType = type, selectedCategoryId = null) }
    }

    fun onCategorySelected(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onAmountChanged(amount: String) {
        _uiState.update { it.copy(amount = amount) }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onDateChanged(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun save() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid amount") }
            return
        }
        val categoryId = state.selectedCategoryId
        if (categoryId == null) {
            _uiState.update { it.copy(errorMessage = "Please select a category") }
            return
        }
        viewModelScope.launch {
            val result = addTransaction(
                Transaction(
                    amount = amount,
                    type = state.selectedType,
                    categoryId = categoryId,
                    note = state.note,
                    date = state.date
                )
            )
            if (result.isSuccess) {
                _uiState.update { it.copy(isSaved = true) }
            } else {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
