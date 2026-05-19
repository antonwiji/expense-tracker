package com.deborebo.expensetracker.domain.usecase.category

import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Category>> = repository.getAllCategories()
}
