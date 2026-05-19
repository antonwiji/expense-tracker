package com.deborebo.expensetracker.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deborebo.expensetracker.domain.model.Category
import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.model.TransactionType
import com.deborebo.expensetracker.domain.usecase.category.GetCategoriesUseCase
import com.deborebo.expensetracker.domain.usecase.transaction.DeleteTransactionUseCase
import com.deborebo.expensetracker.domain.usecase.transaction.GetTransactionByIdUseCase
import com.deborebo.expensetracker.ui.theme.ExpenseRed
import com.deborebo.expensetracker.ui.theme.IncomeGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

private val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

data class DetailUiState(
    val transaction: Transaction? = null,
    val category: Category? = null,
    val isDeleted: Boolean = false
)

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTransactionById: GetTransactionByIdUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val getCategories: GetCategoriesUseCase
) : ViewModel() {

    private val id: Long = checkNotNull(savedStateHandle["id"])
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val tx = getTransactionById(id)
            _uiState.update { it.copy(transaction = tx) }
            if (tx != null) {
                getCategories().take(1).collect { list ->
                    _uiState.update { it.copy(category = list.find { c -> c.id == tx.categoryId }) }
                }
            }
        }
    }

    fun delete() {
        val tx = _uiState.value.transaction ?: return
        viewModelScope.launch {
            deleteTransaction(tx)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    @Suppress("UNUSED_PARAMETER") id: Long,
    onNavigateBack: () -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction Detail") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        val tx = state.transaction
        if (tx == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailRow("Type", tx.type.name.lowercase().replaceFirstChar { it.uppercase() })
                    DetailRow("Amount", rupiahFormat.format(tx.amount),
                        valueColor = if (tx.type == TransactionType.INCOME) IncomeGreen else ExpenseRed)
                    DetailRow("Category", "${state.category?.icon ?: ""} ${state.category?.name ?: "Unknown"}")
                    DetailRow("Date", tx.date.toString())
                    if (tx.note.isNotBlank()) DetailRow("Note", tx.note)
                }
            }

            Button(
                onClick = viewModel::delete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete Transaction")
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.Medium, color = valueColor, style = MaterialTheme.typography.bodyMedium)
    }
}
