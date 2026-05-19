package com.deborebo.expensetracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.usecase.budget.GetBudgetSummaryUseCase
import com.deborebo.expensetracker.domain.usecase.budget.GetBudgetUseCase
import com.deborebo.expensetracker.domain.usecase.budget.BudgetSummary
import com.deborebo.expensetracker.domain.usecase.category.GetCategoriesUseCase
import com.deborebo.expensetracker.domain.usecase.transaction.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DashboardUiState(
    val todayExpense: Double = 0.0,
    val monthExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val budgetSummaries: List<BudgetSummary> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val getBudget: GetBudgetUseCase,
    private val getBudgetSummary: GetBudgetSummaryUseCase,
    private val getCategories: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        val today = LocalDate.now()

        viewModelScope.launch {
            combine(
                getTransactions.recent(5),
                getCategories()
            ) { recent, categories -> Pair(recent, categories) }
                .collect { (recent, categories) ->
                    _uiState.update { it.copy(recentTransactions = recent, categories = categories, isLoading = false) }
                }
        }

        viewModelScope.launch {
            getTransactions.today()
                .map { list -> list.filter { it.type.name == "EXPENSE" }.sumOf { it.amount } }
                .collect { total -> _uiState.update { it.copy(todayExpense = total) } }
        }

        viewModelScope.launch {
            getTransactions.thisMonth()
                .map { list -> list.filter { it.type.name == "EXPENSE" }.sumOf { it.amount } }
                .collect { total -> _uiState.update { it.copy(monthExpense = total) } }
        }

        viewModelScope.launch {
            combine(
                getBudget.byMonth(today.monthValue, today.year),
                getCategories()
            ) { budgets, categories -> Pair(budgets, categories) }
                .collect { (budgets, categories) ->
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
}
