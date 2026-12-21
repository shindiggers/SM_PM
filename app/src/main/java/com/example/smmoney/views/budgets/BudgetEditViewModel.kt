package com.example.smmoney.views.budgets

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smmoney.R
import com.example.smmoney.SMMoney
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.records.CategoryBudgetClass
import com.example.smmoney.records.CategoryClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Comparator
import java.util.GregorianCalendar

data class BudgetScheduleSegment(
    val fromDate: GregorianCalendar,
    val toDate: GregorianCalendar?,
    val isOngoing: Boolean,
    val amount: Double,
    val period: Int,
    val resetRollover: Boolean,
    val isGap: Boolean,
    val sourceRecord: CategoryBudgetClass?
)

data class BudgetAdjustmentPlan(
    val bulletPoints: List<String> = emptyList(),
    val itemsToRemove: List<CategoryBudgetClass> = emptyList(),
    val itemsToShift: List<Pair<CategoryBudgetClass, GregorianCalendar>> = emptyList(),
    val requiresEndBoundary: Boolean = false,
    val endBoundaryDate: GregorianCalendar? = null,
    val endBoundaryRate: Double = 0.0
) {
    val hasChanges: Boolean get() = bulletPoints.isNotEmpty()
}

data class BudgetEditUiState(
    val categoryName: String = "",
    val oldCategoryName: String = "",
    val isEditingExistingCategory: Boolean = false,
    val budgetType: Int = Enums.kCategoryExpense,
    val budgetPeriod: Int = Enums.kBudgetPeriodMonth,
    val includeInBudgets: Boolean = true,
    val rollover: Boolean = false,
    val includeSubcategories: Boolean = false,
    val segments: List<BudgetScheduleSegment> = emptyList(),
    val availableCategoryNames: List<String> = emptyList(),
    val isSaved: Boolean = false,
    val nameError: String? = null
)

class BudgetEditViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(BudgetEditUiState())
    val uiState: StateFlow<BudgetEditUiState> = _uiState.asStateFlow()

    private var category: CategoryClass = CategoryClass()
    private val categoryBudgetItems = mutableListOf<CategoryBudgetClass>()
    private val deletedCategoryBudgetItems = mutableListOf<CategoryBudgetClass>()

    // Snapshot of initial state for 100% false-positive-free dirty checking
    private var initialCategoryName: String = ""
    private var initialBudgetType: Int = Enums.kCategoryExpense
    private var initialBudgetPeriod: Int = Enums.kBudgetPeriodMonth
    private var initialIncludeInBudgets: Boolean = true
    private var initialRollover: Boolean = false
    private var initialIncludeSubcategories: Boolean = false
    private var initialSegmentsSignature: String = ""

    fun hasGenuineUnsavedChanges(): Boolean {
        val state = _uiState.value

        // Check scalar properties
        if (state.categoryName.trim() != initialCategoryName) return true
        if (state.budgetType != initialBudgetType) return true
        if (state.budgetPeriod != initialBudgetPeriod) return true
        if (state.includeInBudgets != initialIncludeInBudgets) return true
        if (state.rollover != initialRollover) return true
        if (state.includeSubcategories != initialIncludeSubcategories) return true

        // Check timeline segments
        val currentSig = computeSegmentsSignature(state.segments)
        return currentSig != initialSegmentsSignature
    }

    private fun computeSegmentsSignature(segments: List<BudgetScheduleSegment>): String {
        return segments.joinToString(separator = ";") { seg ->
            val fromMs = seg.fromDate.timeInMillis
            val toMs = seg.toDate?.timeInMillis ?: -1L
            "${fromMs}_${toMs}_${seg.amount}_${seg.resetRollover}_${seg.isOngoing}_${seg.isGap}"
        }
    }

    fun initCategory(initialCategory: CategoryClass?) {
        viewModelScope.launch(Dispatchers.IO) {
            val allNames = CategoryClass.allCategoryNamesInDatabase() ?: arrayListOf()
            allNames.sortWith(String.CASE_INSENSITIVE_ORDER)

            if (initialCategory != null) {
                category = initialCategory
                category.hydrate()
            } else {
                category = CategoryClass()
            }

            val oldCat = category.category ?: ""
            categoryBudgetItems.clear()
            deletedCategoryBudgetItems.clear()

            if (oldCat.isNotEmpty()) {
                val items = CategoryBudgetClass.budgetItemsForCategory(oldCat) ?: arrayListOf()
                categoryBudgetItems.addAll(items)
            }

            ensureInitialBudgetTimeline()
            val segments = calculateScheduleSegments()

            // Record baseline snapshot
            initialCategoryName = oldCat
            initialBudgetType = category.type
            initialBudgetPeriod = category.budgetPeriod
            initialIncludeInBudgets = category.includeInBudgets
            initialRollover = category.rollover
            initialIncludeSubcategories = category.includeSubcategories
            initialSegmentsSignature = computeSegmentsSignature(segments)

            _uiState.value = BudgetEditUiState(
                categoryName = oldCat,
                oldCategoryName = oldCat,
                isEditingExistingCategory = oldCat.isNotEmpty(),
                budgetType = category.type,
                budgetPeriod = category.budgetPeriod,
                includeInBudgets = category.includeInBudgets,
                rollover = category.rollover,
                includeSubcategories = category.includeSubcategories,
                segments = segments,
                availableCategoryNames = allNames
            )
        }
    }

    private fun ensureInitialBudgetTimeline() {
        if (categoryBudgetItems.isEmpty()) {
            val initialItem = CategoryBudgetClass()
            initialItem.categoryName = category.category ?: ""
            val startOfMonth = GregorianCalendar().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            initialItem.date = startOfMonth
            initialItem.budgetLimit = category.budgetLimit
            initialItem.resetRollover = false
            categoryBudgetItems.add(initialItem)
        }
    }

    fun onCategoryNameChanged(newName: String) {
        val trimmed = newName.trim()
        val oldCat = _uiState.value.oldCategoryName.trim()

        val catId = CategoryClass.idForCategory(trimmed)
        val isDifferentCategory = catId != 0 && oldCat.isNotEmpty() && !trimmed.equals(oldCat, ignoreCase = true)

        if (catId != 0 && oldCat.isEmpty()) {
            // New budget: user selected an existing category from suggestions
            val existing = CategoryClass(catId)
            existing.hydrate()
            category = existing
            categoryBudgetItems.clear()
            val items = CategoryBudgetClass.budgetItemsForCategory(existing.category) ?: arrayListOf()
            categoryBudgetItems.addAll(items)
            ensureInitialBudgetTimeline()
            val segments = calculateScheduleSegments()
            _uiState.update {
                it.copy(
                    categoryName = existing.category,
                    budgetType = existing.type,
                    budgetPeriod = existing.budgetPeriod,
                    includeInBudgets = existing.includeInBudgets,
                    rollover = existing.rollover,
                    includeSubcategories = existing.includeSubcategories,
                    segments = segments,
                    nameError = null
                )
            }
        } else if (isDifferentCategory) {
            // User is renaming or adopting an existing category
            val existing = CategoryClass(catId)
            existing.hydrate()
            if (existing.hasBudget()) {
                // The category already has its own budget timeline -> block collision with helpful guidance
                category.category = newName
                _uiState.update {
                    it.copy(
                        categoryName = newName,
                        nameError = "Category '$trimmed' already has an existing budget. Edit it directly to make changes."
                    )
                }
            } else {
                // Target category exists in transactions/database, but has NO budget!
                // Allow user to adopt it (quasi-duplication) with zero errors!
                category.category = newName
                _uiState.update {
                    it.copy(
                        categoryName = newName,
                        nameError = null
                    )
                }
            }
        } else {
            category.category = newName
            _uiState.update {
                it.copy(
                    categoryName = newName,
                    nameError = null
                )
            }
        }
    }

    fun setBudgetType(type: Int) {
        category.type = type
        _uiState.update { it.copy(budgetType = type) }
    }

    fun setBudgetPeriod(period: Int) {
        category.budgetPeriod = period
        _uiState.update { it.copy(budgetPeriod = period) }
    }

    fun toggleIncludeInBudgets() {
        val next = !_uiState.value.includeInBudgets
        category.includeInBudgets = next
        _uiState.update { it.copy(includeInBudgets = next) }
    }

    fun toggleRollover() {
        val next = !_uiState.value.rollover
        category.rollover = next
        _uiState.update { it.copy(rollover = next) }
    }

    fun toggleIncludeSubcategories() {
        val next = !_uiState.value.includeSubcategories
        category.includeSubcategories = next
        _uiState.update { it.copy(includeSubcategories = next) }
    }

    private fun calculateScheduleSegments(): List<BudgetScheduleSegment> {
        val segments = mutableListOf<BudgetScheduleSegment>()
        if (categoryBudgetItems.isEmpty()) return segments

        categoryBudgetItems.sortWith(Comparator.comparing(CategoryBudgetClass::getDate))

        for ((i, current) in categoryBudgetItems.withIndex()) {
            val from = CalExt.beginningOfDay(current.date.clone() as GregorianCalendar)
            val amount = current.budgetLimit
            val period = if (current.budgetPeriod != -1) current.budgetPeriod else category.budgetPeriod
            val reset = current.resetRollover
            val isGap = amount <= 0.0001

            if (i < categoryBudgetItems.size - 1) {
                val next = categoryBudgetItems[i + 1]
                val to = CalExt.endOfDay(next.date.clone() as GregorianCalendar).apply {
                    add(Calendar.DAY_OF_MONTH, -1)
                }
                segments.add(BudgetScheduleSegment(from, to, false, amount, period, reset, isGap, current))
            } else {
                segments.add(BudgetScheduleSegment(from, null, true, amount, period, reset, isGap, current))
            }
        }
        return segments.reversed() // Newest first for UI display
    }

    fun planScheduleAdjustments(
        fromDate: GregorianCalendar,
        toDate: GregorianCalendar?,
        isOngoing: Boolean,
        editingRecord: CategoryBudgetClass?
    ): BudgetAdjustmentPlan {
        val context = SMMoney.getAppContext()
        val bulletPoints = mutableListOf<String>()
        val itemsToRemove = mutableListOf<CategoryBudgetClass>()
        val itemsToShift = mutableListOf<Pair<CategoryBudgetClass, GregorianCalendar>>()
        var requiresEndBoundary = false
        var endBoundaryDate: GregorianCalendar? = null
        var endBoundaryRate = 0.0

        val startDay = CalExt.beginningOfDay(fromDate.clone() as GregorianCalendar)
        val endDay = if (!isOngoing && toDate != null) CalExt.beginningOfDay(toDate.clone() as GregorianCalendar) else null

        val currentSegments = calculateScheduleSegments()
        var straddlingAfterItem: CategoryBudgetClass? = null
        var rateAtExitBoundary = 0.0

        for ((segFromDate, segToDate, _, amount, _, _, _, src) in currentSegments) {
            if (src == null || src == editingRecord) continue

            val segFrom = CalExt.beginningOfDay(segFromDate.clone() as GregorianCalendar)
            val segTo = segToDate?.let { CalExt.beginningOfDay(it.clone() as GregorianCalendar) }

            if (segFrom.before(startDay)) {
                if (segTo == null || !segTo.before(startDay)) {
                    val newPrevEnd = (startDay.clone() as GregorianCalendar).apply {
                        add(Calendar.DAY_OF_MONTH, -1)
                    }
                    val oldToStr = segTo?.let { CalExt.descriptionWithMediumDate(it) } ?: context.getString(R.string.BUDGETS_ONGOING)
                    bulletPoints.add(
                        context.getString(
                            R.string.BUDGETS_OVERLAP_ITEM_PRECEDING,
                            CurrencyExt.amountAsCurrency(amount),
                            CalExt.descriptionWithMediumDate(newPrevEnd),
                            oldToStr
                        )
                    )
                }
                if (endDay != null && (segTo == null || !segTo.before(endDay))) {
                    rateAtExitBoundary = amount
                }
                continue
            }

            if (isOngoing) {
                itemsToRemove.add(src)
                val toStr = segTo?.let { CalExt.descriptionWithMediumDate(it) } ?: context.getString(R.string.BUDGETS_ONGOING)
                bulletPoints.add(
                    context.getString(
                        R.string.BUDGETS_OVERLAP_ITEM_REMOVED,
                        CalExt.descriptionWithMediumDate(segFrom),
                        toStr,
                        CurrencyExt.amountAsCurrency(amount)
                    )
                )
            } else {
                if (segTo != null && !segTo.after(endDay)) {
                    itemsToRemove.add(src)
                    bulletPoints.add(
                        context.getString(
                            R.string.BUDGETS_OVERLAP_ITEM_REMOVED,
                            CalExt.descriptionWithMediumDate(segFrom),
                            CalExt.descriptionWithMediumDate(segTo),
                            CurrencyExt.amountAsCurrency(amount)
                        )
                    )
                } else if (!segFrom.after(endDay)) {
                    straddlingAfterItem = src
                    rateAtExitBoundary = amount
                }
            }
        }

        if (!isOngoing && endDay != null) {
            val dayAfter = (endDay.clone() as GregorianCalendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            if (straddlingAfterItem != null) {
                itemsToShift.add(straddlingAfterItem to dayAfter)
                bulletPoints.add(
                    context.getString(
                        R.string.BUDGETS_OVERLAP_ITEM_SHIFTED,
                        CurrencyExt.amountAsCurrency(straddlingAfterItem.budgetLimit),
                        CalExt.descriptionWithMediumDate(dayAfter),
                        CalExt.descriptionWithMediumDate(straddlingAfterItem.date)
                    )
                )
            } else {
                val existsAtDayAfter = categoryBudgetItems.any { item ->
                    item != editingRecord && !itemsToRemove.contains(item) && CalExt.beginningOfDay(item.date) == dayAfter
                }
                if (!existsAtDayAfter) {
                    requiresEndBoundary = true
                    endBoundaryDate = dayAfter
                    endBoundaryRate = rateAtExitBoundary
                }
            }
        }

        return BudgetAdjustmentPlan(
            bulletPoints = bulletPoints,
            itemsToRemove = itemsToRemove,
            itemsToShift = itemsToShift,
            requiresEndBoundary = requiresEndBoundary,
            endBoundaryDate = endBoundaryDate,
            endBoundaryRate = endBoundaryRate
        )
    }

    fun applyInterval(
        fromDate: GregorianCalendar,
        amount: Double,
        period: Int,
        resetRollover: Boolean,
        editingRecord: CategoryBudgetClass?,
        plan: BudgetAdjustmentPlan
    ) {
        val startDay = CalExt.beginningOfDay(fromDate.clone() as GregorianCalendar)

        for (item in plan.itemsToRemove) {
            categoryBudgetItems.remove(item)
            deletedCategoryBudgetItems.add(item)
        }

        for ((item, newDate) in plan.itemsToShift) {
            item.date = newDate
        }

        if (editingRecord != null) {
            editingRecord.date = startDay
            editingRecord.budgetLimit = amount
            editingRecord.budgetPeriod = period
            editingRecord.resetRollover = resetRollover
        } else {
            val existing = categoryBudgetItems.firstOrNull { CalExt.beginningOfDay(it.date) == startDay }
            if (existing != null) {
                existing.budgetLimit = amount
                existing.budgetPeriod = period
                existing.resetRollover = resetRollover
            } else {
                val newItem = CategoryBudgetClass().apply {
                    categoryName = category.category ?: ""
                    date = startDay
                    budgetLimit = amount
                    budgetPeriod = period
                    this.resetRollover = resetRollover
                }
                categoryBudgetItems.add(newItem)
            }
        }

        if (plan.requiresEndBoundary && plan.endBoundaryDate != null) {
            val boundaryDate = plan.endBoundaryDate
            val found = categoryBudgetItems.firstOrNull { CalExt.beginningOfDay(it.date) == boundaryDate }
            if (found == null) {
                val boundaryItem = CategoryBudgetClass().apply {
                    categoryName = category.category ?: ""
                    date = boundaryDate
                    budgetLimit = plan.endBoundaryRate
                    budgetPeriod = period
                    this.resetRollover = false
                }
                categoryBudgetItems.add(boundaryItem)
            }
        }

        // Clean up redundant same-day items
        categoryBudgetItems.sortWith(Comparator.comparing(CategoryBudgetClass::getDate))
        val toRemove = mutableListOf<CategoryBudgetClass>()
        for (i in 0 until categoryBudgetItems.size - 1) {
            val c1 = categoryBudgetItems[i]
            val c2 = categoryBudgetItems[i + 1]
            if (CalExt.beginningOfDay(c1.date) == CalExt.beginningOfDay(c2.date)) {
                toRemove.add(c1)
            }
        }
        for (item in toRemove) {
            categoryBudgetItems.remove(item)
            deletedCategoryBudgetItems.add(item)
        }

        // Update latest limit
        if (categoryBudgetItems.isNotEmpty()) {
            categoryBudgetItems.sortWith(Comparator.comparing(CategoryBudgetClass::getDate))
            category.budgetLimit = categoryBudgetItems.last().budgetLimit
        }

        _uiState.update { it.copy(segments = calculateScheduleSegments()) }
    }

    fun deleteSegment(segment: BudgetScheduleSegment): Boolean {
        val src = segment.sourceRecord ?: return false
        if (categoryBudgetItems.size <= 1) return false
        categoryBudgetItems.remove(src)
        deletedCategoryBudgetItems.add(src)
        _uiState.update { it.copy(segments = calculateScheduleSegments()) }
        return true
    }

    fun checkAndSave() {
        val catName = _uiState.value.categoryName.trim()

        if (catName.isEmpty()) {
            _uiState.update { it.copy(nameError = "Category name cannot be empty") }
            return
        }

        if (_uiState.value.nameError != null) {
            return
        }

        performSave()
    }

    fun performSave() {
        viewModelScope.launch(Dispatchers.IO) {
            val catName = _uiState.value.categoryName.trim()
            category.category = catName
            category.saveToDatabase()

            for (item in categoryBudgetItems) {
                item.categoryName = catName
                item.saveToDatabase()
            }

            for (item in deletedCategoryBudgetItems) {
                if (item.categoryBudgetID != 0) {
                    item.deleteFromDatabase()
                }
            }

            withContext(Dispatchers.Main) {
                _uiState.update { it.copy(isSaved = true) }
            }
        }
    }
}
