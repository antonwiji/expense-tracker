package com.deborebo.expensetracker.domain.usecase.category

import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.repository.CategoryRepository
import javax.inject.Inject

class AddCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): Result<Long> = runCatching {
        require(category.name.isNotBlank()) { "Category name must not be blank" }
        repository.addCategory(category)
    }
}
