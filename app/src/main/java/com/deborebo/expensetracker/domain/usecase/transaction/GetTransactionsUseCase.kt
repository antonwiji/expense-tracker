package com.deborebo.expensetracker.domain.usecase.transaction

import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    fun all(): Flow<List<Transaction>> = repository.getAllTransactions()

    fun today(): Flow<List<Transaction>> = repository.getTransactionsByDate(LocalDate.now())

    fun thisWeek(): Flow<List<Transaction>> {
        val today = LocalDate.now()
        val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
        return repository.getTransactionsBetween(startOfWeek, today)
    }

    fun thisMonth(): Flow<List<Transaction>> {
        val today = LocalDate.now()
        val startOfMonth = today.withDayOfMonth(1)
        return repository.getTransactionsBetween(startOfMonth, today)
    }

    fun recent(limit: Int = 5): Flow<List<Transaction>> = repository.getRecentTransactions(limit)
}
