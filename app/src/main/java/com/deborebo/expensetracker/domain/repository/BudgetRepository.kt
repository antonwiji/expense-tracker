package com.deborebo.expensetracker.domain.repository

import com.deborebo.expensetracker.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    suspend fun addBudget(budget: Budget): Long
    suspend fun deleteBudget(budget: Budget)
    fun getBudgetsByMonth(month: Int, year: Int): Flow<List<Budget>>
    suspend fun getBudgetByCategoryAndMonth(categoryId: Long, month: Int, year: Int): Budget?
}
