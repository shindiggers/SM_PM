package com.example.smmoney.views.transactions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Prefs
import com.example.smmoney.records.RepeatingTransactionClass
import com.example.smmoney.records.SplitsClass
import com.example.smmoney.records.TransactionClass
import com.example.smmoney.repositories.AccountItem
import com.example.smmoney.repositories.AccountRepository
import com.example.smmoney.repositories.TransactionRepository
import com.example.smmoney.views.transactions.components.RepeatingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.GregorianCalendar
import kotlin.math.abs

enum class TransactionTypeTab {
    EXPENSE,
    INCOME,
    TRANSFER
}

data class SplitItemUi(
    val splitId: Int = 0,
    val category: String = "",
    val amountStr: String = "0.00",
    val memo: String = "",
    val className: String = ""
)

data class TransactionEditUiState(
    val transactionId: Int = 0,
    val isNewTransaction: Boolean = true,
    val isDuplicatedTransaction: Boolean = false,
    val typeTab: TransactionTypeTab = TransactionTypeTab.EXPENSE,
    val accountName: String = "",
    val accountCurrency: String = "USD",
    val accountDefaultFee: Double = 0.0,
    val isAccountFeePercent: Boolean = false,
    val destinationAccountName: String = "",
    val date: GregorianCalendar = GregorianCalendar(),
    val amountInput: String = "",
    val foreignAmount: Double = 0.0,
    val foreignCurrency: String = "USD",
    val exchangeRate: Double = 1.0,
    val isMultiCurrencyActive: Boolean = false,
    val payee: String = "",
    val category: String = "",
    val className: String = "",
    val checkNumber: String = "",
    val memo: String = "",
    val isCleared: Boolean = false,
    val isSplit: Boolean = false,
    val splits: List<SplitItemUi> = emptyList(),
    val photos: List<String> = emptyList(),
    val repeatingConfig: RepeatingConfig = RepeatingConfig(),
    val payeeSuggestions: List<String> = emptyList(),
    val categorySuggestions: List<String> = emptyList(),
    val classSuggestions: List<String> = emptyList(),
    val idSuggestions: List<String> = emptyList(),
    val quickCurrencies: List<String> = listOf("GBP", "EUR", "USD"),
    val isSaved: Boolean = false,
    val errorMessage: String? = null
) {
    val totalAmount: Double get() = amountInput.toDoubleOrNull() ?: 0.0
    val splitsTotal: Double get() = splits.sumOf { it.amountStr.toDoubleOrNull() ?: 0.0 }
    val unallocatedSplitAmount: Double get() = totalAmount - splitsTotal
}

class TransactionEditViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(TransactionEditUiState())
    val uiState: StateFlow<TransactionEditUiState> = _uiState.asStateFlow()

    fun loadTransaction(transactionId: Int, defaultAccount: String? = null, duplicateFromId: Int = 0, overrideDateMillis: Long? = null) {
        viewModelScope.launch {
            val homeCurrency = Prefs.getStringPref(Prefs.HOMECURRENCYCODE) ?: "USD"
            val recentCurrencies = CurrencyExt.getRecentCurrencies() ?: listOf("GBP", "EUR", "USD")
            val quickCurr = recentCurrencies.take(3).ifEmpty { listOf("GBP", "EUR", "USD") }

            val sourceId = if (duplicateFromId > 0) duplicateFromId else transactionId
            val isDuplicate = duplicateFromId > 0

            if (sourceId > 0) {
                val t = TransactionRepository.getTransactionById(sourceId)
                if (t != null) {
                    val splitsList = TransactionRepository.getSplitsForTransaction(sourceId)
                    val repSchedule = TransactionRepository.getRepeatingScheduleForTransaction(sourceId)

                    val typeTab = when {
                        t.isTransfer -> TransactionTypeTab.TRANSFER
                        t.type == 1 || t.type == 5 -> TransactionTypeTab.INCOME
                        else -> TransactionTypeTab.EXPENSE
                    }

                    val repConfig = if (repSchedule != null && !isDuplicate) {
                        RepeatingConfig(
                            isRepeating = true,
                            type = repSchedule.type,
                            frequency = repSchedule.frequency,
                            repeatOn = repSchedule.repeatOn,
                            endType = if (repSchedule.endDate != null) 2 else 0,
                            endDate = repSchedule.endDate
                        )
                    } else {
                        RepeatingConfig()
                    }

                    val rawSplits = splitsList.map { s ->
                        SplitItemUi(
                            splitId = if (isDuplicate) 0 else s.splitID,
                            category = s.category ?: "",
                            amountStr = String.format(java.util.Locale.US, "%.2f", abs(s.amount)),
                            memo = s.memo ?: "",
                            className = s.className ?: ""
                        )
                    }

                    val acctRecord = AccountRepository.getAccountByName(t.account)
                    val acctCurr = acctRecord?.currencyCode ?: homeCurrency
                    val isForeign = t.xrate != 0.0 && t.xrate != 1.0
                    val acctFee = acctRecord?.fee ?: 0.0
                    val isPctFee = acctRecord?.fixedPercent == com.example.smmoney.misc.Enums.kFeeTypePercent

                    val targetDate = if (overrideDateMillis != null) {
                        val cal = GregorianCalendar()
                        cal.timeInMillis = overrideDateMillis
                        cal
                    } else {
                        // When overrideDateMillis is null, keep the original transaction's date (t.date)
                        t.date ?: GregorianCalendar()
                    }

                    _uiState.update {
                        it.copy(
                            transactionId = if (isDuplicate) 0 else transactionId,
                            isNewTransaction = isDuplicate,
                            isDuplicatedTransaction = isDuplicate,
                            typeTab = typeTab,
                            accountName = t.account ?: "",
                            accountCurrency = acctCurr,
                            accountDefaultFee = acctFee,
                            isAccountFeePercent = isPctFee,
                            destinationAccountName = t.transferToAccount ?: "",
                            date = targetDate,
                            amountInput = if (isForeign) String.format(java.util.Locale.US, "%.2f", abs(t.amount)) else String.format(java.util.Locale.US, "%.2f", abs(t.subTotal)),
                            foreignAmount = abs(t.amount),
                            foreignCurrency = t.currencyCode ?: acctCurr,
                            exchangeRate = if (t.xrate > 0) t.xrate else 1.0,
                            isMultiCurrencyActive = isForeign,
                            payee = t.payee ?: "",
                            category = t.category ?: "",
                            className = t.className ?: "",
                            checkNumber = if (isDuplicate) "" else (t.checkNumber ?: ""),
                            memo = t.memo ?: "",
                            isCleared = !isDuplicate && t.cleared,
                            isSplit = rawSplits.size > 1,
                            splits = if (rawSplits.size > 1) rawSplits else emptyList(),
                            photos = if (isDuplicate) emptyList() else (t.imageFileNames() ?: emptyList()),
                            repeatingConfig = repConfig,
                            quickCurrencies = quickCurr
                        )
                    }
                    updatePayeeSuggestions(t.payee ?: "")
                    updateCategorySuggestions(t.category ?: "")
                    updateClassSuggestions(t.className ?: "")
                    updateIdSuggestions(if (isDuplicate) "" else (t.checkNumber ?: ""))
                    return@launch
                }
            }

            // New Transaction Defaults
            val acctName = defaultAccount ?: ""
            val acctRecord = if (acctName.isNotBlank()) AccountRepository.getAccountByName(acctName) else null
            val acctCurr = acctRecord?.currencyCode ?: homeCurrency

            val initialDate = GregorianCalendar()
            if (Prefs.getBooleanPref(Prefs.USE_LAST_DATE)) {
                val lastDateMillis = Prefs.getLongPref(Prefs.LAST_SAVED_TRANSACTION_DATE)
                if (lastDateMillis > 0) {
                    initialDate.timeInMillis = lastDateMillis
                }
            }

            val acctFee = acctRecord?.fee ?: 0.0
            val isPctFee = acctRecord?.fixedPercent == com.example.smmoney.misc.Enums.kFeeTypePercent

            _uiState.update {
                it.copy(
                    isNewTransaction = true,
                    accountName = acctName,
                    accountCurrency = acctCurr,
                    accountDefaultFee = acctFee,
                    isAccountFeePercent = isPctFee,
                    foreignCurrency = acctCurr,
                    quickCurrencies = quickCurr,
                    date = initialDate
                )
            }
            updatePayeeSuggestions("")
            updateCategorySuggestions("")
            updateClassSuggestions("")
            updateIdSuggestions("")
        }
    }

    fun setTypeTab(tab: TransactionTypeTab) {
        _uiState.update { it.copy(typeTab = tab) }
    }

    fun setAccount(account: AccountItem) {
        viewModelScope.launch {
            val record = AccountRepository.getAccountByName(account.name)
            val acctFee = record?.fee ?: 0.0
            val isPctFee = record?.fixedPercent == com.example.smmoney.misc.Enums.kFeeTypePercent
            _uiState.update {
                it.copy(
                    accountName = account.name,
                    accountCurrency = account.currencyCode,
                    accountDefaultFee = acctFee,
                    isAccountFeePercent = isPctFee
                )
            }
        }
    }

    fun setDestinationAccount(account: AccountItem) {
        _uiState.update { it.copy(destinationAccountName = account.name) }
    }

    fun setDate(date: GregorianCalendar) {
        _uiState.update { it.copy(date = date) }
    }

    fun onDigitEntered(digit: String) {
        _uiState.update { curr ->
            val cur = curr.amountInput
            val next = when (digit) {
                "." -> if (cur.contains(".")) cur else if (cur.isEmpty()) "0." else "$cur."
                "-" -> if (cur.startsWith("-")) cur.substring(1) else "-$cur"
                else -> cur + digit
            }
            curr.copy(amountInput = next)
        }
    }

    fun onBackspace() {
        _uiState.update { curr ->
            val cur = curr.amountInput
            val next = if (cur.isNotEmpty()) cur.substring(0, cur.length - 1) else ""
            curr.copy(amountInput = next)
        }
    }

    fun onClearAmount() {
        _uiState.update { it.copy(amountInput = "") }
    }

    fun setQuickCurrency(currency: String) {
        CurrencyExt.addRecentCurrency(currency)
        val updatedRecents = CurrencyExt.getRecentCurrencies() ?: listOf("GBP", "EUR", "USD")
        val updatedQuickCurr = (listOf(currency) + updatedRecents).distinct().take(4)

        _uiState.update { curr ->
            val isForeign = !currency.equals(curr.accountCurrency, ignoreCase = true)
            curr.copy(
                foreignCurrency = currency,
                isMultiCurrencyActive = isForeign,
                quickCurrencies = updatedQuickCurr
            )
        }

        // Automatically fetch live rate if "update exchange rates" setting is enabled or rate is default
        val state = _uiState.value
        if (state.isMultiCurrencyActive) {
            viewModelScope.launch(Dispatchers.IO) {
                com.example.smmoney.misc.ExchangeRateClass(false) { rate ->
                    if (rate > 0) {
                        _uiState.update { it.copy(exchangeRate = rate) }
                    }
                }.lookupExchangeRate("latest", currency, state.accountCurrency, null)
            }
        }
    }

    fun setFxDetails(rate: Double, convertedAmount: Double) {
        _uiState.update {
            it.copy(
                exchangeRate = rate,
                foreignAmount = convertedAmount,
                isMultiCurrencyActive = true
            )
        }
    }

    fun onPayeeChanged(payee: String) {
        _uiState.update { it.copy(payee = payee) }
        updatePayeeSuggestions(payee)
        updateCategorySuggestionsForPayee()
    }

    fun onCategoryChanged(category: String) {
        _uiState.update { it.copy(category = category) }
        updateCategorySuggestions(category)
    }

    fun onClassNameChanged(className: String) {
        _uiState.update { it.copy(className = className) }
        updateClassSuggestions(className)
    }

    fun onCheckNumberChanged(checkNumber: String) {
        _uiState.update { it.copy(checkNumber = checkNumber) }
        updateIdSuggestions(checkNumber)
    }

    fun applyNextCheckNumber() {
        val acct = _uiState.value.accountName
        viewModelScope.launch {
            val nextNum = TransactionRepository.getNextCheckNumber(acct)
            _uiState.update { it.copy(checkNumber = nextNum) }
        }
    }

    fun onMemoChanged(memo: String) {
        _uiState.update { it.copy(memo = memo) }
    }

    fun onClearedToggled(cleared: Boolean) {
        _uiState.update { it.copy(isCleared = cleared) }
    }

    fun setSplitMode(enabled: Boolean) {
        _uiState.update { state ->
            val initialSplits = if (enabled && state.splits.isEmpty()) {
                listOf(
                    SplitItemUi(category = state.category, amountStr = state.amountInput.ifEmpty { "0.00" }),
                    SplitItemUi(category = "", amountStr = "0.00")
                )
            } else {
                state.splits
            }
            state.copy(isSplit = enabled, splits = initialSplits)
        }
    }

    fun updateSplitItem(index: Int, split: SplitItemUi) {
        _uiState.update { state ->
            val list = state.splits.toMutableList()
            if (index in list.indices) {
                list[index] = split
            }
            state.copy(splits = list)
        }
    }

    fun addSplitItem() {
        _uiState.update { state ->
            val remainder = state.unallocatedSplitAmount
            val nextAmount = if (remainder > 0) String.format(java.util.Locale.US, "%.2f", remainder) else "0.00"
            state.copy(splits = state.splits + SplitItemUi(amountStr = nextAmount))
        }
    }

    fun removeSplitItem(index: Int) {
        _uiState.update { state ->
            val list = state.splits.toMutableList()
            if (index in list.indices) {
                list.removeAt(index)
            }
            state.copy(splits = list)
        }
    }

    /**
     * Auto-balances the transaction total by updating amountInput to match the sum of all splits.
     */
    fun updateTotalToMatchSplits() {
        _uiState.update { state ->
            val sum = state.splitsTotal
            val newAmountStr = String.format(java.util.Locale.US, "%.2f", sum)
            state.copy(amountInput = newAmountStr)
        }
    }

    fun applyFeeSplit(feeAmount: Double, memoDescription: String) {
        if (feeAmount <= 0.0) return
        val feeLabel = "Fee"
        _uiState.update { state ->
            // Enable splits if not enabled
            val baseSplits = state.splits.ifEmpty {
                val base = state.amountInput.toDoubleOrNull() ?: 0.0
                if (base > 0) {
                    listOf(SplitItemUi(category = state.category, amountStr = String.format(java.util.Locale.US, "%.2f", base)))
                } else emptyList()
            }

            // Check if fee split exists already
            val existingIndex = baseSplits.indexOfFirst { it.category.equals(feeLabel, ignoreCase = true) }
            val updatedSplits = baseSplits.toMutableList()
            val feeSplitItem = SplitItemUi(
                category = feeLabel,
                amountStr = String.format(java.util.Locale.US, "%.2f", feeAmount),
                memo = memoDescription
            )

            val oldFeeAmount = if (existingIndex >= 0) {
                updatedSplits[existingIndex].amountStr.toDoubleOrNull() ?: 0.0
            } else 0.0

            if (existingIndex >= 0) {
                updatedSplits[existingIndex] = feeSplitItem
            } else {
                updatedSplits.add(feeSplitItem)
            }

            // Adjust the overall transaction total to include the net new fee amount
            // so splits remain perfectly balanced with the total amount.
            val currentTotal = state.amountInput.toDoubleOrNull() ?: 0.0
            val feeDelta = feeAmount - oldFeeAmount
            val newTotal = currentTotal + feeDelta
            val newAmountStr = String.format(java.util.Locale.US, "%.2f", newTotal)

            state.copy(
                amountInput = newAmountStr,
                isSplit = true,
                splits = updatedSplits
            )
        }
    }

    fun setRepeatingConfig(config: RepeatingConfig) {
        _uiState.update { it.copy(repeatingConfig = config) }
    }

    fun updatePayeeSuggestions(query: String) {
        viewModelScope.launch {
            val suggestions = TransactionRepository.getPayeeSuggestions(query)
            _uiState.update { it.copy(payeeSuggestions = suggestions) }
        }
    }

    fun updateCategorySuggestions(query: String) {
        viewModelScope.launch {
            val suggestions = TransactionRepository.getCategorySuggestions(query, _uiState.value.payee)
            _uiState.update { it.copy(categorySuggestions = suggestions) }
        }
    }

    fun updateClassSuggestions(query: String) {
        viewModelScope.launch {
            val suggestions = TransactionRepository.getClassSuggestions(query, _uiState.value.payee)
            _uiState.update { it.copy(classSuggestions = suggestions) }
        }
    }

    fun updateIdSuggestions(query: String) {
        viewModelScope.launch {
            val suggestions = TransactionRepository.getIdSuggestions(query, _uiState.value.payee)
            _uiState.update { it.copy(idSuggestions = suggestions) }
        }
    }

    fun addPhoto(fileName: String) {
        _uiState.update { it.copy(photos = it.photos + fileName) }
    }

    fun removePhoto(fileName: String) {
        _uiState.update { it.copy(photos = it.photos.filter { p -> p != fileName }) }
    }

    private fun updateCategorySuggestionsForPayee() {
        updateCategorySuggestions(_uiState.value.category)
        updateClassSuggestions(_uiState.value.className)
        updateIdSuggestions(_uiState.value.checkNumber)
    }

    fun saveTransaction() {
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value

            if (state.accountName.isBlank()) {
                _uiState.update { it.copy(errorMessage = "Please select an account") }
                return@launch
            }

            val originalRecord = if (state.transactionId > 0) {
                val orig = TransactionClass(state.transactionId)
                orig.hydrate()
                orig
            } else {
                TransactionClass(0)
            }

            val t = if (state.transactionId > 0) {
                TransactionRepository.getTransactionById(state.transactionId) ?: TransactionClass()
            } else {
                TransactionClass()
            }

            t.account = state.accountName
            t.date = state.date
            t.cleared = state.isCleared
            t.memo = state.memo
            t.className = state.className
            t.checkNumber = state.checkNumber

            val typeVal = when (state.typeTab) {
                TransactionTypeTab.EXPENSE -> 0
                TransactionTypeTab.INCOME -> 1
                TransactionTypeTab.TRANSFER -> 2
            }
            t.type = typeVal

            if (state.typeTab == TransactionTypeTab.TRANSFER) {
                t.transferToAccount = state.destinationAccountName
                t.payee = ""
            } else {
                t.payee = state.payee
                t.transferToAccount = null
            }

            val multiplier = if (state.typeTab == TransactionTypeTab.INCOME) 1.0 else -1.0
            val absTotal = abs(state.totalAmount)

            val signedSubTotal: Double
            val signedAmount: Double
            if (state.isMultiCurrencyActive && state.exchangeRate > 0) {
                // In PocketMoney schema:
                // subTotal = HOME / ACCOUNT currency amount (used for account balances & running totals)
                // amount = FOREIGN currency amount (the purchased amount in USD/EUR)
                // xrate = exchange rate
                val homeCurrencyAmount = absTotal * state.exchangeRate
                t.currencyCode = state.foreignCurrency
                t.xrate = state.exchangeRate
                signedSubTotal = homeCurrencyAmount * multiplier
                signedAmount = absTotal * multiplier
            } else {
                t.currencyCode = state.accountCurrency
                t.xrate = 1.0
                signedSubTotal = absTotal * multiplier
                signedAmount = absTotal * multiplier
            }
            t.subTotal = signedSubTotal
            t.amount = signedAmount

            // Prepare splits list on the transaction object BEFORE saving
            // In PocketMoney, t.saveToDatabase() persists t.splits into the splits table.
            if (state.isSplit && state.splits.isNotEmpty()) {
                val newSplits = ArrayList<SplitsClass>()
                for ((_, category, amountStr, memo, className) in state.splits) {
                    val s = SplitsClass() // Always create fresh split records so they are cleanly inserted
                    s.category = category
                    val splitAbs = abs(amountStr.toDoubleOrNull() ?: 0.0)
                    s.amount = splitAbs * multiplier
                    s.memo = memo
                    s.className = className
                    s.xrate = t.xrate
                    s.currencyCode = t.currencyCode
                    s.dirty = true
                    newSplits.add(s)
                }

                // Delete previously stored splits permanently, then write the new splits
                if (t.transactionID > 0) {
                    t.deleteSplitsfromDatabasePermentantly()
                }
                t.splits = newSplits
            } else {
                // Non-split transaction: ensure single split has the transaction's category & amount
                t.category = state.category
                t.amount = signedAmount
            }

            // Persist photos (joined by ';')
            t.imageLocation = state.photos.joinToString(";")

            t.saveToDatabase()

            // Synchronize counterpart transfer transactions across accounts (parity with legacy)
            TransactionRepository.saveUpdateTransfer(originalRecord, t)

            // Save last saved transaction date for USE_LAST_DATE preference
            Prefs.setPref(Prefs.LAST_SAVED_TRANSACTION_DATE, state.date.timeInMillis)

            // Honor the "Add new items to lists" setting (Prefs.AUTOADD_LOOKUPS)
            if (Prefs.getBooleanPref(Prefs.AUTOADD_LOOKUPS)) {
                com.example.smmoney.database.Database.autoAddLookupItemsFromTransaction(t)
            }

            // Save Repeating schedule if configured
            if (state.repeatingConfig.isRepeating) {
                val rep = TransactionRepository.getRepeatingScheduleForTransaction(t.transactionID)
                    ?: RepeatingTransactionClass()
                rep.transactionID = t.transactionID
                rep.type = state.repeatingConfig.type
                rep.frequency = state.repeatingConfig.frequency
                rep.repeatOn = state.repeatingConfig.repeatOn
                if (state.repeatingConfig.endType == 2) {
                    rep.endDate = state.repeatingConfig.endDate
                }
                rep.saveToDatabase()
            }

            TransactionRepository.notifyTransactionsChanged()
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}
