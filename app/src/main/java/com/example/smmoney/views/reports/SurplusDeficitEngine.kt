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

data class PeriodSection(
    val periodLabel: String,
    val fromDate: GregorianCalendar,
    val toDate: GregorianCalendar,
    val subtotal: Double,
    val transactions: List<TransactionClass>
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
            .filter { !it.deleted && it.type != Enums.kTransactionTypeTransferTo && it.type != Enums.kTransactionTypeTransferFrom }

        val periodTransactions: List<List<TransactionClass>> = periodRanges.map { (start, end) ->
            allTxns.filter { txn ->
                val txnDate = txn.date ?: GregorianCalendar()
                !txnDate.before(start) && !txnDate.after(end)
            }
        }

        var totalIncome = 0.0
        var totalExpenses = 0.0

        val incomeCatMap = mutableMapOf<String, DoubleArray>()
        val expenseCatMap = mutableMapOf<String, DoubleArray>()

        for ((idx, txnsInPeriod) in periodTransactions.withIndex()) {
            for (txn in txnsInPeriod) {
                val catString: String = txn.category ?: "Uncategorized"
                val amount = kotlin.math.abs(txn.amount)
                val isIncome = txn.type == Enums.kTransactionTypeDeposit

                val map = if (isIncome) incomeCatMap else expenseCatMap
                val arr = map.getOrPut(catString) { DoubleArray(lookbackPeriods) }
                arr[idx] += amount

                if (idx == periodTransactions.size - 1) {
                    if (isIncome) totalIncome += amount else totalExpenses += amount
                }
            }
        }

        val incomeList = incomeCatMap.map { (catName, arr) ->
            CategorySparklineItem(
                categoryName = catName,
                isIncome = true,
                currentPeriodAmount = arr.last(),
                trailingValues = arr.toList()
            )
        }.sortedByDescending { it.currentPeriodAmount }

        val expenseList = expenseCatMap.map { (catName, arr) ->
            CategorySparklineItem(
                categoryName = catName,
                isIncome = false,
                currentPeriodAmount = arr.last(),
                trailingValues = arr.toList()
            )
        }.sortedByDescending { it.currentPeriodAmount }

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
            incomeCategories = incomeList,
            expenseCategories = expenseList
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
                    !txn.deleted && (
                        txn.category == categoryName ||
                        (txn.splits != null && txn.splits.any { s -> s.category == categoryName })
                    )
                }

            val subtotal = txns.sumOf { kotlin.math.abs(it.amount) }

            sections.add(
                PeriodSection(
                    periodLabel = pLabel,
                    fromDate = pStart,
                    toDate = pEnd,
                    subtotal = subtotal,
                    transactions = txns
                )
            )
        }

        sections
    }
}
