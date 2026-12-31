package com.example.smmoney.views.accounts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smmoney.R
import com.example.smmoney.SMMoney
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import com.example.smmoney.repositories.AccountItem
import com.example.smmoney.repositories.AccountRepository
import com.example.smmoney.repositories.BalanceBarTotals
import com.example.smmoney.repositories.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountGroupUi(
    val title: String,
    val prefKey: String,
    val isExpanded: Boolean,
    val accounts: List<AccountItem>,
    val groupTotalFormatted: String,
    val defaultType: Int = 0
)

data class AccountsUiState(
    val balanceBarTotals: BalanceBarTotals = BalanceBarTotals(
        balanceType = Enums.kBalanceTypeCurrent,
        totalAmount = 0.0,
        formattedTotal = "$0.00",
        currencyCode = "USD",
        includedAccountCount = 0
    ),
    val currentBalanceType: Int = Enums.kBalanceTypeCurrent,
    val accountGroups: List<AccountGroupUi> = emptyList(),
    val allAccounts: List<AccountItem> = emptyList(),
    val isGroupByAccountType: Boolean = true,
    val showRepeatingRow: Boolean = true,
    val showFiltersRow: Boolean = true,
    val isLoading: Boolean = false,
    val viewAccountsMode: Int = Enums.kViewAccountsAll,
    val showQuickTransferSheet: Boolean = false,
    val showViewOptionsSheet: Boolean = false,
    val pendingTypeChange: Pair<AccountItem, Int>? = null
)

class AccountsViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AccountsUiState())
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            AccountRepository.accountsChanged.collect {
                refresh()
            }
        }
        viewModelScope.launch {
            TransactionRepository.transactionsChanged.collect {
                refresh()
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }

            val viewMode = Prefs.getIntPref(Prefs.VIEWACCOUNTS)
            val rawAccounts = AccountRepository.getAccountItems(viewMode)
            val balanceType = Prefs.getIntPref(Prefs.BALANCETYPE)
            val currentBalType = if (balanceType in 0..4) balanceType else Enums.kBalanceTypeCurrent
            val balanceTotals = AccountRepository.calculateBalanceBarTotals(currentBalType, rawAccounts)

            val groupBy = Prefs.getBooleanPref(Prefs.GROUPBYACCOUNTTYPE)
            val showRepeating = Prefs.getBooleanPref(Prefs.REPEATINGTRANSACTIONS)
            val showFilters = Prefs.getBooleanPref(Prefs.FILTERS)

            val groups = if (groupBy) {
                buildAccountGroups(rawAccounts, currentBalType)
            } else {
                emptyList()
            }

            _uiState.update {
                it.copy(
                    balanceBarTotals = balanceTotals,
                    currentBalanceType = currentBalType,
                    accountGroups = groups,
                    allAccounts = rawAccounts,
                    isGroupByAccountType = groupBy,
                    showRepeatingRow = showRepeating,
                    showFiltersRow = showFilters,
                    viewAccountsMode = viewMode,
                    isLoading = false
                )
            }
        }
    }

    fun setViewAccountsMode(mode: Int) {
        Prefs.setPref(Prefs.VIEWACCOUNTS, mode)
        refresh()
    }

    fun setQuickTransferSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showQuickTransferSheet = visible) }
    }

    fun setViewOptionsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showViewOptionsSheet = visible) }
    }

    fun executeQuickTransfer(
        fromAccount: String,
        toAccount: String,
        amount: Double,
        date: java.util.GregorianCalendar,
        memo: String
    ) {
        viewModelScope.launch {
            AccountRepository.executeQuickTransfer(fromAccount, toAccount, amount, date, memo)
            _uiState.update { it.copy(showQuickTransferSheet = false) }
        }
    }

    fun onAccountsReordered(reorderedList: List<AccountItem>) {
        // Immediate in-memory update to eliminate double-render / swap flickering
        val currentBalType = _uiState.value.currentBalanceType
        val groupBy = _uiState.value.isGroupByAccountType
        val updatedGroups = if (groupBy) buildAccountGroups(reorderedList, currentBalType) else emptyList()

        _uiState.update {
            it.copy(
                allAccounts = reorderedList,
                accountGroups = updatedGroups
            )
        }
        viewModelScope.launch {
            AccountRepository.updateAccountDisplayOrders(reorderedList)
        }
    }

    fun setPendingTypeChange(change: Pair<AccountItem, Int>?) {
        _uiState.update { it.copy(pendingTypeChange = change) }
    }

    fun confirmAccountTypeChange(account: AccountItem, newType: Int) {
        viewModelScope.launch {
            AccountRepository.updateAccountType(account.accountId, newType)
            _uiState.update { it.copy(pendingTypeChange = null) }
            refresh()
        }
    }

    fun toggleAccountInclusion(account: AccountItem) {
        viewModelScope.launch {
            AccountRepository.toggleAccountTotalWorth(account.accountId, !account.isIncludedInTotalWorth)
        }
    }

    fun deleteAccount(account: AccountItem) {
        viewModelScope.launch {
            AccountRepository.deleteAccount(account.accountId)
        }
    }

    fun toggleSectionExpanded(prefKey: String, currentExpanded: Boolean) {
        Prefs.setPref(prefKey, !currentExpanded)
        refresh()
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

    private fun buildAccountGroups(accounts: List<AccountItem>, balanceType: Int): List<AccountGroupUi> {
        val context = SMMoney.getAppContext()
        val homeCurrency = Prefs.getStringPref(Prefs.HOMECURRENCYCODE) ?: "USD"

        val definitions = listOf(
            Triple(context.getString(R.string.ACCOUNTSECTION_BANKS), Prefs.COLLAPSE_BANKS, listOf(0)), // Checking
            Triple(context.getString(R.string.ACCOUNTSECTION_CASH), Prefs.COLLAPSE_CASH, listOf(1)), // Cash
            Triple(context.getString(R.string.ACCOUNTSECTION_CREDIT), Prefs.COLLAPSE_CREDITCARDS, listOf(2, 8)), // Credit / Credit Line
            Triple(context.getString(R.string.ACCOUNTSECTION_ASSETS), Prefs.COLLAPSE_ASSETS, listOf(3, 9)), // Asset / Investment
            Triple(context.getString(R.string.ACCOUNTSECTION_LIABILITIES), Prefs.COLLAPSE_LIABILITIES, listOf(4)), // Liability
            Triple(context.getString(R.string.ACCOUNTSECTION_ONLINE), Prefs.COLLAPSE_ONLINE, listOf(5)) // Online
        )

        return definitions.mapNotNull { (title, prefKey, typeCodes) ->
            val groupAccounts = accounts.filter { it.type in typeCodes }
            if (groupAccounts.isEmpty()) return@mapNotNull null

            val isExpanded = Prefs.getBooleanPref(prefKey)
            var groupSum = 0.0

            for ((_, _, _, _, _, _, exchangeRate, currentBalance, clearedBalance, futureBalance, availableFunds, isIncludedInTotalWorth) in groupAccounts) {
                if (!isIncludedInTotalWorth) continue
                val balance = when (balanceType) {
                    Enums.kBalanceTypeCleared -> clearedBalance
                    Enums.kBalanceTypeFuture -> futureBalance
                    Enums.kBalanceTypeAvailableFunds -> availableFunds
                    else -> currentBalance
                }
                val converted = if (exchangeRate != 0.0 && exchangeRate != 1.0) {
                    balance / exchangeRate
                } else {
                    balance
                }
                groupSum += converted
            }

            AccountGroupUi(
                title = title,
                prefKey = prefKey,
                isExpanded = isExpanded,
                accounts = groupAccounts,
                groupTotalFormatted = CurrencyExt.amountAsCurrency(groupSum, homeCurrency),
                defaultType = typeCodes.first()
            )
        }
    }
}
