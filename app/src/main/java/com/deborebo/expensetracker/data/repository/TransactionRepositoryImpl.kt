package com.deborebo.expensetracker.data.repository

import com.deborebo.expensetracker.data.local.dao.TransactionDao
import com.deborebo.expensetracker.data.local.entity.TransactionEntity
import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.model.TransactionType
import com.deborebo.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    override suspend fun addTransaction(transaction: Transaction): Long {
        return dao.insert(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        dao.delete(transaction.toEntity())
    }

    override fun getAllTransactions(): Flow<List<Transaction>> =
        dao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    override suspend fun getTransactionById(id: Long): Transaction? =
        dao.getById(id)?.toDomain()

    override fun getTransactionsByDate(date: LocalDate): Flow<List<Transaction>> =
        dao.getTransactionsByDate(date.toString()).map { list -> list.map { it.toDomain() } }

    override fun getTransactionsBetween(start: LocalDate, end: LocalDate): Flow<List<Transaction>> =
        dao.getTransactionsBetween(start.toString(), end.toString()).map { list -> list.map { it.toDomain() } }

    override fun getRecentTransactions(limit: Int): Flow<List<Transaction>> =
        dao.getRecentTransactions(limit).map { list -> list.map { it.toDomain() } }

    override fun getTotalExpenseByDate(date: LocalDate): Flow<Double> =
        dao.getTotalExpenseByDate(date.toString())

    override fun getTotalExpenseBetween(start: LocalDate, end: LocalDate): Flow<Double> =
        dao.getTotalExpenseBetween(start.toString(), end.toString())

    override fun getCategoryExpenseBetween(categoryId: Long, start: LocalDate, end: LocalDate): Flow<Double> =
        dao.getCategoryExpenseBetween(categoryId, start.toString(), end.toString())

    private fun Transaction.toEntity() = TransactionEntity(
        id = id,
        amount = amount,
        type = type.name,
        categoryId = categoryId,
        note = note,
        date = date.toString()
    )

    private fun TransactionEntity.toDomain() = Transaction(
        id = id,
        amount = amount,
        type = TransactionType.valueOf(type),
        categoryId = categoryId,
        note = note,
        date = LocalDate.parse(date)
    )
}
