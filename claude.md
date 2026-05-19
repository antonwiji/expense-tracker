# Initial Prompt — Daily Expense Tracker Android App

## Project Overview

Build an Android **daily expense tracker** app using **Kotlin** with **MVVM + Clean Architecture**. This is MVP Phase 1 covering core features: transaction recording, categories, summary dashboard, and budget management.
 
---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Local Database | Room |
| Dependency Injection | Hilt |
| Async | Kotlin Coroutines + Flow |
| Navigation | Jetpack Navigation Compose |
| Build System | Gradle (KSP) |
 
---

## Package Structure

```
com.example.expenses/
├── di/                          # Hilt modules (AppModule, DatabaseModule)
├── ui/
│   ├── dashboard/               # DashboardScreen + DashboardViewModel
│   ├── transaction/             # AddTransactionScreen + AddTransactionViewModel
│   ├── history/                 # HistoryScreen + HistoryViewModel
│   ├── budget/                  # BudgetScreen + BudgetViewModel
│   ├── category/                # CategoryScreen + CategoryViewModel
│   ├── theme/                   # Theme.kt, Color.kt, Type.kt
│   └── navigation/              # NavGraph.kt, Screen.kt
├── domain/
│   ├── model/                   # Transaction.kt, Category.kt, Budget.kt
│   ├── repository/              # TransactionRepository.kt (interface)
│   │                            # CategoryRepository.kt (interface)
│   │                            # BudgetRepository.kt (interface)
│   └── usecase/
│       ├── transaction/         # AddTransactionUseCase, GetTransactionsUseCase
│       │                        # DeleteTransactionUseCase, GetTransactionByIdUseCase
│       ├── budget/              # AddBudgetUseCase, GetBudgetUseCase
│       │                        # GetBudgetSummaryUseCase
│       └── category/            # GetCategoriesUseCase, AddCategoryUseCase
└── data/
    ├── local/
    │   ├── AppDatabase.kt
    │   ├── dao/                 # TransactionDao.kt, CategoryDao.kt, BudgetDao.kt
    │   └── entity/              # TransactionEntity.kt, CategoryEntity.kt
    │                            # BudgetEntity.kt
    └── repository/              # TransactionRepositoryImpl.kt
                                 # CategoryRepositoryImpl.kt
                                 # BudgetRepositoryImpl.kt
```
 
---

## Domain Models

```kotlin
// TransactionType
enum class TransactionType { INCOME, EXPENSE }
 
// Transaction
data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Long,
    val note: String = "",
    val date: LocalDate = LocalDate.now()
)
 
// Category
data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,       // emoji or icon name
    val color: String,      // hex color string, e.g. "#FF5733"
    val isDefault: Boolean = false
)
 
// Budget
data class Budget(
    val id: Long = 0,
    val categoryId: Long,
    val limitAmount: Double,
    val month: Int,         // 1-12
    val year: Int
)
```
 
---

## MVP Phase 1 Features

### 1. Dashboard Screen
- Total spending today
- Total spending this month
- Budget progress for the current month (if set)
- Recent transactions list (last 5 items)
- Quick-add transaction button (FAB)
### 2. Add Transaction Screen
- Amount input (numeric, must be > 0)
- Type selector: Income / Expense
- Category picker (icon grid)
- Note input (optional)
- Date picker (default: today)
- Save button
### 3. History Screen
- All transactions sorted by most recent
- Filter by: Today, This Week, This Month, All
- Swipe-to-delete transaction
- Tap to view detail
### 4. Budget Screen
- List of categories with their budget limits
- Progress bar per category (spent vs limit)
- Add / edit budget per category per month
- Color indicator: green (<70%), yellow (70–90%), red (>90%)
### 5. Category Management
- List of available default categories
- Add custom category (name + emoji icon + color)
- Default categories cannot be deleted
---

## Default Categories (Seed Data)

```kotlin
val defaultCategories = listOf(
    Category(name = "Food & Drinks",  icon = "🍜", color = "#FF6B6B"),
    Category(name = "Transport",      icon = "🚗", color = "#4ECDC4"),
    Category(name = "Shopping",       icon = "🛍️", color = "#45B7D1"),
    Category(name = "Bills",          icon = "⚡", color = "#FFA07A"),
    Category(name = "Health",         icon = "💊", color = "#98D8C8"),
    Category(name = "Entertainment",  icon = "🎮", color = "#DDA0DD"),
    Category(name = "Education",      icon = "📚", color = "#F0E68C"),
    Category(name = "Others",         icon = "📦", color = "#D3D3D3"),
    Category(name = "Salary",         icon = "💰", color = "#90EE90", isDefault = true),
    Category(name = "Freelance",      icon = "💻", color = "#87CEEB", isDefault = true)
)
```
 
---

## Data Flow

```
Screen (Compose)
  └─► ViewModel (StateFlow / UiState)
        └─► UseCase
              └─► Repository (interface)
                    └─► RepositoryImpl
                          └─► DAO (Room)
                                └─► SQLite Database
```

Use `sealed class UiState<T>` for each screen state:
```kotlin
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
```
 
---

## Coding Conventions

- All database queries must use `suspend fun` or return `Flow`
- ViewModels must not import anything directly from the `data` layer
- Repository implementations are always `internal` — only Hilt knows about them
- Use `@Immutable` on data classes consumed by Compose
- Currency format: Indonesian Rupiah (`NumberFormat.getCurrencyInstance(Locale("id", "ID"))`)
---

## Instructions for Claude Code

Please build this project step by step in the following order:

1. **Project setup** — Create a new Android project, add all dependencies in `build.gradle`, set up Hilt in the `Application` class
2. **Data layer** — Create Entity, DAO, AppDatabase, and seed the default categories
3. **Domain layer** — Create models, repository interfaces, and all use cases
4. **DI modules** — Create Hilt modules for database and repository bindings
5. **UI layer** — Build screens one by one starting from Dashboard → Add Transaction → History → Budget
6. **Navigation** — Connect all screens with NavGraph
   After completing each step, show a summary of files created before moving to the next step. If any architectural decision needs to be confirmed, ask before proceeding.