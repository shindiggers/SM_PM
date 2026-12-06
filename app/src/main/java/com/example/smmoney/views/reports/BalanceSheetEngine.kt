package com.example.smmoney.views.reports

import com.example.smmoney.database.AccountDB
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.GregorianCalendar

data class BalanceSheetItem(
    val accountId: Int,
    val name: String,
    val type: Int,
    val iconName: String,
    val currentBalance: Double,
    val previousBalance: Double
) {
    val variance: Double get() = currentBalance - previousBalance
    val percentageChange: Double? get() {
        if (previousBalance == 0.0) return null
        return (variance / kotlin.math.abs(previousBalance)) * 100.0
    }
}

enum class BalanceSheetSectionType {
    FIXED_ASSETS,
    CURRENT_ASSETS,
    CURRENT_LIABILITIES,
    LONG_TERM_LIABILITIES
}

data class BalanceSheetSection(
    val type: BalanceSheetSectionType,
    val title: String,
    val items: List<BalanceSheetItem>
) {
    val totalCurrent: Double get() = items.sumOf { it.currentBalance }
    val totalPrevious: Double get() = items.sumOf { it.previousBalance }
    val variance: Double get() = totalCurrent - totalPrevious
    val percentageChange: Double? get() {
        if (totalPrevious == 0.0) return null
        return (variance / kotlin.math.abs(totalPrevious)) * 100.0
    }
}

data class BalanceSheetReportData(
    val baseDate: GregorianCalendar,
    val previousDate: GregorianCalendar,
    val fixedAssets: BalanceSheetSection,
    val currentAssets: BalanceSheetSection,
    val currentLiabilities: BalanceSheetSection,
    val longTermLiabilities: BalanceSheetSection
) {
    val totalAssetsCurrent: Double get() = fixedAssets.totalCurrent + currentAssets.totalCurrent
    val totalAssetsPrevious: Double get() = fixedAssets.totalPrevious + currentAssets.totalPrevious
    @Suppress("unused")
    val totalAssetsVariance: Double get() = totalAssetsCurrent - totalAssetsPrevious

    val totalLiabilitiesCurrent: Double get() = currentLiabilities.totalCurrent + longTermLiabilities.totalCurrent
    val totalLiabilitiesPrevious: Double get() = currentLiabilities.totalPrevious + longTermLiabilities.totalPrevious
    @Suppress("unused")
    val totalLiabilitiesVariance: Double get() = totalLiabilitiesCurrent - totalLiabilitiesPrevious

    // Net Worth = Total Assets - Total Liabilities (note: liabilities are signed or absolute, here we sum asset balances + signed liability balances)
    val netWorthCurrent: Double get() = totalAssetsCurrent + totalLiabilitiesCurrent
    val netWorthPrevious: Double get() = totalAssetsPrevious + totalLiabilitiesPrevious
    val netWorthVariance: Double get() = netWorthCurrent - netWorthPrevious
    val netWorthPercentageChange: Double? get() {
        if (netWorthPrevious == 0.0) return null
        return (netWorthVariance / kotlin.math.abs(netWorthPrevious)) * 100.0
    }
}

enum class ComparisonInterval(val label: String) {
    ONE_MONTH("1 Month"),
    ONE_QUARTER("1 Quarter"),
    HALF_YEAR("6 Months"),
    ONE_YEAR("1 Year")
}

object BalanceSheetEngine {

    suspend fun generateReport(
        baseDate: GregorianCalendar = GregorianCalendar(),
        interval: ComparisonInterval = ComparisonInterval.ONE_MONTH,
        includedAccountIds: Set<Int>? = null
    ): BalanceSheetReportData = withContext(Dispatchers.IO) {
        val t0 = CalExt.endOfDay(baseDate.clone() as GregorianCalendar)
        val t1 = calculatePreviousDate(t0, interval)

        val multipleCurrencies = Prefs.getBooleanPref(Prefs.MULTIPLECURRENCIES)
        val allAccounts = AccountDB.queryOnViewType(Enums.kViewAccountsAll)
            .filter { !it.deleted }
            .filter { includedAccountIds == null || includedAccountIds.contains(it.accountID) }

        val fixedAssetsItems = mutableListOf<BalanceSheetItem>()
        val currentAssetsItems = mutableListOf<BalanceSheetItem>()
        val currentLiabilitiesItems = mutableListOf<BalanceSheetItem>()
        val longTermLiabilitiesItems = mutableListOf<BalanceSheetItem>()

        for (account in allAccounts) {
            val xrate = if (multipleCurrencies && account.exchangeRate > 0) account.exchangeRate else 1.0
            val curBal = account.balanceAsOfDate(t0) / xrate
            val prevBal = account.balanceAsOfDate(t1) / xrate

            val item = BalanceSheetItem(
                accountId = account.accountID,
                name = account.account,
                type = account.type,
                iconName = account.iconFileName ?: "",
                currentBalance = curBal,
                previousBalance = prevBal
            )

            // Strict Balance Sheet Section Mapping:
            // Section 1: Fixed / Long-Term Assets -> Assets (Properties, Vehicles, Investments)
            // Section 2: Current / Liquid Assets -> Banks (Checking, Savings, Money Market), Cash, Online
            // Section 3: Current Liabilities -> Credit (Credit Cards, Lines of Credit)
            // Section 4: Long-Term Liabilities -> Liabilities (Mortgages, Loans)
            when (account.type) {
                Enums.kAccountTypeAsset, Enums.kAccountTypeInvestment -> {
                    fixedAssetsItems.add(item)
                }
                Enums.kAccountTypeChecking,
                Enums.kAccountTypeSavings,
                Enums.kAccountTypeCash,
                Enums.kAccountTypeMoneyMarket,
                Enums.kAccountTypeOnline -> {
                    currentAssetsItems.add(item)
                }
                Enums.kAccountTypeCreditCard,
                Enums.kAccountTypeCreditLine -> {
                    currentLiabilitiesItems.add(item)
                }
                Enums.kAccountTypeLiability -> {
                    longTermLiabilitiesItems.add(item)
                }
                else -> {
                    if (account.isAsset) currentAssetsItems.add(item) else currentLiabilitiesItems.add(item)
                }
            }
        }

        BalanceSheetReportData(
            baseDate = t0,
            previousDate = t1,
            fixedAssets = BalanceSheetSection(
                type = BalanceSheetSectionType.FIXED_ASSETS,
                title = "Fixed & Long-Term Assets",
                items = fixedAssetsItems
            ),
            currentAssets = BalanceSheetSection(
                type = BalanceSheetSectionType.CURRENT_ASSETS,
                title = "Current & Liquid Assets",
                items = currentAssetsItems
            ),
            currentLiabilities = BalanceSheetSection(
                type = BalanceSheetSectionType.CURRENT_LIABILITIES,
                title = "Current Liabilities",
                items = currentLiabilitiesItems
            ),
            longTermLiabilities = BalanceSheetSection(
                type = BalanceSheetSectionType.LONG_TERM_LIABILITIES,
                title = "Long-Term Liabilities",
                items = longTermLiabilitiesItems
            )
        )
    }

    private fun calculatePreviousDate(baseDate: GregorianCalendar, interval: ComparisonInterval): GregorianCalendar {
        val cal = baseDate.clone() as GregorianCalendar
        return when (interval) {
            ComparisonInterval.ONE_MONTH -> CalExt.endOfDay(CalExt.subtractMonths(cal, 1))
            ComparisonInterval.ONE_QUARTER -> CalExt.endOfDay(CalExt.subtractMonths(cal, 3))
            ComparisonInterval.HALF_YEAR -> CalExt.endOfDay(CalExt.subtractMonths(cal, 6))
            ComparisonInterval.ONE_YEAR -> CalExt.endOfDay(CalExt.addYears(cal, -1))
        }
    }
}
