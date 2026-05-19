package com.deborebo.expensetracker.domain.usecase.budget

import com.deborebo.expensetracker.domain.model.Budget
import com.deborebo.expensetracker.domain.repository.BudgetRepository
import javax.inject.Inject

class AddBudgetUseCase @Inject constructor(
    private val repository: BudgetRepository
) {
    suspend operator fun invoke(budget: Budget): Result<Long> = runCatching {
        require(budget.limitAmount > 0) { "Budget limit must be greater than 0" }
        repository.addBudget(budget)
    }
}
