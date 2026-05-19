package com.deborebo.expensetracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.deborebo.expensetracker.data.local.dao.BudgetDao
import com.deborebo.expensetracker.data.local.dao.CategoryDao
import com.deborebo.expensetracker.data.local.dao.TransactionDao
import com.deborebo.expensetracker.data.local.entity.BudgetEntity
import com.deborebo.expensetracker.data.local.entity.CategoryEntity
import com.deborebo.expensetracker.data.local.entity.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
        }
    }

    companion object {
        val defaultCategories = listOf(
            CategoryEntity(name = "Food & Drinks",  icon = "🍜", color = "#FF6B6B", isDefault = true),
            CategoryEntity(name = "Transport",      icon = "🚗", color = "#4ECDC4", isDefault = true),
            CategoryEntity(name = "Shopping",       icon = "🛍️", color = "#45B7D1", isDefault = true),
            CategoryEntity(name = "Bills",          icon = "⚡", color = "#FFA07A", isDefault = true),
            CategoryEntity(name = "Health",         icon = "💊", color = "#98D8C8", isDefault = true),
            CategoryEntity(name = "Entertainment",  icon = "🎮", color = "#DDA0DD", isDefault = true),
            CategoryEntity(name = "Education",      icon = "📚", color = "#F0E68C", isDefault = true),
            CategoryEntity(name = "Others",         icon = "📦", color = "#D3D3D3", isDefault = true),
            CategoryEntity(name = "Salary",         icon = "💰", color = "#90EE90", isDefault = true),
            CategoryEntity(name = "Freelance",      icon = "💻", color = "#87CEEB", isDefault = true)
        )

        fun seedCategories(database: AppDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = database.categoryDao()
                if (dao.getCount() == 0) {
                    dao.insertAll(defaultCategories)
                }
            }
        }
    }
}
