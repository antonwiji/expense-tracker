package com.deborebo.expensetracker.domain.usecase.budget

import com.deborebo.expensetracker.domain.model.Budget
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

data class BudgetSummary(
    val budget: Budget,
    val category: Category,
    val spent: Double
) {
    val progress: Float get() = if (budget.limitAmount > 0) (spent / budget.limitAmount).toFloat() else 0f
    val remaining: Double get() = budget.limitAmount - spent
}

class GetBudgetSummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    fun invoke(budget: Budget, category: Category): Flow<BudgetSummary> {
        val start = LocalDate.of(budget.year, budget.month, 1)
        val end = start.withDayOfMonth(start.lengthOfMonth())
        return transactionRepository
            .getCategoryExpenseBetween(budget.categoryId, start, end)
            .map { spent -> BudgetSummary(budget, category, spent) }
    }
}
