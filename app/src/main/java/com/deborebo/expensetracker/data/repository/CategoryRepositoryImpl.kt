package com.deborebo.expensetracker.data.repository

import com.deborebo.expensetracker.data.local.dao.CategoryDao
import com.deborebo.expensetracker.data.local.entity.CategoryEntity
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> =
        dao.getAllCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun getCategoryById(id: Long): Category? =
        dao.getById(id)?.toDomain()

    override suspend fun addCategory(category: Category): Long =
        dao.insert(category.toEntity())

    override suspend fun deleteCategory(category: Category) {
        dao.delete(category.toEntity())
    }

    private fun Category.toEntity() = CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        isDefault = isDefault
    )

    private fun CategoryEntity.toDomain() = Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        isDefault = isDefault
    )
}
