package com.example.smmoney.repositories

import android.content.ContentValues
import com.example.smmoney.database.Database
import com.example.smmoney.database.TransactionDB
import com.example.smmoney.records.CategoryClass
import com.example.smmoney.records.ClassNameClass
import com.example.smmoney.records.IDClass
import com.example.smmoney.records.PayeeClass
import com.example.smmoney.records.RepeatingTransactionClass
import com.example.smmoney.records.SplitsClass
import com.example.smmoney.records.TransactionClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.GregorianCalendar
import java.util.Locale

data class TransactionRegisterItem(
    val transactionId: Int,
    val date: GregorianCalendar,
    val formattedDate: String, // 'yy' format (e.g. 22/12/26)
    val formattedTime: String,
    val payee: String,
    val category: String,
    val memo: String,
    val className: String,
    val checkNumber: String,
    val amount: Double,
    val subTotal: Double,
    val currencyCode: String,
    val exchangeRate: Double,
    val isCleared: Boolean,
    val isSplit: Boolean,
    val isTransfer: Boolean,
    val isDeposit: Boolean,
    val transferToAccount: String?,
    val isRepeating: Boolean,
    val runningBalance: Double,
    val accountCurrency: String = "USD",
    val isProjected: Boolean = false,
    val canPostNow: Boolean = false,
    val repeatingScheduleId: Int = 0
)

object TransactionRepository {
    private val _transactionsChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val transactionsChanged: SharedFlow<Unit> = _transactionsChanged.asSharedFlow()

    private val dateFormatter: SimpleDateFormat get() = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
    private val timeFormatter: SimpleDateFormat get() = SimpleDateFormat("HH:mm", Locale.getDefault())

    fun notifyTransactionsChanged() {
        _transactionsChanged.tryEmit(Unit)
        AccountRepository.notifyAccountsChanged()
    }

    /**
     * Fast inline toggle for Cleared status directly from the transaction register.
     */
    suspend fun setTransactionCleared(transactionId: Int, isCleared: Boolean) = withContext(Dispatchers.IO) {
        val cv = ContentValues()
        cv.put("cleared", if (isCleared) 1 else 0)
        Database.update(
            Database.TRANSACTIONS_TABLE_NAME,
            cv,
            "transactionID = ?",
            arrayOf(transactionId.toString())
        )
        notifyTransactionsChanged()
    }

    /**
     * Bulk marks all transactions in the given ID list as cleared.
     */
    suspend fun markAllAsCleared(transactionIds: List<Int>) = withContext(Dispatchers.IO) {
        if (transactionIds.isEmpty()) return@withContext
        val chunks = transactionIds.chunked(500)
        for (chunk in chunks) {
            val inClause = chunk.joinToString(",")
            Database.execSQL("UPDATE transactions SET cleared = 1, timestamp = ${System.currentTimeMillis() / 1000} WHERE transactionID IN ($inClause)")
        }
        notifyTransactionsChanged()
    }

    /**
     * Creates and saves a balancing reconciliation transaction.
     */
    suspend fun postBalanceAdjustment(accountName: String, adjustmentAmount: Double, isCleared: Boolean) = withContext(Dispatchers.IO) {
        val act = com.example.smmoney.database.AccountDB.recordFor(accountName)
        val context = com.example.smmoney.SMMoney.getAppContext()
        val trans = TransactionClass()
        trans.account = accountName
        trans.subTotal = adjustmentAmount
        trans.amount = adjustmentAmount
        trans.initType()
        trans.cleared = isCleared
        trans.category = context.getString(com.example.smmoney.R.string.TOOLS_RECONCILE_CATEGORY)
        trans.payee = context.getString(com.example.smmoney.R.string.TOOLS_RECONCILE_PAYEE)
        if (act != null) {
            trans.currencyCode = act.currencyCode
        }
        trans.saveToDatabase()
        notifyTransactionsChanged()
    }

    suspend fun getTransactionById(transactionId: Int): TransactionClass? = withContext(Dispatchers.IO) {
        if (transactionId <= 0) return@withContext null
        val t = TransactionClass(transactionId)
        t.hydrate()
        t
    }

    suspend fun getSplitsForTransaction(transactionId: Int): List<SplitsClass> = withContext(Dispatchers.IO) {
        val t = getTransactionById(transactionId) ?: return@withContext emptyList()
        t.splits ?: emptyList()
    }

    suspend fun getRepeatingScheduleForTransaction(transactionId: Int): RepeatingTransactionClass? = withContext(Dispatchers.IO) {
        val list = TransactionDB.queryAllRepeatingTransactions() ?: return@withContext null
        for (rep in list) {
            if (rep.transactionID == transactionId) {
                rep.hydrate()
                return@withContext rep
            }
        }
        null
    }

    suspend fun getPayeeSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val payeesSet = LinkedHashSet<String>()

        // 1. Payees from payees table
        val payeesTable = PayeeClass.allPayeesInDatabase() ?: arrayListOf()
        payeesSet.addAll(payeesTable)

        // 2. Also query distinct payees directly from transactions table (so any payee used on a transaction is included)
        try {
            val curs = Database.rawQuery(
                "SELECT DISTINCT payee FROM transactions WHERE deleted = 0 AND payee IS NOT NULL AND payee != '' ORDER BY UPPER(payee)",
                null
            )
            curs?.use {
                while (it.moveToNext()) {
                    val p = it.getString(0)
                    if (!p.isNullOrBlank()) {
                        payeesSet.add(p)
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore DB read errors
        }

        val all = payeesSet.toList()
        if (query.isBlank()) {
            all.take(20)
        } else {
            // Prioritize prefix matches first, then contains matches
            val trimmed = query.trim()
            val startsWith = all.filter { it.startsWith(trimmed, ignoreCase = true) }
            val contains = all.filter { !it.startsWith(trimmed, ignoreCase = true) && it.contains(trimmed, ignoreCase = true) }
            startsWith + contains
        }
    }

    /**
     * Queries transactions with an optional FilterClass or by account/category/search query.
     * When balanceType is Future and future projection is enabled, includes projected repeating transactions.
     */
    suspend fun queryTransactions(
        accountName: String? = null,
        categoryName: String? = null,
        searchQuery: String = "",
        onlyCleared: Boolean? = null,
        balanceType: Int = com.example.smmoney.misc.Enums.kBalanceTypeCurrent
    ): List<TransactionRegisterItem> = withContext(Dispatchers.IO) {
        val filter = com.example.smmoney.records.FilterClass()
        if (!accountName.isNullOrBlank()) {
            filter.account = accountName
        }
        if (!categoryName.isNullOrBlank()) {
            filter.category = categoryName
        }
        if (searchQuery.isNotBlank()) {
            filter.spotlight = searchQuery
        }
        if (onlyCleared != null) {
            filter.cleared = if (onlyCleared) com.example.smmoney.misc.Enums.kClearedCleared else com.example.smmoney.misc.Enums.kClearedUncleared
        }

        // Self-heal check: ensure any transaction without splits gets a split so it is never dropped by INNER JOIN
        try {
            Database.execSQL(
                "INSERT INTO splits (transactionID, amount, xrate, categoryID) " +
                "SELECT t.transactionID, t.subTotal, 1.0, '' FROM transactions t " +
                "WHERE t.deleted = 0 AND NOT EXISTS (SELECT 1 FROM splits s WHERE s.transactionID = t.transactionID)"
            )
        } catch (_: Exception) {
        }

        val rawList = TransactionDB.queryWithFilter(filter) ?: arrayListOf()

        // Future/Forecast repeating projections parity (TransactionsActivity.java lines 655-715)
        val balanceOnDate = com.example.smmoney.misc.Prefs.getLongPref(com.example.smmoney.misc.Prefs.BALANCEONDATE)
        val includeRepeating = com.example.smmoney.misc.Prefs.getBooleanPref(com.example.smmoney.misc.Prefs.PREFS_FUTURE_INCLUDE_REPEATING)

        if (balanceType == com.example.smmoney.misc.Enums.kBalanceTypeFuture && balanceOnDate > 0 && includeRepeating && !accountName.isNullOrBlank()) {
            val toDate = GregorianCalendar()
            toDate.timeInMillis = balanceOnDate

            val repeatingList = TransactionDB.queryAllRepeatingTransactions() ?: arrayListOf()
            val projectedList = ArrayList<TransactionClass>()
            for (rtc in repeatingList) {
                if (rtc.transaction != null && accountName.equals(rtc.transaction.account, ignoreCase = true)) {
                    val projected = rtc.generateProjectedTransactionsUpToDate(toDate)
                    if (projected != null) {
                        projectedList.addAll(projected)
                    }
                }
            }

            if (projectedList.isNotEmpty()) {
                // Sort chronologically ascending to compute running balances forward
                projectedList.sortWith(
                    compareBy<TransactionClass> { it.date }.thenBy { it.repeatingScheduleID }
                )

                val act = com.example.smmoney.database.AccountDB.recordFor(accountName)
                val currentLedgerBalance = act?.balanceCurrent() ?: 0.0
                val descending = !com.example.smmoney.misc.Prefs.getStringPref(com.example.smmoney.misc.Prefs.NEWESTTRANSACTIONFIRST)
                    .equals(com.example.smmoney.SMMoney.getAppContext().getString(com.example.smmoney.R.string.TRANSACTIONS_OPTIONS_ASCENDING), ignoreCase = true)

                var running = currentLedgerBalance
                if (rawList.isNotEmpty()) {
                    val latestChronologicalTx = if (descending) rawList[0] else rawList[rawList.size - 1]
                    running = latestChronologicalTx.runningBalance
                }

                for (pt in projectedList) {
                    running += pt.subTotal
                    pt.runningBalance = running
                }

                if (descending) {
                    // Newest first sits at top, sorted newest to oldest
                    projectedList.sortWith(
                        Comparator { o1, o2 ->
                            val comp = o2.date.compareTo(o1.date)
                            if (comp != 0) comp else o2.repeatingScheduleID.compareTo(o1.repeatingScheduleID)
                        }
                    )
                    rawList.addAll(0, projectedList)
                } else {
                    rawList.addAll(projectedList)
                }
            }
        }

        val splitCounts = getSplitCountsForTransactions(rawList.filter { !it.isProjectedTransaction }.map { it.transactionID })
        val repeatingSchedules = TransactionDB.queryAllRepeatingTransactionsIncludingDeleted() ?: arrayListOf()
        rawList.map { toRegisterItem(it, splitCounts[it.transactionID] ?: 1, repeatingSchedules) }
    }

    private fun getSplitCountsForTransactions(transactionIds: List<Int>): Map<Int, Int> {
        if (transactionIds.isEmpty()) return emptyMap()
        val map = mutableMapOf<Int, Int>()
        try {
            val chunks = transactionIds.chunked(500)
            for (chunk in chunks) {
                val inClause = chunk.joinToString(",")
                val sql = "SELECT transactionID, count(splitID) FROM splits WHERE transactionID IN ($inClause) GROUP BY transactionID"
                val cursor = Database.rawQuery(sql, null)
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        map[cursor.getInt(0)] = cursor.getInt(1)
                    }
                    cursor.close()
                }
            }
        } catch (_: Exception) {
        }
        return map
    }

    /**
     * Determines the next numeric check number for the given account.
     * 1. Looks up the account's configured checkNumber in the accounts table.
     * 2. Finds the maximum numeric checkNumber in existing transactions for this account (by accountID).
     * 3. Takes the max between the account's starting checkNumber and transaction check numbers, and adds 1.
     */
    suspend fun getNextCheckNumber(accountName: String?): String = withContext(Dispatchers.IO) {
        if (accountName.isNullOrBlank()) return@withContext "1"
        try {
            val accountId = com.example.smmoney.records.AccountClass.idForAccount(accountName.trim())

            // Check if the account itself has a starting check number set (e.g. In AccountsEditActivity)
            val acctRecord = com.example.smmoney.database.AccountDB.recordFor(accountName.trim())
            val acctStartingCheck = acctRecord?.checkNumber?.trim() ?: ""
            val acctStartingNum = acctStartingCheck.toLongOrNull() ?: acctStartingCheck.filter { it.isDigit() }.toLongOrNull()
            var maxCheck = if (acctStartingNum != null && acctStartingNum > 0L) acctStartingNum else 0L

            // Query checkNumber from transactions matching accountID
            val sql = if (accountId > 0) {
                "SELECT checkNumber FROM transactions WHERE deleted = 0 AND accountID = $accountId AND checkNumber != '' AND checkNumber IS NOT NULL"
            } else {
                "SELECT checkNumber FROM transactions WHERE deleted = 0 AND checkNumber != '' AND checkNumber IS NOT NULL"
            }

            val cursor = Database.rawQuery(sql, null)
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    val rawNum = cursor.getString(0)?.trim() ?: ""
                    val num = rawNum.toLongOrNull() ?: rawNum.filter { it.isDigit() }.toLongOrNull()
                    if (num != null && num > maxCheck) {
                        maxCheck = num
                    }
                }
                cursor.close()
            }
            if (maxCheck > 0) (maxCheck + 1).toString() else "1"
        } catch (_: Exception) {
            "1"
        }
    }

    suspend fun getCategoriesForPayee(payee: String): List<String> = withContext(Dispatchers.IO) {
        val allCats = CategoryClass.allCategoryNamesInDatabase() ?: emptyList()
        if (payee.isBlank()) {
            allCats
        } else {
            val associated = CategoryClass.allCategoryNamesInDatabaseForPayee(payee.trim()) ?: emptyList()
            if (associated.isNotEmpty()) {
                val combined = LinkedHashSet<String>()
                combined.addAll(associated)
                combined.addAll(allCats)
                combined.toList()
            } else {
                allCats
            }
        }
    }

    suspend fun getCategorySuggestions(query: String, payee: String = ""): List<String> = withContext(Dispatchers.IO) {
        val base = getCategoriesForPayee(payee)
        if (query.isBlank()) {
            base.take(20)
        } else {
            val trimmed = query.trim()
            val startsWith = base.filter { it.startsWith(trimmed, ignoreCase = true) }
            val contains = base.filter { !it.startsWith(trimmed, ignoreCase = true) && it.contains(trimmed, ignoreCase = true) }
            startsWith + contains
        }
    }

    suspend fun getClassesForPayee(payee: String): List<String> = withContext(Dispatchers.IO) {
        val allClasses = ClassNameClass.allClassNamesInDatabase() ?: emptyList()
        if (payee.isNotBlank()) {
            val list = ClassNameClass.allClassesInDatabaseForPayee(payee.trim()) ?: emptyList()
            if (list.isNotEmpty()) {
                val combined = LinkedHashSet<String>()
                combined.addAll(list)
                combined.addAll(allClasses)
                return@withContext combined.toList()
            }
        }
        allClasses
    }

    suspend fun getClassSuggestions(query: String, payee: String = ""): List<String> = withContext(Dispatchers.IO) {
        val base = getClassesForPayee(payee)
        if (query.isBlank()) {
            base.take(20)
        } else {
            val trimmed = query.trim()
            val startsWith = base.filter { it.startsWith(trimmed, ignoreCase = true) }
            val contains = base.filter { !it.startsWith(trimmed, ignoreCase = true) && it.contains(trimmed, ignoreCase = true) }
            startsWith + contains
        }
    }

    suspend fun getIdsForPayee(payee: String): List<String> = withContext(Dispatchers.IO) {
        val allIds = IDClass.allIDsInDatabase() ?: emptyList()
        if (payee.isNotBlank()) {
            val list = IDClass.allIDsInDatabaseForPayee(payee.trim()) ?: emptyList()
            if (list.isNotEmpty()) {
                val combined = LinkedHashSet<String>()
                combined.addAll(list)
                combined.addAll(allIds)
                return@withContext combined.toList()
            }
        }
        allIds
    }

    suspend fun getIdSuggestions(query: String, payee: String = ""): List<String> = withContext(Dispatchers.IO) {
        val base = getIdsForPayee(payee)
        if (query.isBlank()) {
            base.take(20)
        } else {
            val trimmed = query.trim()
            val startsWith = base.filter { it.startsWith(trimmed, ignoreCase = true) }
            val contains = base.filter { !it.startsWith(trimmed, ignoreCase = true) && it.contains(trimmed, ignoreCase = true) }
            startsWith + contains
        }
    }

    suspend fun deleteTransaction(transactionId: Int) = withContext(Dispatchers.IO) {
        val t = getTransactionById(transactionId) ?: return@withContext
        t.transactionDelete()
        notifyTransactionsChanged()
    }

    /**
     * Synchronizes counterpart transfer transactions when creating or modifying a transaction with transfers.
     * Ported directly from legacy TransactionEditActivity.java saveUpdateTransferFromOriginalRecord.
     */
    suspend fun saveUpdateTransfer(oldRec: TransactionClass?, modRec: TransactionClass) = withContext(Dispatchers.IO) {
        val oldRecP = oldRec ?: TransactionClass(0)

        val account = com.example.smmoney.database.AccountDB.recordFor(modRec.account)
        val currencyCode = account?.currencyCode ?: ""

        // Process old splits to update or delete previous counterpart transfer records
        var i = 0
        while (i < oldRecP.numberOfSplits) {
            val oldTransferTo = oldRecP.getTransferToAccountAtIndex(i)
            if (!oldTransferTo.isNullOrEmpty()) {
                val transferToAccount = com.example.smmoney.database.AccountDB.recordFor(oldTransferTo)
                if (transferToAccount != null) {
                    val regularTransfer = oldRecP.getCurrencyCodeAtIndex(i) == transferToAccount.currencyCode
                    val ret = com.example.smmoney.misc.TransactionTransferRetVals()
                    val amountAtIndex = if (regularTransfer) {
                        -1.0 * (oldRecP.getAmountAtIndex(i) / oldRecP.getXrateAtIndex(i))
                    } else {
                        -1.0 * oldRecP.getAmountAtIndex(i)
                    }
                    val str = if (regularTransfer) null else oldRecP.getCurrencyCodeAtIndex(i)
                    TransactionDB.transactionGetTransfer(
                        oldTransferTo,
                        oldRecP.account,
                        oldRecP.date,
                        amountAtIndex,
                        str,
                        ret
                    )

                    if (ret.transferRecID > 0) {
                        val transactionClass = TransactionClass(ret.transferRecID)
                        transactionClass.hydrate()
                        if (i >= modRec.numberOfSplits || modRec.getTransferToAccountAtIndex(i).isNullOrEmpty()) {
                            transactionClass.deleted = true
                            transactionClass.saveToDatabase()
                        } else {
                            if (!com.example.smmoney.misc.Prefs.getBooleanPref(com.example.smmoney.misc.Prefs.TRANSACTIONS_UNLINK_ID_FIELD)) {
                                transactionClass.checkNumber = modRec.checkNumber
                            }
                            transactionClass.account = modRec.getTransferToAccountAtIndex(i)
                            transactionClass.setTransferToAccountAtIndex(modRec.account, ret.transferSplitItem)
                            transactionClass.setCategoryAtIndex(modRec.getCategoryAtIndex(i), ret.transferSplitItem)
                            transactionClass.setMemoAtIndex(modRec.getMemoAtIndex(i), ret.transferSplitItem)
                            transactionClass.setClassNameAtIndex(modRec.getClassNameAtIndex(i), ret.transferSplitItem)
                            transactionClass.setCurrencyCodeAtIndex(modRec.currencyCode, ret.transferSplitItem)
                            if (modRec.numberOfSplits == 1) {
                                val xrate = xrateFromAccountToAccount(modRec.getTransferToAccountAtIndex(i), modRec.account)
                                val modTransferToAccount = com.example.smmoney.database.AccountDB.recordFor(modRec.getTransferToAccountAtIndex(i))
                                val d = if (modTransferToAccount != null && modRec.getCurrencyCodeAtIndex(i) == modTransferToAccount.currencyCode) xrate else 1.0
                                val newRate = kotlin.math.abs(modRec.getAmountAtIndex(i) / d)
                                val newAmount = -1.0 * modRec.getAmountAtIndex(i)
                                transactionClass.subTotal = newAmount
                                transactionClass.amount = newAmount
                                transactionClass.xrate = newRate
                            }
                            transactionClass.date = modRec.date
                            transactionClass.cleared = modRec.cleared
                            transactionClass.initType()
                            transactionClass.saveToDatabase()
                        }
                    } else {
                        createCounterpartTransferRecord(modRec, i, currencyCode)
                    }
                }
            }
            i++
        }

        // Process newly added transfer splits
        i = 0
        while (i < modRec.numberOfSplits) {
            val modTransferTo = modRec.getTransferToAccountAtIndex(i)
            if (!modTransferTo.isNullOrEmpty() &&
                ((i < oldRecP.numberOfSplits && oldRecP.getTransferToAccountAtIndex(i).isNullOrEmpty()) || i >= oldRecP.numberOfSplits)
            ) {
                createCounterpartTransferRecord(modRec, i, currencyCode)
            }
            i++
        }
    }

    private fun createCounterpartTransferRecord(modRecP: TransactionClass, splitIndex: Int, defaultCurrency: String) {
        val transferRecord = TransactionClass()
        transferRecord.account = modRecP.getTransferToAccountAtIndex(splitIndex)
        transferRecord.payee = modRecP.payee
        if (!com.example.smmoney.misc.Prefs.getBooleanPref(com.example.smmoney.misc.Prefs.TRANSACTIONS_UNLINK_ID_FIELD)) {
            transferRecord.checkNumber = modRecP.checkNumber
        }
        transferRecord.transferToAccount = modRecP.account
        transferRecord.category = modRecP.getCategoryAtIndex(splitIndex)
        transferRecord.className = modRecP.getClassNameAtIndex(splitIndex)
        transferRecord.memo = modRecP.getMemoAtIndex(splitIndex)

        val targetAcct = com.example.smmoney.database.AccountDB.recordFor(modRecP.getTransferToAccountAtIndex(splitIndex))
        if (targetAcct != null && modRecP.getCurrencyCodeAtIndex(splitIndex) == targetAcct.currencyCode) {
            transferRecord.currencyCode = defaultCurrency
            val revAmount = (-modRecP.getAmountAtIndex(splitIndex)) / modRecP.getXrateAtIndex(splitIndex)
            transferRecord.subTotal = revAmount
            transferRecord.amount = revAmount
            transferRecord.xrate = 1.0 / modRecP.getXrateAtIndex(splitIndex)
        } else {
            var xrate = xrateFromAccountToAccount(modRecP.account, modRecP.transferToAccount)
            val amountAtIndex = modRecP.getXrateAtIndex(splitIndex)
            val d = if (xrate == 0.0) 1.0 else xrate
            val newRate = amountAtIndex / d
            val calcAmount = ((-1.0 * modRecP.getAmountAtIndex(splitIndex)) / modRecP.getXrateAtIndex(splitIndex)) * modRecP.getXrateAtIndex(splitIndex)
            if (xrate == 0.0) xrate = 1.0
            val newAmount = calcAmount / xrate
            transferRecord.currencyCode = modRecP.getCurrencyCodeAtIndex(splitIndex)
            transferRecord.subTotal = newAmount
            transferRecord.amount = newAmount
            transferRecord.xrate = newRate
        }
        transferRecord.date = modRecP.date
        transferRecord.cleared = modRecP.cleared
        transferRecord.initType()
        transferRecord.saveToDatabase()
    }

    private fun xrateFromAccountToAccount(account1: String?, account2: String?): Double {
        if (account1.isNullOrBlank() || account2.isNullOrBlank()) return 1.0
        val a1 = com.example.smmoney.database.AccountDB.recordFor(account1)
        val a2 = com.example.smmoney.database.AccountDB.recordFor(account2)
        if (a1 == null || a2 == null) return 1.0
        return if (a2.exchangeRate != 0.0) a1.exchangeRate / a2.exchangeRate else 1.0
    }

    /**
     * Posts a projected repeating transaction instance to the ledger and advances the recurring schedule.
     */
    suspend fun postProjectedTransaction(repeatingScheduleId: Int, postDate: GregorianCalendar?) = withContext(Dispatchers.IO) {
        if (repeatingScheduleId <= 0) return@withContext
        val rtc = RepeatingTransactionClass(repeatingScheduleId)
        rtc.hydrate()
        val targetDate = postDate ?: rtc.transaction?.date ?: GregorianCalendar()
        val subTotal = rtc.transaction?.subTotal ?: 0.0
        rtc.postAndAdvanceTransaction(subTotal, targetDate)
        rtc.saveToDatabase()
        notifyTransactionsChanged()
    }

    /**
     * Skips one occurrence of a repeating transaction schedule.
     */
    suspend fun skipProjectedOccurrence(repeatingScheduleId: Int) = withContext(Dispatchers.IO) {
        if (repeatingScheduleId <= 0) return@withContext
        val rtc = RepeatingTransactionClass(repeatingScheduleId)
        rtc.hydrate()
        val baseDate = rtc.transaction?.date ?: GregorianCalendar()
        rtc.advanceTransactionDateToNextPostDateAfterDate(baseDate)
        rtc.saveToDatabase()
        notifyTransactionsChanged()
    }

    /**
     * Deletes the entire repeating transaction series.
     */
    suspend fun deleteRepeatingSeries(repeatingScheduleId: Int) = withContext(Dispatchers.IO) {
        if (repeatingScheduleId <= 0) return@withContext
        val rtc = RepeatingTransactionClass(repeatingScheduleId)
        rtc.hydrate()
        rtc.deleteFromDatabase()
        notifyTransactionsChanged()
    }

    fun toRegisterItem(
        t: TransactionClass,
        splitCount: Int = 1,
        repeatingSchedules: List<RepeatingTransactionClass>? = null
    ): TransactionRegisterItem {
        val dateCal = t.date ?: GregorianCalendar()
        val acct = com.example.smmoney.database.AccountDB.recordFor(t.account)
        val homeCurr = acct?.currencyCode ?: com.example.smmoney.misc.Prefs.getStringPref(com.example.smmoney.misc.Prefs.HOMECURRENCYCODE) ?: "USD"
        val isDepositTx = when (t.type) {
            com.example.smmoney.misc.Enums.kTransactionTypeDeposit -> true
            com.example.smmoney.misc.Enums.kTransactionTypeTransferFrom -> true
            com.example.smmoney.misc.Enums.kTransactionTypeWithdrawal -> false
            com.example.smmoney.misc.Enums.kTransactionTypeTransferTo -> false
            else -> t.subTotal > 0
        }

        val repeatingMatched = t.repeatingScheduleID > 0 || t.isRepeatingTransaction || isRepeatingOccurrence(t, repeatingSchedules)

        return TransactionRegisterItem(
            transactionId = t.transactionID,
            date = dateCal,
            formattedDate = dateFormatter.format(dateCal.time),
            formattedTime = timeFormatter.format(dateCal.time),
            payee = t.payee ?: "",
            category = t.category ?: "",
            memo = t.memo ?: "",
            className = t.className ?: "",
            checkNumber = t.checkNumber ?: "",
            amount = t.amount,
            subTotal = t.subTotal,
            currencyCode = t.currencyCode ?: homeCurr,
            exchangeRate = t.xrate,
            isCleared = t.cleared,
            isSplit = splitCount > 1,
            isTransfer = t.isTransfer,
            isDeposit = isDepositTx,
            transferToAccount = t.transferToAccount,
            isRepeating = repeatingMatched,
            runningBalance = t.runningBalance,
            accountCurrency = homeCurr,
            isProjected = t.isProjectedTransaction,
            canPostNow = t.canPostNow,
            repeatingScheduleId = t.repeatingScheduleID
        )
    }

    /**
     * Determines whether a posted transaction in the register derives from an active or historical repeating schedule.
     * Ported directly from legacy TransactionRecyclerViewAdapter.isRepeatingInstance and RepeatingTransactionClass.matchesHistoricalOccurrence.
     */
    private fun isRepeatingOccurrence(trans: TransactionClass, repeatingSchedules: List<RepeatingTransactionClass>?): Boolean {
        if (repeatingSchedules.isNullOrEmpty() || trans.date == null) return false
        for (rt in repeatingSchedules) {
            val template = rt.transaction ?: continue

            // 1. Direct match (Regular transactions and originating side of transfers)
            val directMatch = !template.account.isNullOrBlank() && template.account.equals(trans.account, ignoreCase = true) &&
                !template.payee.isNullOrBlank() && template.payee.equals(trans.payee, ignoreCase = true) &&
                kotlin.math.abs(template.subTotal - trans.subTotal) < 0.001

            // 2. Transfer counterpart match (Destination side of a repeating transfer)
            var transferMatch = false
            if (!directMatch && (trans.isTransfer || template.isTransfer)) {
                val transAccount = trans.account
                val transTransferTo = trans.transferToAccount
                val tmplAccount = template.account
                val tmplTransferTo = template.transferToAccount

                if (!transAccount.isNullOrBlank() && transAccount.equals(tmplTransferTo, ignoreCase = true) &&
                    !transTransferTo.isNullOrBlank() && transTransferTo.equals(tmplAccount, ignoreCase = true)
                ) {
                    if (kotlin.math.abs(kotlin.math.abs(template.subTotal) - kotlin.math.abs(trans.subTotal)) < 0.001 ||
                        kotlin.math.abs(template.subTotal + trans.subTotal) < 0.001
                    ) {
                        transferMatch = true
                    }
                }
            }

            if ((directMatch || transferMatch) && rt.matchesHistoricalOccurrence(trans.date)) {
                return true
            }
        }
        return false
    }
}
