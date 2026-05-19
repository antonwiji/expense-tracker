package com.deborebo.expensetracker.domain.usecase.transaction

import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.deleteTransaction(transaction)
    }
}
