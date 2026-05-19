package com.deborebo.expensetracker.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Budget(
    val id: Long = 0,
    val categoryId: Long,
    val limitAmount: Double,
    val month: Int,
    val year: Int
)
