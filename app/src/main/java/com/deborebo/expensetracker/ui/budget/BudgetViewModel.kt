package com.deborebo.expensetracker.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deborebo.expensetracker.domain.model.Budget
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.usecase.budget.AddBudgetUseCase
import com.deborebo.expensetracker.domain.usecase.budget.BudgetSummary
import com.deborebo.expensetracker.domain.usecase.budget.GetBudgetSummaryUseCase
import com.deborebo.expensetracker.domain.usecase.budget.GetBudgetUseCase
import com.deborebo.expensetracker.domain.usecase.category.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class BudgetUiState(
    val budgetSummaries: List<BudgetSummary> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val currentMonth: Int = LocalDate.now().monthValue,
    val currentYear: Int = LocalDate.now().year,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val getBudget: GetBudgetUseCase,
    private val addBudget: AddBudgetUseCase,
    private val getBudgetSummary: GetBudgetSummaryUseCase,
    private val getCategories: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    init {
        loadBudgets()
    }

    private fun loadBudgets() {
        val today = LocalDate.now()
        viewModelScope.launch {
            combine(
                getBudget.byMonth(today.monthValue, today.year),
                getCategories()
            ) { budgets, categories -> Pair(budgets, categories) }
                .collect { (budgets, categories) ->
                    _uiState.update { it.copy(categories = categories, isLoading = false) }
                    val summaries = mutableListOf<BudgetSummary>()
                    budgets.forEach { budget ->
                        val category = categories.find { it.id == budget.categoryId } ?: return@forEach
                        getBudgetSummary.invoke(budget, category)
                            .take(1)
                            .collect { summary -> summaries.add(summary) }
                    }
                    _uiState.update { it.copy(budgetSummaries = summaries) }
                }
        }
    }

    fun saveBudget(categoryId: Long, limitAmount: Double) {
        val state = _uiState.value
        viewModelScope.launch {
            val result = addBudget(
                Budget(
                    categoryId = categoryId,
                    limitAmount = limitAmount,
                    month = state.currentMonth,
                    year = state.currentYear
                )
            )
            if (result.isSuccess) {
                _uiState.update { it.copy(successMessage = "Budget saved") }
                loadBudgets()
            } else {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
