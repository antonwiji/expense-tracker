package com.deborebo.expensetracker.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: String,
    val isDefault: Boolean = false
)
