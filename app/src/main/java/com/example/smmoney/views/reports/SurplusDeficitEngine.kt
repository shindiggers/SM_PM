package com.example.smmoney.views.reports

import com.example.smmoney.R
import com.example.smmoney.SMMoney
import com.example.smmoney.database.TransactionDB
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.records.FilterClass
import com.example.smmoney.records.TransactionClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.GregorianCalendar

data class CategorySparklineItem(
    val categoryName: String,
    val isIncome: Boolean,
    val currentPeriodAmount: Double,
    val trailingValues: List<Double>,
    val subcategories: List<CategorySparklineItem> = emptyList()
) {
    @Suppress("unused")
    val hasSubcategories: Boolean get() = subcategories.isNotEmpty()
}

data class PeriodTransactionItem(
    val transaction: TransactionClass,
    val categoryAmount: Double,
    val isDeposit: Boolean,
    val isSplit: Boolean
)

data class PeriodSection(
    val periodLabel: String,
    val fromDate: GregorianCalendar,
    val toDate: GregorianCalendar,
    val subtotal: Double,
    val transactions: List<PeriodTransactionItem>
)

data class SurplusDeficitReportData(
    val periodLabel: String,
    val fromDate: GregorianCalendar,
    val toDate: GregorianCalendar,
    val totalIncome: Double,
    val totalExpenses: Double,
    val incomeCategories: List<CategorySparklineItem>,
    val expenseCategories: List<CategorySparklineItem>
) {
    val netSurplus: Double get() = totalIncome - totalExpenses
    val savingsRate: Double? get() {
        if (totalIncome <= 0.0) return null
        return (netSurplus / totalIncome) * 100.0
    }
}

object SurplusDeficitEngine {

    suspend fun generateReport(
        date: GregorianCalendar = GregorianCalendar(),
        periodType: Int = Enums.kBudgetPeriodMonth,
        lookbackPeriods: Int = 6,
        accountFilter: FilterClass = FilterClass()
    ): SurplusDeficitReportData = withContext(Dispatchers.IO) {
        val currentStart = when (periodType) {
            Enums.kBudgetPeriodQuarter -> CalExt.beginningOfDay(CalExt.beginningOfQuarter(date))
            Enums.kBudgetPeriodYear -> CalExt.beginningOfDay(CalExt.beginningOfYear(date))
            else -> CalExt.beginningOfDay(CalExt.beginningOfMonth(date))
        }
        val currentEnd = when (periodType) {
            Enums.kBudgetPeriodQuarter -> CalExt.endOfDay(CalExt.endOfQuarter(date))
            Enums.kBudgetPeriodYear -> CalExt.endOfDay(CalExt.endOfYear(date))
            else -> CalExt.endOfDay(CalExt.endOfMonth(date))
        }

        val periodRanges = mutableListOf<Pair<GregorianCalendar, GregorianCalendar>>()
        for (i in (lookbackPeriods - 1) downTo 0) {
            val pStart = when (periodType) {
                Enums.kBudgetPeriodQuarter -> CalExt.beginningOfDay(CalExt.beginningOfQuarter(CalExt.subtractMonths(currentStart, i * 3)))
                Enums.kBudgetPeriodYear -> CalExt.beginningOfDay(CalExt.beginningOfYear(CalExt.addYears(currentStart, -i)))
                else -> CalExt.beginningOfDay(CalExt.beginningOfMonth(CalExt.subtractMonths(currentStart, i)))
            }
            val pEnd = when (periodType) {
                Enums.kBudgetPeriodQuarter -> CalExt.endOfDay(CalExt.endOfQuarter(pStart))
                Enums.kBudgetPeriodYear -> CalExt.endOfDay(CalExt.endOfYear(pStart))
                else -> CalExt.endOfDay(CalExt.endOfMonth(pStart))
            }
            periodRanges.add(Pair(pStart, pEnd))
        }

        val oldestStart = periodRanges.first().first
        val latestEnd = periodRanges.last().second

        val tempFilter = accountFilter.copy()
        tempFilter.date = SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM)
        tempFilter.dateFrom = oldestStart
        tempFilter.dateTo = latestEnd

        val queriedArray: Array<TransactionClass>? = TransactionDB.queryWithFilterToCArray(tempFilter)
        val allTxns: List<TransactionClass> = (queriedArray?.toList() ?: emptyList())
            .filter { !it.deleted && !it.isTransfer && it.type != Enums.kTransactionTypeTransferTo && it.type != Enums.kTransactionTypeTransferFrom }

        val periodTransactions: List<List<TransactionClass>> = periodRanges.map { (start, end) ->
            allTxns.filter { txn ->
                val txnDate = txn.date ?: GregorianCalendar()
                !txnDate.before(start) && !txnDate.after(end)
            }
        }

        // Query all categories to get their configured type (0 = Expense, 1 = Income)
        val categoryTypeMap = mutableMapOf<String, Int>()
        try {
            val cats = com.example.smmoney.records.CategoryClass.allCategoriesInDatabase()
            for (c in cats) {
                if (c.category != null && c.category.isNotEmpty()) {
                    categoryTypeMap[c.category] = c.type
                }
            }
        } catch (_: Exception) {}

        // Net amounts per category per period: positive indicates net deposit, negative indicates net withdrawal
        val netCatMap = mutableMapOf<String, DoubleArray>()

        for ((idx, txnsInPeriod) in periodTransactions.withIndex()) {
            for (txn in txnsInPeriod) {
                val splits = txn.splits
                if (splits != null && splits.size > 1) {
                    for (split in splits) {
                        if (split.isTransfer) continue
                        val cat = if (!split.category.isNullOrEmpty()) split.category else (txn.category ?: "Uncategorized")
                        val splitAmt = split.amount
                        // Deposit adds, Withdrawal subtracts
                        val signedAmt = if (txn.type == Enums.kTransactionTypeDeposit) kotlin.math.abs(splitAmt) else -kotlin.math.abs(splitAmt)
                        val arr = netCatMap.getOrPut(cat) { DoubleArray(lookbackPeriods) }
                        arr[idx] += signedAmt
                    }
                } else {
                    val cat = if (!txn.category.isNullOrEmpty()) txn.category else "Uncategorized"
                    val signedAmt = if (txn.type == Enums.kTransactionTypeDeposit) kotlin.math.abs(txn.amount) else -kotlin.math.abs(txn.amount)
                    val arr = netCatMap.getOrPut(cat) { DoubleArray(lookbackPeriods) }
                    arr[idx] += signedAmt
                }
            }
        }

        val incomeCategoriesList = mutableListOf<CategorySparklineItem>()
        val expenseCategoriesList = mutableListOf<CategorySparklineItem>()

        for ((catName, arr) in netCatMap) {
            val configuredType = categoryTypeMap[catName]
            // If configured as Income (1), it belongs in Income.
            // If configured as Expense (0), it belongs in Expenses.
            // If not found in map, infer by whether the current period net is >= 0
            val isIncome = when (configuredType) {
                Enums.kCategoryIncome -> true
                Enums.kCategoryExpense -> false
                else -> arr.last() >= 0
            }

            if (isIncome) {
                // For income, positive net is normal income; display values as positive net
                val currentAmt = arr.last()
                val trailing = arr.map { kotlin.math.max(0.0, it) }
                incomeCategoriesList.add(
                    CategorySparklineItem(
                        categoryName = catName,
                        isIncome = true,
                        currentPeriodAmount = currentAmt,
                        trailingValues = trailing
                    )
                )
            } else {
                // For expenses, a net withdrawal is a positive expense (e.g. -492 net withdrawal -> 492 expense)
                val currentAmt = -arr.last()
                val trailing = arr.map { kotlin.math.max(0.0, -it) }
                expenseCategoriesList.add(
                    CategorySparklineItem(
                        categoryName = catName,
                        isIncome = false,
                        currentPeriodAmount = currentAmt,
                        trailingValues = trailing
                    )
                )
            }
        }

        incomeCategoriesList.sortByDescending { it.currentPeriodAmount }
        expenseCategoriesList.sortByDescending { it.currentPeriodAmount }

        val totalIncome = incomeCategoriesList.sumOf { it.currentPeriodAmount }
        val totalExpenses = expenseCategoriesList.sumOf { it.currentPeriodAmount }

        val periodLabel = when (periodType) {
            Enums.kBudgetPeriodQuarter -> "Quarter to ${CalExt.descriptionWithShortMonth(currentEnd)} ${currentEnd.get(Calendar.YEAR)}"
            Enums.kBudgetPeriodYear -> "Year ${currentEnd.get(Calendar.YEAR)}"
            else -> "${CalExt.descriptionWithMonth(currentStart)} ${currentEnd.get(Calendar.YEAR)}"
        }

        SurplusDeficitReportData(
            periodLabel = periodLabel,
            fromDate = currentStart,
            toDate = currentEnd,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            incomeCategories = incomeCategoriesList,
            expenseCategories = expenseCategoriesList
        )
    }

    suspend fun getCategoryTransactionsByPeriod(
        categoryName: String,
        baseDate: GregorianCalendar,
        periodType: Int = Enums.kBudgetPeriodMonth,
        periodsCount: Int = 6,
        accountFilter: FilterClass = FilterClass()
    ): List<PeriodSection> = withContext(Dispatchers.IO) {
        val currentStart = when (periodType) {
            Enums.kBudgetPeriodQuarter -> CalExt.beginningOfDay(CalExt.beginningOfQuarter(baseDate))
            Enums.kBudgetPeriodYear -> CalExt.beginningOfDay(CalExt.beginningOfYear(baseDate))
            else -> CalExt.beginningOfDay(CalExt.beginningOfMonth(baseDate))
        }

        val sections = mutableListOf<PeriodSection>()

        for (i in 0 until periodsCount) {
            val pStart = when (periodType) {
                Enums.kBudgetPeriodQuarter -> CalExt.beginningOfDay(CalExt.beginningOfQuarter(CalExt.subtractMonths(currentStart, i * 3)))
                Enums.kBudgetPeriodYear -> CalExt.beginningOfDay(CalExt.beginningOfYear(CalExt.addYears(currentStart, -i)))
                else -> CalExt.beginningOfDay(CalExt.beginningOfMonth(CalExt.subtractMonths(currentStart, i)))
            }
            val pEnd = when (periodType) {
                Enums.kBudgetPeriodQuarter -> CalExt.endOfDay(CalExt.endOfQuarter(pStart))
                Enums.kBudgetPeriodYear -> CalExt.endOfDay(CalExt.endOfYear(pStart))
                else -> CalExt.endOfDay(CalExt.endOfMonth(pStart))
            }

            val pLabel = when (periodType) {
                Enums.kBudgetPeriodQuarter -> "Quarter to ${CalExt.descriptionWithShortMonth(pEnd)} ${pEnd.get(Calendar.YEAR)}"
                Enums.kBudgetPeriodYear -> "Year ${pEnd.get(Calendar.YEAR)}"
                else -> "${CalExt.descriptionWithMonth(pStart)} ${pEnd.get(Calendar.YEAR)}"
            }

            val tempFilter = accountFilter.copy()
            tempFilter.date = SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM)
            tempFilter.dateFrom = pStart
            tempFilter.dateTo = pEnd

            val queriedArray: Array<TransactionClass>? = TransactionDB.queryWithFilterToCArray(tempFilter)
            val txns: List<TransactionClass> = (queriedArray?.toList() ?: emptyList())
                .filter { txn ->
                    !txn.deleted && !txn.isTransfer && txn.type != Enums.kTransactionTypeTransferTo && txn.type != Enums.kTransactionTypeTransferFrom
                }

            val items = mutableListOf<PeriodTransactionItem>()
            var netSubtotal = 0.0

            for (txn in txns) {
                val splits = txn.splits
                val isSplit = splits != null && splits.size > 1
                if (isSplit) {
                    var matchedSplitAmt = 0.0
                    var hasMatchingSplit = false
                    for (split in splits) {
                        if (split.isTransfer) continue
                        val splitCat = if (!split.category.isNullOrEmpty()) split.category else txn.category
                        if (splitCat == categoryName) {
                            hasMatchingSplit = true
                            matchedSplitAmt += split.amount
                        }
                    }
                    if (hasMatchingSplit) {
                        val isDeposit = txn.type == Enums.kTransactionTypeDeposit
                        val signedAmt = if (isDeposit) kotlin.math.abs(matchedSplitAmt) else -kotlin.math.abs(matchedSplitAmt)
                        netSubtotal += signedAmt
                        items.add(
                            PeriodTransactionItem(
                                transaction = txn,
                                categoryAmount = kotlin.math.abs(matchedSplitAmt),
                                isDeposit = isDeposit,
                                isSplit = true
                            )
                        )
                    }
                } else if (txn.category == categoryName) {
                    val isDeposit = txn.type == Enums.kTransactionTypeDeposit
                    val signedAmt = if (isDeposit) kotlin.math.abs(txn.amount) else -kotlin.math.abs(txn.amount)
                    netSubtotal += signedAmt
                    items.add(
                        PeriodTransactionItem(
                            transaction = txn,
                            categoryAmount = kotlin.math.abs(txn.amount),
                            isDeposit = isDeposit,
                            isSplit = false
                        )
                    )
                }
            }

            sections.add(
                PeriodSection(
                    periodLabel = pLabel,
                    fromDate = pStart,
                    toDate = pEnd,
                    subtotal = netSubtotal,
                    transactions = items
                )
            )
        }

        sections
    }
}
