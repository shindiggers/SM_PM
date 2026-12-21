package com.example.smmoney.views.budgets

import android.content.Context
import com.example.smmoney.R
import com.example.smmoney.SMMoney
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

object BudgetCalculationEngine {

    fun getStartOfPeriod(inputDate: GregorianCalendar, budgetPeriod: Int): GregorianCalendar {
        val budgetStartDateString = Prefs.getStringPref(Prefs.BUDGETSTARTDATE)
        var budgetStartDate = CalExt.dateFromDescriptionWithMediumDate(budgetStartDateString)
        if (budgetStartDateString.equals(SMMoney.getAppContext().getString(R.string.GENERAL_DEFAULT), ignoreCase = true) || budgetStartDate == null) {
            budgetStartDate = GregorianCalendar(1989, 0, 1, 0, 0, 0)
        }

        val endOfMonth = budgetStartDate.get(Calendar.DAY_OF_MONTH) == CalExt.endOfMonth(budgetStartDate).get(Calendar.DAY_OF_MONTH)
        var clonedInputDate = inputDate.clone() as GregorianCalendar

        return when (budgetPeriod) {
            Enums.kBudgetPeriodDay -> CalExt.beginningOfDay(inputDate)
            Enums.kBudgetPeriodWeek -> {
                val dowStart = budgetStartDate.get(Calendar.DAY_OF_WEEK)
                val dowInput = inputDate.get(Calendar.DAY_OF_WEEK)
                val diff = if (dowInput < dowStart) 7 - (dowStart - dowInput) else dowInput - dowStart
                CalExt.subtractDays(inputDate, diff)
            }
            Enums.kBudgetPeriodBiweekly -> {
                val weeks = CalExt.weeksBetween(budgetStartDate, inputDate)
                val days = CalExt.daysBetween(budgetStartDate, inputDate) % 7
                var adjustment = if (weeks % 2 == 0) 0 else 7
                if (weeks < 0 || days < 0) adjustment = if (weeks % 2 == 0) 7 else 0
                val subtractDays = if (weeks >= 0 && days >= 0) adjustment + days else days + adjustment + 6
                CalExt.subtractDays(inputDate, subtractDays)
            }
            Enums.kBudgetPeriod4Weeks -> {
                val weeks = CalExt.weeksBetween(budgetStartDate, inputDate)
                val days = CalExt.daysBetween(budgetStartDate, inputDate) % 7
                val adjustment = if (weeks >= 0 && days >= 0) (weeks % 4) * 7 else (3 - abs(weeks % 4)) * 7 + 6
                CalExt.subtractDays(inputDate, days + adjustment)
            }
            Enums.kBudgetPeriodMonth -> {
                if (inputDate.get(Calendar.DAY_OF_MONTH) < budgetStartDate.get(Calendar.DAY_OF_MONTH)) {
                    clonedInputDate = CalExt.subtractMonth(clonedInputDate)
                }
                if (endOfMonth) {
                    CalExt.endOfMonth(clonedInputDate)
                } else {
                    val maxDay = CalExt.endOfMonth(clonedInputDate).get(Calendar.DAY_OF_MONTH)
                    clonedInputDate.set(Calendar.DAY_OF_MONTH, min(maxDay, budgetStartDate.get(Calendar.DAY_OF_MONTH)))
                    clonedInputDate
                }
            }
            Enums.kBudgetPeriodBimonthly -> {
                val monthsDiff = (inputDate.get(Calendar.YEAR) - budgetStartDate.get(Calendar.YEAR)) * 12 +
                        inputDate.get(Calendar.MONTH) - budgetStartDate.get(Calendar.MONTH)
                if (monthsDiff % 2 != 0 || inputDate.get(Calendar.DAY_OF_MONTH) < budgetStartDate.get(Calendar.DAY_OF_MONTH)) {
                    var adj = if (monthsDiff < 0) 2 - abs(monthsDiff % 2) else abs(monthsDiff % 2)
                    if (inputDate.get(Calendar.DAY_OF_MONTH) < budgetStartDate.get(Calendar.DAY_OF_MONTH) && monthsDiff % 2 == 0) {
                        adj = 2
                    }
                    clonedInputDate = CalExt.subtractMonths(inputDate, adj)
                }
                if (endOfMonth) {
                    CalExt.endOfMonth(clonedInputDate)
                } else {
                    val maxDay = CalExt.endOfMonth(clonedInputDate).get(Calendar.DAY_OF_MONTH)
                    clonedInputDate.set(Calendar.DAY_OF_MONTH, min(maxDay, budgetStartDate.get(Calendar.DAY_OF_MONTH)))
                    clonedInputDate
                }
            }
            Enums.kBudgetPeriodQuarter -> {
                val monthsDiff = (inputDate.get(Calendar.YEAR) - budgetStartDate.get(Calendar.YEAR)) * 12 +
                        inputDate.get(Calendar.MONTH) - budgetStartDate.get(Calendar.MONTH)
                val adj = if (monthsDiff % 3 == 0 && inputDate.get(Calendar.DAY_OF_MONTH) < budgetStartDate.get(Calendar.DAY_OF_MONTH)) 3
                else if (monthsDiff < 0) 3 - abs(monthsDiff % 3)
                else abs(monthsDiff % 3)
                clonedInputDate = CalExt.subtractMonths(inputDate, adj)
                if (endOfMonth) {
                    CalExt.endOfMonth(clonedInputDate)
                } else {
                    val maxDay = CalExt.endOfMonth(clonedInputDate).get(Calendar.DAY_OF_MONTH)
                    clonedInputDate.set(Calendar.DAY_OF_MONTH, min(maxDay, budgetStartDate.get(Calendar.DAY_OF_MONTH)))
                    clonedInputDate
                }
            }
            Enums.kBudgetPeriodHalfYear -> {
                val monthsDiff = (inputDate.get(Calendar.YEAR) - budgetStartDate.get(Calendar.YEAR)) * 12 +
                        inputDate.get(Calendar.MONTH) - budgetStartDate.get(Calendar.MONTH)
                val adj = if (monthsDiff % 6 == 0 && inputDate.get(Calendar.DAY_OF_MONTH) < budgetStartDate.get(Calendar.DAY_OF_MONTH)) 6
                else if (monthsDiff < 0) 6 - abs(monthsDiff % 6)
                else abs(monthsDiff % 6)
                clonedInputDate = CalExt.subtractMonths(inputDate, adj)
                if (endOfMonth) {
                    CalExt.endOfMonth(clonedInputDate)
                } else {
                    val maxDay = CalExt.endOfMonth(clonedInputDate).get(Calendar.DAY_OF_MONTH)
                    clonedInputDate.set(Calendar.DAY_OF_MONTH, min(maxDay, budgetStartDate.get(Calendar.DAY_OF_MONTH)))
                    clonedInputDate
                }
            }
            Enums.kBudgetPeriodYear -> {
                if (clonedInputDate.get(Calendar.MONTH) < budgetStartDate.get(Calendar.MONTH) ||
                    (clonedInputDate.get(Calendar.MONTH) == budgetStartDate.get(Calendar.MONTH) &&
                            clonedInputDate.get(Calendar.DAY_OF_MONTH) < budgetStartDate.get(Calendar.DAY_OF_MONTH))
                ) {
                    clonedInputDate = CalExt.subtractYear(clonedInputDate)
                }
                clonedInputDate.set(Calendar.MONTH, budgetStartDate.get(Calendar.MONTH))
                clonedInputDate.set(Calendar.DAY_OF_MONTH, budgetStartDate.get(Calendar.DAY_OF_MONTH))
                clonedInputDate
            }
            else -> inputDate
        }
    }

    fun getEndOfPeriod(currentDate: GregorianCalendar, budgetPeriod: Int, context: Context = SMMoney.getAppContext()): GregorianCalendar {
        val budgetStartDateString = Prefs.getStringPref(Prefs.BUDGETSTARTDATE)
        val budgetStartDate = CalExt.dateFromDescriptionWithMediumDate(budgetStartDateString)
        val firstOfMonth = budgetStartDateString.equals(context.getString(R.string.GENERAL_DEFAULT), ignoreCase = true) ||
                (budgetStartDate != null && budgetStartDate.get(Calendar.DAY_OF_MONTH) == 1)
        val endOfMonth = !budgetStartDateString.equals(context.getString(R.string.GENERAL_DEFAULT), ignoreCase = true) &&
                budgetStartDate != null && budgetStartDate.get(Calendar.DAY_OF_MONTH) == CalExt.endOfMonth(budgetStartDate).get(Calendar.DAY_OF_MONTH)

        val start = getStartOfPeriod(currentDate, budgetPeriod)
        return when (budgetPeriod) {
            Enums.kBudgetPeriodDay -> CalExt.endOfDay(currentDate)
            Enums.kBudgetPeriodWeek -> CalExt.endOfDay(CalExt.addWeeks(CalExt.subtractDay(start), 1))
            Enums.kBudgetPeriodBiweekly -> CalExt.endOfDay(CalExt.addWeeks(CalExt.subtractDay(start), 2))
            Enums.kBudgetPeriod4Weeks -> CalExt.endOfDay(CalExt.addWeeks(CalExt.subtractDay(start), 4))
            Enums.kBudgetPeriodMonth -> {
                if (firstOfMonth) CalExt.endOfMonth(currentDate)
                else {
                    val end = CalExt.addMonth(CalExt.subtractDay(start))
                    if (endOfMonth) CalExt.endOfMonth(end) else end
                }
            }
            Enums.kBudgetPeriodBimonthly -> {
                if (firstOfMonth) CalExt.endOfMonth(CalExt.addMonth(start))
                else {
                    val end = CalExt.addMonths(CalExt.subtractDay(start), 2)
                    if (endOfMonth) CalExt.endOfMonth(end) else end
                }
            }
            Enums.kBudgetPeriodQuarter -> {
                if (firstOfMonth) CalExt.endOfMonth(CalExt.addMonths(start, 2))
                else {
                    val end = CalExt.addMonths(CalExt.subtractDay(start), 3)
                    if (endOfMonth) CalExt.endOfMonth(end) else end
                }
            }
            Enums.kBudgetPeriodHalfYear -> {
                if (firstOfMonth) CalExt.endOfMonth(CalExt.addMonths(start, 5))
                else {
                    val end = CalExt.addMonths(CalExt.subtractDay(start), 6)
                    if (endOfMonth) CalExt.endOfMonth(end) else end
                }
            }
            Enums.kBudgetPeriodYear -> CalExt.endOfDay(CalExt.addYear(CalExt.subtractDay(start)))
            else -> currentDate
        }
    }

    fun stepNextPeriod(currentDate: GregorianCalendar, budgetPeriod: Int): GregorianCalendar {
        return when (budgetPeriod) {
            Enums.kBudgetPeriodDay -> CalExt.addDays(currentDate, 1)
            Enums.kBudgetPeriodWeek -> CalExt.addWeeks(currentDate, 1)
            Enums.kBudgetPeriodBiweekly -> CalExt.addWeeks(currentDate, 2)
            Enums.kBudgetPeriod4Weeks -> CalExt.addWeeks(currentDate, 4)
            Enums.kBudgetPeriodMonth -> CalExt.addMonths(currentDate, 1)
            Enums.kBudgetPeriodBimonthly -> CalExt.addMonths(currentDate, 2)
            Enums.kBudgetPeriodQuarter -> CalExt.addMonths(currentDate, 3)
            Enums.kBudgetPeriodHalfYear -> CalExt.addMonths(currentDate, 6)
            Enums.kBudgetPeriodYear -> CalExt.addYear(currentDate)
            else -> currentDate
        }
    }

    fun stepPreviousPeriod(currentDate: GregorianCalendar, budgetPeriod: Int): GregorianCalendar {
        return when (budgetPeriod) {
            Enums.kBudgetPeriodDay -> CalExt.addDays(currentDate, -1)
            Enums.kBudgetPeriodWeek -> CalExt.addWeeks(currentDate, -1)
            Enums.kBudgetPeriodBiweekly -> CalExt.addWeeks(currentDate, -2)
            Enums.kBudgetPeriod4Weeks -> CalExt.addWeeks(currentDate, -4)
            Enums.kBudgetPeriodMonth -> CalExt.addMonths(currentDate, -1)
            Enums.kBudgetPeriodBimonthly -> CalExt.addMonths(currentDate, -2)
            Enums.kBudgetPeriodQuarter -> CalExt.addMonths(currentDate, -3)
            Enums.kBudgetPeriodHalfYear -> CalExt.addMonths(currentDate, -6)
            Enums.kBudgetPeriodYear -> CalExt.subtractYear(currentDate)
            else -> currentDate
        }
    }

    fun isCurrentPeriod(start: GregorianCalendar, end: GregorianCalendar): Boolean {
        val today = GregorianCalendar()
        return !today.before(start) && !today.after(end)
    }

    fun getProgressPercent(start: GregorianCalendar, end: GregorianCalendar): Double {
        val today = GregorianCalendar()
        if (start.after(today)) return 0.0
        if (end.before(today)) return 1.0
        val startTime = start.timeInMillis
        val endTime = end.timeInMillis
        if (endTime <= startTime) return 0.0
        return (today.timeInMillis - startTime).toDouble() / (endTime - startTime).toDouble()
    }

    fun getFormattedPeriodRange(
        start: GregorianCalendar,
        end: GregorianCalendar,
        currentDate: GregorianCalendar,
        budgetPeriod: Int,
        context: Context = SMMoney.getAppContext()
    ): String {
        if (budgetPeriod == Enums.kBudgetPeriodDay) {
            return CalExt.descriptionWithMediumDate(currentDate)
        }

        val budgetStartDateString = Prefs.getStringPref(Prefs.BUDGETSTARTDATE)
        val isDefaultAnchor = budgetStartDateString.equals(context.getString(R.string.GENERAL_DEFAULT), ignoreCase = true)

        if (isDefaultAnchor || (start.get(Calendar.DAY_OF_MONTH) == 1)) {
            when (budgetPeriod) {
                Enums.kBudgetPeriodMonth -> return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(start.time)
                Enums.kBudgetPeriodYear -> return start.get(Calendar.YEAR).toString()
                Enums.kBudgetPeriodQuarter -> {
                    val quarter = (start.get(Calendar.MONTH) / 3) + 1
                    return "Q$quarter ${start.get(Calendar.YEAR)}"
                }
            }
        }

        return "${CalExt.descriptionWithMediumDate(start)} – ${CalExt.descriptionWithMediumDate(end)}"
    }

    fun getFormattedAnchorSummary(budgetPeriod: Int, context: Context = SMMoney.getAppContext()): String {
        val freq = when (budgetPeriod) {
            Enums.kBudgetPeriodDay -> context.getString(R.string.REPEATING_FREQUENCY_DAILY)
            Enums.kBudgetPeriodWeek -> context.getString(R.string.REPEATING_FREQUENCY_WEEKLY)
            Enums.kBudgetPeriodBiweekly -> context.getString(R.string.BUDGETS_BIWEEKLY)
            Enums.kBudgetPeriod4Weeks -> context.getString(R.string.BUDGETS_4WEEKS)
            Enums.kBudgetPeriodMonth -> context.getString(R.string.REPEATING_FREQUENCY_MONTHLY)
            Enums.kBudgetPeriodBimonthly -> context.getString(R.string.BUDGETS_BIMONTHLY)
            Enums.kBudgetPeriodQuarter -> context.getString(R.string.REPEATING_FREQUENCY_QUARTERLY)
            Enums.kBudgetPeriodHalfYear -> context.getString(R.string.BUDGETS_HALFYEAR)
            Enums.kBudgetPeriodYear -> context.getString(R.string.REPEATING_FREQUENCY_YEARLY)
            else -> ""
        }

        val budgetStartDateString = Prefs.getStringPref(Prefs.BUDGETSTARTDATE)
        val isDefault = budgetStartDateString.isEmpty() ||
                budgetStartDateString.equals(context.getString(R.string.GENERAL_DEFAULT), ignoreCase = true)

        if (isDefault) {
            val defaultLabel = when (budgetPeriod) {
                Enums.kBudgetPeriodMonth -> context.getString(R.string.BUDGET_ANCHOR_CALENDAR_MONTH)
                Enums.kBudgetPeriodQuarter -> context.getString(R.string.BUDGET_ANCHOR_CALENDAR_QUARTER)
                Enums.kBudgetPeriodHalfYear, Enums.kBudgetPeriodYear -> context.getString(R.string.BUDGET_ANCHOR_CALENDAR_YEAR)
                else -> context.getString(R.string.BUDGET_ANCHOR_CALENDAR_DEFAULT)
            }
            return "$freq • $defaultLabel"
        }

        val date = CalExt.dateFromDescriptionWithMediumDate(budgetStartDateString) ?: return freq
        return when (budgetPeriod) {
            Enums.kBudgetPeriodMonth -> {
                val day = date.get(Calendar.DAY_OF_MONTH)
                val suffix = getDayOfMonthSuffix(day)
                "$freq • ${context.getString(R.string.BUDGET_ANCHOR_SUMMARY_MONTHLY_CUSTOM, day, suffix)}"
            }
            Enums.kBudgetPeriodWeek,
            Enums.kBudgetPeriodBiweekly,
            Enums.kBudgetPeriod4Weeks -> {
                val dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(date.time)
                "$freq • ${context.getString(R.string.BUDGET_ANCHOR_SUMMARY_WEEKLY_CUSTOM, dayName)}"
            }
            else -> {
                val shortDate = SimpleDateFormat("d MMM", Locale.getDefault()).format(date.time)
                "$freq • ${context.getString(R.string.BUDGET_ANCHOR_SUMMARY_CUSTOM_DATE, shortDate)}"
            }
        }
    }

    private fun getDayOfMonthSuffix(n: Int): String {
        if (n in 11..13) return "th"
        return when (n % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
    }

    fun computeVariance(spent: Double, budget: Double, isExpenseOrUnbudgeted: Boolean): Double {
        return if (isExpenseOrUnbudgeted) {
            budget - spent
        } else {
            spent - budget
        }
    }
}
