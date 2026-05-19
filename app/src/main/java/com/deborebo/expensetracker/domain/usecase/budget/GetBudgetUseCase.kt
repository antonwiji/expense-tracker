package com.deborebo.expensetracker.domain.usecase.budget

import com.deborebo.expensetracker.domain.model.Budget
import com.deborebo.expensetracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBudgetUseCase @Inject constructor(
    private val repository: BudgetRepository
) {
    fun byMonth(month: Int, year: Int): Flow<List<Budget>> =
        repository.getBudgetsByMonth(month, year)

    suspend fun byCategoryAndMonth(categoryId: Long, month: Int, year: Int): Budget? =
        repository.getBudgetByCategoryAndMonth(categoryId, month, year)
}
