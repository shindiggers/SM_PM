package com.example.smmoney.views.budgets

import android.content.Context
import com.example.smmoney.SMMoney
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import com.example.smmoney.records.CategoryBudgetClass
import com.example.smmoney.records.CategoryClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Comparator
import java.util.GregorianCalendar
import kotlin.math.abs
import kotlin.math.round

object BudgetRepository {

    suspend fun loadBudgetData(
        currentDate: GregorianCalendar,
        budgetPeriod: Int,
        sortType: BudgetSortType,
        sortOrder: BudgetSortOrder,
        context: Context = SMMoney.getAppContext()
    ): BudgetsUiState = withContext(Dispatchers.IO) {
        val start = BudgetCalculationEngine.getStartOfPeriod(currentDate, budgetPeriod)
        val end = BudgetCalculationEngine.getEndOfPeriod(currentDate, budgetPeriod, context)

        val hideZeroActuals = Prefs.getBooleanPref(Prefs.BUDGETHIDEZEROSACTUALS)
        val showUnbudgeted = Prefs.getBooleanPref(Prefs.BUDGETSHOWUNBUDGETED)
        val includeUnbudgetedInTotals = Prefs.getBooleanPref(Prefs.BUDGETINCLUDEUNBUDGETED)
        val showCents = Prefs.getBooleanPref(Prefs.BUDGETSHOWCENTS)

        val isIncomeExpanded = Prefs.getBooleanPref(Prefs.COLLAPSE_INCOME)
        val isExpenseExpanded = Prefs.getBooleanPref(Prefs.COLLAPSE_EXPENSES)
        val isUnbudgetedExpanded = Prefs.getBooleanPref(Prefs.COLLAPSE_UNBUDGETED)

        // 1. Income categories
        val incomesRaw = CategoryClass.queryIncomeCategoriesWithBudgets() ?: emptyList()
        val expensesRaw = CategoryClass.queryExpenseCategoriesWithBudgets() ?: emptyList()
        val unbudgetedRaw = if (showUnbudgeted) {
            CategoryClass.queryNonBudgettedCategories() ?: emptyList()
        } else {
            emptyList()
        }

        val incomeItems = mutableListOf<BudgetItem>()
        val expenseItems = mutableListOf<BudgetItem>()
        var totalIncomeSpent = 0.0
        var totalIncomeBudgeted = 0.0
        var totalExpenseSpent = 0.0
        var totalExpenseBudgeted = 0.0

        // Discover all parent categories that have includeSubcategories = true across ALL categories
        // Note: CategoryClass(pk) only loads 'category'. We MUST call c.includeSubcategories
        // (which invokes hydrate() internally) to read the actual database flag!
        val absorbingParentPrefixes = mutableSetOf<String>()

        for (c in (incomesRaw + expensesRaw + unbudgetedRaw)) {
            val catName = c.category
            if (c.includeSubcategories && !catName.isNullOrEmpty()) {
                absorbingParentPrefixes.add("${catName.lowercase()}:")
            }
        }

        fun isAbsorbedSubcategory(catName: String?): Boolean {
            if (catName.isNullOrEmpty()) return false
            val lower = catName.lowercase()
            return absorbingParentPrefixes.any { prefix -> lower.startsWith(prefix) }
        }

        for (c in incomesRaw) {
            if (isAbsorbedSubcategory(c.category)) continue

            val spentRaw = CategoryClass.querySpentInCategory(c.category, c.includeSubcategories, start, end)
            val budgetRaw = round(c.budgetLimit(start, end) * 100.0) / 100.0
            val spent = round(spentRaw * 100.0) / 100.0

            if (spent != 0.0 || budgetRaw != 0.0 || !hideZeroActuals) {
                val variance = BudgetCalculationEngine.computeVariance(spent, budgetRaw, isExpenseOrUnbudgeted = false)
                incomeItems.add(
                    BudgetItem(
                        category = c,
                        name = c.category,
                        type = Enums.kCategoryIncome,
                        spent = spent,
                        budget = budgetRaw,
                        variance = variance,
                        isUnbudgeted = false
                    )
                )
            }
            totalIncomeSpent += spent
            totalIncomeBudgeted += budgetRaw
        }

        // 2. Expense categories
        for (c in expensesRaw) {
            if (isAbsorbedSubcategory(c.category)) continue

            val spentRaw = CategoryClass.querySpentInCategory(c.category, c.includeSubcategories, start, end)
            val budgetRaw = round(c.budgetLimit(start, end) * 100.0) / 100.0
            // Store true signed amount from database (expenses are negative, e.g. -222.0)
            val spent = round(spentRaw * 100.0) / 100.0

            if (spent != 0.0 || budgetRaw != 0.0 || !hideZeroActuals) {
                // For expenses: spending is negative (e.g. -222.0) while refunds are positive (e.g. +100.0).
                // Variance = budget - (-spent) = budget + spent:
                // - Regular expense: budget 400 + (-222) = +178 (ahead)
                // - Overspend: budget 400 + (-600) = -200 (behind)
                // - Refund edge case: budget 1000 + (+100) = +1100 (ahead)
                val variance = budgetRaw + spent
                expenseItems.add(
                    BudgetItem(
                        category = c,
                        name = c.category,
                        type = Enums.kCategoryExpense,
                        spent = spent,
                        budget = budgetRaw,
                        variance = variance,
                        isUnbudgeted = false
                    )
                )
            }
            // For summary calculations, net expense is subtracted:
            totalExpenseSpent += if (spent < 0) abs(spent) else -spent
            totalExpenseBudgeted += budgetRaw
        }

        // 3. Non-budgeted categories
        val unbudgetedItems = mutableListOf<BudgetItem>()
        var totalUnbudgetedSpent = 0.0
        if (showUnbudgeted) {
            for (c in unbudgetedRaw) {
                if (isAbsorbedSubcategory(c.category)) continue

                val spentRaw = CategoryClass.querySpentInCategory(c.category, c.includeSubcategories, start, end)
                // Store true signed amount from database (expenses are negative, e.g. -222.0)
                val spent = round(spentRaw * 100.0) / 100.0

                if (spent != 0.0 || !hideZeroActuals) {
                    val variance = 0.0 + spent
                    unbudgetedItems.add(
                        BudgetItem(
                            category = c,
                            name = c.category,
                            type = c.type,
                            spent = spent,
                            budget = 0.0,
                            variance = variance,
                            isUnbudgeted = true
                        )
                    )
                }
                totalUnbudgetedSpent += abs(spent)
            }
        }

        // Sort items
        val comparator = getComparator(sortType, sortOrder)
        incomeItems.sortWith(comparator)
        expenseItems.sortWith(comparator)
        unbudgetedItems.sortWith(comparator)

        // Summary calculations
        var finalActualExpense = totalExpenseSpent
        if (includeUnbudgetedInTotals) {
            finalActualExpense += abs(totalUnbudgetedSpent)
        }
        val incomeVariance = totalIncomeSpent - totalIncomeBudgeted
        val expenseVariance = totalExpenseBudgeted - finalActualExpense
        val actualNet = totalIncomeSpent - finalActualExpense
        val budgetedNet = totalIncomeBudgeted - totalExpenseBudgeted
        val netVariance = incomeVariance + expenseVariance

        val summary = BudgetSummary(
            actualIncome = totalIncomeSpent,
            budgetedIncome = totalIncomeBudgeted,
            incomeVariance = incomeVariance,
            actualExpense = finalActualExpense,
            budgetedExpense = totalExpenseBudgeted,
            expenseVariance = expenseVariance,
            actualNet = actualNet,
            budgetedNet = budgetedNet,
            netVariance = netVariance
        )

        val periodRange = BudgetPeriodRange(
            startDate = start,
            endDate = end,
            periodType = budgetPeriod,
            formattedRange = BudgetCalculationEngine.getFormattedPeriodRange(start, end, currentDate, budgetPeriod, context),
            formattedAnchorSummary = BudgetCalculationEngine.getFormattedAnchorSummary(budgetPeriod, context),
            progressPercent = BudgetCalculationEngine.getProgressPercent(start, end),
            isCurrentPeriod = BudgetCalculationEngine.isCurrentPeriod(start, end)
        )

        BudgetsUiState(
            isLoading = false,
            periodRange = periodRange,
            summary = summary,
            incomeItems = incomeItems,
            expenseItems = expenseItems,
            unbudgetedItems = unbudgetedItems,
            isIncomeExpanded = isIncomeExpanded,
            isExpenseExpanded = isExpenseExpanded,
            isUnbudgetedExpanded = isUnbudgetedExpanded,
            showUnbudgeted = showUnbudgeted,
            showCents = showCents,
            sortType = sortType,
            sortOrder = sortOrder
        )
    }

    private fun getComparator(sortType: BudgetSortType, sortOrder: BudgetSortOrder): Comparator<BudgetItem> {
        val isAsc = sortOrder == BudgetSortOrder.ASCENDING
        val comp = Comparator<BudgetItem> { item1, item2 ->
            val result = when (sortType) {
                BudgetSortType.ACTUAL -> abs(item1.spent).compareTo(abs(item2.spent))
                BudgetSortType.BUDGETED -> item1.budget.compareTo(item2.budget)
                BudgetSortType.PERCENTAGE -> {
                    val p1 = if (item1.budget == 0.0) 0.0 else abs(item1.spent) / item1.budget
                    val p2 = if (item2.budget == 0.0) 0.0 else abs(item2.spent) / item2.budget
                    p1.compareTo(p2)
                }
                BudgetSortType.VARIANCE -> item1.variance.compareTo(item2.variance)
                BudgetSortType.CATEGORY -> item1.name.uppercase().compareTo(item2.name.uppercase())
            }
            if (result == 0) {
                item1.name.uppercase().compareTo(item2.name.uppercase())
            } else {
                result
            }
        }
        return if (isAsc) comp else comp.reversed()
    }

    suspend fun deleteBudget(category: CategoryClass, keepCategoryBudgetItems: Boolean) = withContext(Dispatchers.IO) {
        val cat = CategoryClass(category.categoryID)
        cat.hydrate()
        cat.budgetLimit = 0.0
        if (!keepCategoryBudgetItems) {
            CategoryBudgetClass.deleteCategoryBudgetItemsForCateory(cat.category)
        }
        cat.saveToDatabase()
    }

    fun setSectionExpanded(prefKey: String, isExpanded: Boolean) {
        Prefs.setPref(prefKey, isExpanded)
    }
}
