package com.deborebo.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.deborebo.expensetracker.data.local.AppDatabase
import com.deborebo.expensetracker.data.local.dao.BudgetDao
import com.deborebo.expensetracker.data.local.dao.CategoryDao
import com.deborebo.expensetracker.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        val db = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "expense_tracker.db"
        ).build()
        AppDatabase.seedCategories(db)
        return db
    }

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()
}
