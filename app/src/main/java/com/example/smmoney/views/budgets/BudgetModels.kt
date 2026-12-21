package com.example.smmoney.views.budgets

import com.example.smmoney.misc.Enums
import com.example.smmoney.records.CategoryClass
import java.util.GregorianCalendar

enum class BudgetSortType(val id: Int) {
    CATEGORY(Enums.kBudgetsSortTypeCategory),
    ACTUAL(Enums.kBudgetsSortTypeActual),
    BUDGETED(Enums.kBudgetsSortTypeBudgeted),
    PERCENTAGE(Enums.kBudgetsSortTypePercentage),
    VARIANCE(Enums.kBudgetsSortTypeVariance);

    companion object {
        fun fromId(id: Int): BudgetSortType = entries.find { it.id == id } ?: CATEGORY
    }
}

enum class BudgetSortOrder(val id: Int) {
    ASCENDING(Enums.kBudgetsSortOrderAscending),
    DESCENDING(Enums.kBudgetsSortOrderDescending);

    companion object {
        fun fromId(id: Int): BudgetSortOrder = entries.find { it.id == id } ?: ASCENDING
    }
}

data class BudgetItem(
    val category: CategoryClass,
    val name: String,
    val type: Int, // Enums.kCategoryIncome or Enums.kCategoryExpense
    val spent: Double,
    val budget: Double,
    val variance: Double,
    val isUnbudgeted: Boolean = false
)

data class BudgetSummary(
    val actualIncome: Double = 0.0,
    val budgetedIncome: Double = 0.0,
    val incomeVariance: Double = 0.0,
    val actualExpense: Double = 0.0,
    val budgetedExpense: Double = 0.0,
    val expenseVariance: Double = 0.0,
    val actualNet: Double = 0.0,
    val budgetedNet: Double = 0.0,
    val netVariance: Double = 0.0
)

data class BudgetPeriodRange(
    val startDate: GregorianCalendar,
    val endDate: GregorianCalendar,
    val periodType: Int,
    val formattedRange: String,
    val formattedAnchorSummary: String,
    val progressPercent: Double,
    val isCurrentPeriod: Boolean
)

data class BudgetsUiState(
    val isLoading: Boolean = false,
    val periodRange: BudgetPeriodRange? = null,
    val summary: BudgetSummary = BudgetSummary(),
    val incomeItems: List<BudgetItem> = emptyList(),
    val expenseItems: List<BudgetItem> = emptyList(),
    val unbudgetedItems: List<BudgetItem> = emptyList(),
    val isIncomeExpanded: Boolean = true,
    val isExpenseExpanded: Boolean = true,
    val isUnbudgetedExpanded: Boolean = false,
    val showUnbudgeted: Boolean = false,
    val showCents: Boolean = true,
    val sortType: BudgetSortType = BudgetSortType.CATEGORY,
    val sortOrder: BudgetSortOrder = BudgetSortOrder.ASCENDING
)
