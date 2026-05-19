package com.deborebo.expensetracker.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.repository.CategoryRepository
import com.deborebo.expensetracker.domain.usecase.category.AddCategoryUseCase
import com.deborebo.expensetracker.domain.usecase.category.GetCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val getCategories: GetCategoriesUseCase,
    private val addCategory: AddCategoryUseCase,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getCategories().collect { list ->
                _uiState.update { it.copy(categories = list, isLoading = false) }
            }
        }
    }

    fun addCustomCategory(name: String, icon: String, color: String) {
        viewModelScope.launch {
            val result = addCategory(Category(name = name, icon = icon, color = color))
            if (result.isFailure) {
                _uiState.update { it.copy(errorMessage = result.exceptionOrNull()?.message) }
            }
        }
    }

    fun deleteCategory(category: Category) {
        if (category.isDefault) return
        viewModelScope.launch { categoryRepository.deleteCategory(category) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
