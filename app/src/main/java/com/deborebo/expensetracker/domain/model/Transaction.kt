package com.deborebo.expensetracker.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalDate

enum class TransactionType { INCOME, EXPENSE }

@Immutable
data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val note: String = "",
    val date: LocalDate = LocalDate.now()
)
