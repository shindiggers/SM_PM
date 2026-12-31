package com.example.smmoney.repositories

import com.example.smmoney.database.AccountDB
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import com.example.smmoney.records.AccountClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext

data class AccountItem(
    val accountId: Int,
    val name: String,
    val accountNumber: String,
    val type: Int,
    val typeName: String,
    val currencyCode: String,
    val exchangeRate: Double,
    val currentBalance: Double,
    val clearedBalance: Double,
    val futureBalance: Double,
    val availableFunds: Double,
    val isIncludedInTotalWorth: Boolean,
    val iconFileName: String?,
    val displayOrder: Int = 0
)

data class BalanceBarTotals(
    val balanceType: Int,
    val totalAmount: Double,
    val formattedTotal: String,
    val currencyCode: String,
    val includedAccountCount: Int
)

object AccountRepository {
    private val _accountsChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val accountsChanged: SharedFlow<Unit> = _accountsChanged.asSharedFlow()

    fun notifyAccountsChanged() {
        _accountsChanged.tryEmit(Unit)
    }

    suspend fun getAllAccounts(viewType: Int = Prefs.getIntPref(Prefs.VIEWACCOUNTS)): List<AccountClass> = withContext(Dispatchers.IO) {
        val raw = AccountDB.queryOnViewType(viewType) ?: arrayListOf()
        val list = ArrayList<AccountClass>()
        for (acct in raw) {
            acct.hydrate()
            list.add(acct)
        }
        list
    }

    suspend fun getAccountItems(viewType: Int = Prefs.getIntPref(Prefs.VIEWACCOUNTS)): List<AccountItem> = withContext(Dispatchers.IO) {
        val accounts = getAllAccounts(viewType)
        accounts.map { it.toAccountItem() }
    }

    suspend fun getAccountById(accountId: Int): AccountClass? = withContext(Dispatchers.IO) {
        if (accountId <= 0) return@withContext null
        val acct = AccountClass(accountId)
        acct.hydrate()
        acct
    }

    suspend fun getAccountByName(name: String): AccountClass? = withContext(Dispatchers.IO) {
        val acct = AccountDB.recordFor(name) ?: return@withContext null
        acct.hydrate()
        acct
    }

    suspend fun toggleAccountTotalWorth(accountId: Int, included: Boolean) = withContext(Dispatchers.IO) {
        val acct = getAccountById(accountId) ?: return@withContext
        acct.totalWorth = included
        acct.saveToDatabase()
        notifyAccountsChanged()
    }

    suspend fun deleteAccount(accountId: Int) = withContext(Dispatchers.IO) {
        val acct = getAccountById(accountId) ?: return@withContext
        com.example.smmoney.database.TransactionDB.deleteRecordsFromAccount(acct.account)
        com.example.smmoney.database.TransactionDB.deleteRepeatingRecordsFromAccount(acct.account)
        com.example.smmoney.database.TransactionDB.deleteRepetaingRecordsFromTransactionForAccount(acct.account)
        acct.deleted = true
        acct.saveToDatabase()
        notifyAccountsChanged()
        TransactionRepository.notifyTransactionsChanged()
    }

    suspend fun updateAccountDisplayOrders(orderedAccounts: List<AccountItem>) = withContext(Dispatchers.IO) {
        orderedAccounts.forEachIndexed { index, item ->
            val acct = getAccountById(item.accountId)
            if (acct != null) {
                acct.displayOrder = index
                acct.saveToDatabase()
            }
        }
        notifyAccountsChanged()
    }

    suspend fun updateAccountType(accountId: Int, newType: Int) = withContext(Dispatchers.IO) {
        val acct = getAccountById(accountId) ?: return@withContext
        acct.type = newType
        acct.saveToDatabase()
        notifyAccountsChanged()
    }

    suspend fun executeQuickTransfer(
        fromAccount: String,
        toAccount: String,
        amount: Double,
        date: java.util.GregorianCalendar,
        memo: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (fromAccount.isBlank() || toAccount.isBlank() || amount <= 0.0) return@withContext false
        val fromRecord = AccountDB.recordFor(fromAccount) ?: return@withContext false
        if (AccountDB.recordFor(toAccount) == null) return@withContext false

        val t = com.example.smmoney.records.TransactionClass()
        t.account = fromAccount
        t.subTotal = -kotlin.math.abs(amount)
        t.amount = -kotlin.math.abs(amount)
        t.currencyCode = fromRecord.currencyCode
        t.date = date
        t.memo = memo
        t.transferToAccount = toAccount
        t.initType()
        t.saveToDatabase()

        // Synchronize counterpart transfer transaction into destination account
        TransactionRepository.saveUpdateTransfer(com.example.smmoney.records.TransactionClass(0), t)

        TransactionRepository.notifyTransactionsChanged()
        notifyAccountsChanged()
        true
    }

    suspend fun calculateBalanceBarTotals(
        balanceType: Int,
        accounts: List<AccountItem>? = null
    ): BalanceBarTotals = withContext(Dispatchers.IO) {
        val items = accounts ?: getAccountItems()
        val homeCurrency = Prefs.getStringPref(Prefs.HOMECURRENCYCODE) ?: "USD"
        val isMultiCurrency = Prefs.getBooleanPref(Prefs.MULTIPLECURRENCIES)
        var sum = 0.0
        var includedCount = 0

        for ((_, _, _, _, _, _, exchangeRate, currentBalance, clearedBalance, futureBalance, availableFunds, isIncludedInTotalWorth) in items) {
            if (!isIncludedInTotalWorth) continue
            includedCount++

            val balance = when (balanceType) {
                Enums.kBalanceTypeCleared -> clearedBalance
                Enums.kBalanceTypeFuture -> futureBalance
                Enums.kBalanceTypeAvailableFunds -> availableFunds
                else -> currentBalance
            }

            val converted = if (isMultiCurrency && exchangeRate != 0.0 && exchangeRate != 1.0) {
                balance / exchangeRate
            } else {
                balance
            }
            sum += converted
        }

        BalanceBarTotals(
            balanceType = balanceType,
            totalAmount = sum,
            formattedTotal = CurrencyExt.amountAsCurrency(sum, homeCurrency),
            currencyCode = homeCurrency,
            includedAccountCount = includedCount
        )
    }

    private fun AccountClass.toAccountItem(): AccountItem {
        val typeInt = this.type
        val typeName = this.typeAsString() ?: ""
        val currency = this.currencyCode ?: Prefs.getStringPref(Prefs.HOMECURRENCYCODE) ?: "USD"

        return AccountItem(
            accountId = this.accountID,
            name = this.account ?: "",
            accountNumber = this.accountNumber ?: "",
            type = typeInt,
            typeName = typeName,
            currencyCode = currency,
            exchangeRate = this.exchangeRate,
            currentBalance = this.balanceOfType(Enums.kBalanceTypeCurrent),
            clearedBalance = this.balanceOfType(Enums.kBalanceTypeCleared),
            futureBalance = this.balanceOfType(Enums.kBalanceTypeFuture),
            availableFunds = this.balanceOfType(Enums.kBalanceTypeAvailableFunds),
            isIncludedInTotalWorth = this.totalWorth,
            iconFileName = this.iconFileName,
            displayOrder = this.displayOrder
        )
    }
}
