package com.deborebo.expensetracker.domain.repository

import com.deborebo.expensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TransactionRepository {
    suspend fun addTransaction(transaction: Transaction): Long
    suspend fun deleteTransaction(transaction: Transaction)
    fun getAllTransactions(): Flow<List<Transaction>>
    suspend fun getTransactionById(id: Long): Transaction?
    fun getTransactionsByDate(date: LocalDate): Flow<List<Transaction>>
    fun getTransactionsBetween(start: LocalDate, end: LocalDate): Flow<List<Transaction>>
    fun getRecentTransactions(limit: Int): Flow<List<Transaction>>
    fun getTotalExpenseByDate(date: LocalDate): Flow<Double>
    fun getTotalExpenseBetween(start: LocalDate, end: LocalDate): Flow<Double>
    fun getCategoryExpenseBetween(categoryId: Long, start: LocalDate, end: LocalDate): Flow<Double>
}
