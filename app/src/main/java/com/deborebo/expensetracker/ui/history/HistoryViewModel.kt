package com.deborebo.expensetracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.usecase.category.GetCategoriesUseCase
import com.deborebo.expensetracker.domain.usecase.transaction.DeleteTransactionUseCase
import com.deborebo.expensetracker.domain.usecase.transaction.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TransactionFilter { TODAY, THIS_WEEK, THIS_MONTH, ALL }

data class HistoryUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val activeFilter: TransactionFilter = TransactionFilter.ALL,
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getTransactions: GetTransactionsUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val getCategories: GetCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val _filter = MutableStateFlow(TransactionFilter.ALL)

    init {
        viewModelScope.launch {
            getCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
        viewModelScope.launch {
            @OptIn(ExperimentalCoroutinesApi::class)
            _filter.flatMapLatest { filter ->
                when (filter) {
                    TransactionFilter.TODAY -> getTransactions.today()
                    TransactionFilter.THIS_WEEK -> getTransactions.thisWeek()
                    TransactionFilter.THIS_MONTH -> getTransactions.thisMonth()
                    TransactionFilter.ALL -> getTransactions.all()
                }
            }.collect { list ->
                _uiState.update { it.copy(transactions = list, isLoading = false) }
            }
        }
    }

    fun setFilter(filter: TransactionFilter) {
        _filter.value = filter
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun delete(transaction: Transaction) {
        viewModelScope.launch { deleteTransaction(transaction) }
    }
}
