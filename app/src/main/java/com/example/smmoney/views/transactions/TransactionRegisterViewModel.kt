package com.example.smmoney.views.transactions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import com.example.smmoney.repositories.AccountRepository
import com.example.smmoney.repositories.TransactionRegisterItem
import com.example.smmoney.repositories.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransactionRegisterUiState(
    val accountName: String? = null,
    val categoryName: String? = null,
    val title: String = "Transactions",
    val currencyCode: String = "USD",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val currentBalanceType: Int = Enums.kBalanceTypeCurrent,
    val balanceAmountFormatted: String = "$0.00",
    val showRunningBalance: Boolean = true,
    val sortField: String = "",
    val isSortDescending: Boolean = true,
    val transactions: List<TransactionRegisterItem> = emptyList(),
    val isLoading: Boolean = false,
    val showFutureBalanceSheet: Boolean = false
)

class TransactionRegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(TransactionRegisterUiState())
    val uiState: StateFlow<TransactionRegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            TransactionRepository.transactionsChanged.collect {
                refresh()
            }
        }
        viewModelScope.launch {
            AccountRepository.accountsChanged.collect {
                refresh()
            }
        }
    }

    fun initRegister(accountName: String? = null, categoryName: String? = null) {
        val initialBalType = Prefs.getIntPref(Prefs.BALANCETYPE)
        val showRunning = Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_RUNNING_FIELD)
        val currentSort = Prefs.getStringPref(Prefs.TRANSACTIONS_SORTON) ?: ""
        val isDesc = !Prefs.getStringPref(Prefs.NEWESTTRANSACTIONFIRST).equals(com.example.smmoney.SMMoney.getAppContext().getString(com.example.smmoney.R.string.TRANSACTIONS_OPTIONS_ASCENDING), ignoreCase = true)
        _uiState.update {
            it.copy(
                accountName = accountName,
                categoryName = categoryName,
                title = accountName ?: categoryName ?: "All Transactions",
                showRunningBalance = showRunning,
                sortField = currentSort,
                isSortDescending = isDesc,
                currentBalanceType = if (initialBalType in 0..4) initialBalType else Enums.kBalanceTypeCurrent
            )
        }
        refresh()
    }

    fun setSort(sortField: String, isDescending: Boolean) {
        Prefs.setPref(Prefs.TRANSACTIONS_SORTON, sortField)
        val orderString = com.example.smmoney.SMMoney.getAppContext().getString(
            if (isDescending) com.example.smmoney.R.string.TRANSACTIONS_OPTIONS_DESCENDING
            else com.example.smmoney.R.string.TRANSACTIONS_OPTIONS_ASCENDING
        )
        Prefs.setPref(Prefs.NEWESTTRANSACTIONFIRST, orderString)
        _uiState.update {
            it.copy(sortField = sortField, isSortDescending = isDescending)
        }
        refresh()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refresh()
    }

    fun setSearchActive(active: Boolean) {
        _uiState.update {
            it.copy(
                isSearchActive = active,
                searchQuery = if (!active) "" else it.searchQuery
            )
        }
        if (!active) refresh()
    }

    fun nextBalanceType() {
        val next = when (_uiState.value.currentBalanceType) {
            Enums.kBalanceTypeCurrent -> Enums.kBalanceTypeCleared
            Enums.kBalanceTypeCleared -> Enums.kBalanceTypeFuture
            Enums.kBalanceTypeFuture -> Enums.kBalanceTypeAvailableFunds
            Enums.kBalanceTypeAvailableFunds -> Enums.kBalanceTypeAvailableCredit
            else -> Enums.kBalanceTypeCurrent
        }
        _uiState.update { it.copy(currentBalanceType = next) }
        Prefs.setPref(Prefs.BALANCETYPE, next)
        refresh()
    }

    fun previousBalanceType() {
        val prev = when (_uiState.value.currentBalanceType) {
            Enums.kBalanceTypeCurrent -> Enums.kBalanceTypeAvailableCredit
            Enums.kBalanceTypeAvailableCredit -> Enums.kBalanceTypeAvailableFunds
            Enums.kBalanceTypeAvailableFunds -> Enums.kBalanceTypeFuture
            Enums.kBalanceTypeFuture -> Enums.kBalanceTypeCleared
            else -> Enums.kBalanceTypeCurrent
        }
        _uiState.update { it.copy(currentBalanceType = prev) }
        Prefs.setPref(Prefs.BALANCETYPE, prev)
        refresh()
    }

    fun onBalanceBarCenterClicked() {
        if (_uiState.value.currentBalanceType == Enums.kBalanceTypeFuture) {
            _uiState.update { it.copy(showFutureBalanceSheet = true) }
        } else {
            nextBalanceType()
        }
    }

    fun setFutureBalanceSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showFutureBalanceSheet = visible) }
    }

    fun postProjectedTransaction(item: TransactionRegisterItem) {
        viewModelScope.launch {
            TransactionRepository.postProjectedTransaction(item.repeatingScheduleId, item.date)
        }
    }

    fun skipProjectedOccurrence(item: TransactionRegisterItem) {
        viewModelScope.launch {
            TransactionRepository.skipProjectedOccurrence(item.repeatingScheduleId)
        }
    }

    fun deleteRepeatingSeries(item: TransactionRegisterItem) {
        viewModelScope.launch {
            TransactionRepository.deleteRepeatingSeries(item.repeatingScheduleId)
        }
    }

    fun toggleTransactionCleared(item: TransactionRegisterItem) {
        viewModelScope.launch {
            TransactionRepository.setTransactionCleared(item.transactionId, !item.isCleared)
        }
    }

    fun deleteTransaction(item: TransactionRegisterItem) {
        viewModelScope.launch {
            TransactionRepository.deleteTransaction(item.transactionId)
        }
    }

    fun markAllAsCleared() {
        val ids = _uiState.value.transactions.map { it.transactionId }
        viewModelScope.launch {
            TransactionRepository.markAllAsCleared(ids)
        }
    }

    fun applyBalanceAdjustment(statementBalance: Double, onlyCleared: Boolean) {
        val acct = _uiState.value.accountName
        if (acct.isNullOrBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            // subTotal represents the signed balance impact in the account currency.
            // (amount is the absolute / foreign currency amount from splits)
            val currentBal = if (onlyCleared) {
                _uiState.value.transactions.filter { it.isCleared }.sumOf { it.subTotal }
            } else {
                // If there are transactions, the newest transaction's runningBalance
                // or sum of subTotals matches the overall account balance.
                _uiState.value.transactions.sumOf { it.subTotal }
            }
            val diff = statementBalance - currentBal
            if (kotlin.math.abs(diff) > 0.005) {
                TransactionRepository.postBalanceAdjustment(acct, diff, onlyCleared)
            }
        }
    }

    fun rollupTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value
            val filter = com.example.smmoney.records.FilterClass()
            if (!state.accountName.isNullOrBlank()) {
                filter.account = state.accountName
            }
            if (!state.categoryName.isNullOrBlank()) {
                filter.category = state.categoryName
            }
            val rawList = com.example.smmoney.database.TransactionDB.queryWithFilter(filter)
            if (!rawList.isNullOrEmpty()) {
                com.example.smmoney.database.TransactionDB.rollupTransactionsInFilter(rawList, filter)
                TransactionRepository.notifyTransactionsChanged()
            }
        }
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }

            val state = _uiState.value
            val list = TransactionRepository.queryTransactions(
                accountName = state.accountName,
                categoryName = state.categoryName,
                searchQuery = state.searchQuery,
                balanceType = state.currentBalanceType
            )

            val curr = if (!state.accountName.isNullOrBlank()) {
                val acct = AccountRepository.getAccountByName(state.accountName)
                acct?.currencyCode ?: Prefs.getStringPref(Prefs.HOMECURRENCYCODE) ?: "USD"
            } else {
                Prefs.getStringPref(Prefs.HOMECURRENCYCODE) ?: "USD"
            }

            _uiState.update {
                it.copy(
                    transactions = list,
                    currencyCode = curr,
                    isLoading = false
                )
            }
            updateBalanceBar()
        }
    }

    private fun updateBalanceBar() {
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value
            val formatted = if (!state.accountName.isNullOrBlank()) {
                val acct = AccountRepository.getAccountByName(state.accountName)
                if (acct != null) {
                    val bal = acct.balanceOfType(state.currentBalanceType)
                    CurrencyExt.amountAsCurrency(bal, acct.currencyCode)
                } else {
                    "$0.00"
                }
            } else {
                val totals = AccountRepository.calculateBalanceBarTotals(state.currentBalanceType)
                totals.formattedTotal
            }

            _uiState.update { it.copy(balanceAmountFormatted = formatted) }
        }
    }
}
