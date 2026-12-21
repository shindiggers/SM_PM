package com.example.smmoney.views.budgets

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smmoney.misc.Prefs
import com.example.smmoney.records.CategoryClass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.GregorianCalendar

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(BudgetsUiState(isLoading = true))
    val uiState: StateFlow<BudgetsUiState> = _uiState.asStateFlow()

    private var currentDate: GregorianCalendar = GregorianCalendar()
    private var budgetPeriod: Int = Prefs.getIntPref(Prefs.DISPLAY_BUDGETPERIOD)
    private var sortType: BudgetSortType = BudgetSortType.fromId(Prefs.getIntPref(Prefs.BUDGETS_SORTON))
    private var sortOrder: BudgetSortOrder = BudgetSortOrder.fromId(Prefs.getIntPref(Prefs.BUDGETS_SORT_ORDER_ASCENDING))

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val newState = BudgetRepository.loadBudgetData(
                currentDate = currentDate,
                budgetPeriod = budgetPeriod,
                sortType = sortType,
                sortOrder = sortOrder
            )
            _uiState.value = newState
        }
    }

    fun nextPeriod() {
        currentDate = BudgetCalculationEngine.stepNextPeriod(currentDate, budgetPeriod)
        loadData()
    }

    fun previousPeriod() {
        currentDate = BudgetCalculationEngine.stepPreviousPeriod(currentDate, budgetPeriod)
        loadData()
    }

    fun goToToday() {
        currentDate = GregorianCalendar()
        loadData()
    }

    fun setDate(year: Int, month: Int, dayOfMonth: Int) {
        currentDate = GregorianCalendar(year, month, dayOfMonth)
        loadData()
    }

    fun setBudgetPeriod(newPeriod: Int) {
        budgetPeriod = newPeriod
        Prefs.setPref(Prefs.DISPLAY_BUDGETPERIOD, newPeriod)
        loadData()
    }

    fun setSort(newSortType: BudgetSortType, newSortOrder: BudgetSortOrder) {
        sortType = newSortType
        sortOrder = newSortOrder
        Prefs.setPref(Prefs.BUDGETS_SORTON, newSortType.id)
        Prefs.setPref(Prefs.BUDGETS_SORT_ORDER_ASCENDING, newSortOrder.id)
        loadData()
    }

    fun toggleIncomeExpanded() {
        val next = !_uiState.value.isIncomeExpanded
        BudgetRepository.setSectionExpanded(Prefs.COLLAPSE_INCOME, next)
        _uiState.update { it.copy(isIncomeExpanded = next) }
    }

    fun toggleExpenseExpanded() {
        val next = !_uiState.value.isExpenseExpanded
        BudgetRepository.setSectionExpanded(Prefs.COLLAPSE_EXPENSES, next)
        _uiState.update { it.copy(isExpenseExpanded = next) }
    }

    fun toggleUnbudgetedExpanded() {
        val next = !_uiState.value.isUnbudgetedExpanded
        BudgetRepository.setSectionExpanded(Prefs.COLLAPSE_UNBUDGETED, next)
        _uiState.update { it.copy(isUnbudgetedExpanded = next) }
    }

    fun deleteBudget(category: CategoryClass, keepCategoryBudgetItems: Boolean) {
        viewModelScope.launch {
            BudgetRepository.deleteBudget(category, keepCategoryBudgetItems)
            loadData()
        }
    }

    fun getBudgetPeriod(): Int = budgetPeriod
}
