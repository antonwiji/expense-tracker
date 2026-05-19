package com.deborebo.expensetracker.domain.usecase.transaction

import com.deborebo.expensetracker.domain.model.Transaction
import com.deborebo.expensetracker.domain.repository.TransactionRepository
import javax.inject.Inject

class AddTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction): Result<Long> = runCatching {
        require(transaction.amount > 0) { "Amount must be greater than 0" }
        repository.addTransaction(transaction)
    }
}
