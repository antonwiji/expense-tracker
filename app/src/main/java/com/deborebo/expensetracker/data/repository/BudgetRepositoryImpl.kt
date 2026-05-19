package com.deborebo.expensetracker.data.repository

import com.deborebo.expensetracker.data.local.dao.BudgetDao
import com.deborebo.expensetracker.data.local.entity.BudgetEntity
import com.deborebo.expensetracker.domain.model.Budget
import com.deborebo.expensetracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val dao: BudgetDao
) : BudgetRepository {

    override suspend fun addBudget(budget: Budget): Long =
        dao.insert(budget.toEntity())

    override suspend fun deleteBudget(budget: Budget) {
        dao.delete(budget.toEntity())
    }

    override fun getBudgetsByMonth(month: Int, year: Int): Flow<List<Budget>> =
        dao.getBudgetsByMonth(month, year).map { list -> list.map { it.toDomain() } }

    override suspend fun getBudgetByCategoryAndMonth(categoryId: Long, month: Int, year: Int): Budget? =
        dao.getBudgetByCategoryAndMonth(categoryId, month, year)?.toDomain()

    private fun Budget.toEntity() = BudgetEntity(
        id = id,
        categoryId = categoryId,
        limitAmount = limitAmount,
        month = month,
        year = year
    )

    private fun BudgetEntity.toDomain() = Budget(
        id = id,
        categoryId = categoryId,
        limitAmount = limitAmount,
        month = month,
        year = year
    )
}
