package com.example.smmoney.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteQueryBuilder;
import android.util.Log;

import com.example.smmoney.R;
import com.example.smmoney.SMMoney;
import com.example.smmoney.misc.CalExt;
import com.example.smmoney.misc.CurrencyExt;
import com.example.smmoney.misc.Enums;
import com.example.smmoney.misc.Prefs;
import com.example.smmoney.misc.TransactionTransferRetVals;
import com.example.smmoney.records.AccountClass;
import com.example.smmoney.records.FilterClass;
import com.example.smmoney.records.RepeatingTransactionClass;
import com.example.smmoney.records.SplitsClass;
import com.example.smmoney.records.TransactionClass;
import com.example.smmoney.views.repeating.RepeatingActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;

public class TransactionDB {
    private static String match_ofxAmountDate_statement = null;
    private static String match_ofxCheck_statement = null;
    private static String match_ofxid_statement = null;
    private static String select_matching_statement = null;

    public static String[] transactionSortTypes() {
        return new String[]{
                SMMoney.getAppContext().getString(R.string.GENERAL_DATE),
                SMMoney.getAppContext().getString(R.string.GENERAL_AMOUNT),
                SMMoney.getAppContext().getString(R.string.GENERAL_PAYEE),
                SMMoney.getAppContext().getString(R.string.GENERAL_CLASS),
                SMMoney.getAppContext().getString(R.string.GENERAL_CATEGORY),
                SMMoney.getAppContext().getString(R.string.GENERAL_NOTE),
                SMMoney.getAppContext().getString(R.string.GENERAL_ID),
                SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED),
                SMMoney.getAppContext().getString(R.string.TRANSACTION_SORTDATEAMOUNT)};
    }

    public static int transactionSortTypeFromString(String aType) {
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_DATE))) {
            return Enums.kTransactionsSortTypeDate /*0*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_AMOUNT))) {
            return Enums.kTransactionsSortTypeAmount /*1*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_PAYEE))) {
            return Enums.kTransactionsSortTypePayee /*2*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_CLASS))) {
            return Enums.kTransactionsSortTypeClass /*3*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_CATEGORY))) {
            return Enums.kTransactionsSortTypeCategory /*4*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_NOTE))) {
            return Enums.kTransactionsSortTypeMemo /*5*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_ID))) {
            return Enums.kTransactionsSortTypeID /*6*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED))) {
            return Enums.kTransactionsSortTypeCleared /*7*/;
        }
        if (aType.equals(SMMoney.getAppContext().getString(R.string.TRANSACTION_SORTDATEAMOUNT))) {
            return Enums.kTransactionsSortTypeDateAmount /*8*/;
        }
        return Enums.kTransactionsSortTypeDate /*0*/;
    }

    private static String queryWithFilterOrderByClause() {
        String orderString;
        String sortFieldString;
        if (Prefs.getStringPref(Prefs.NEWESTTRANSACTIONFIRST).equals(SMMoney.getAppContext().getString(R.string.TRANSACTIONS_OPTIONS_DESCENDING))) {
            orderString = "DESC";
        } else {
            orderString = "ASC";
        }
        switch (transactionSortTypeFromString(Prefs.getStringPref(Prefs.TRANSACTIONS_SORTON))) {
            case Enums.kTransactionsSortTypeAmount /*1*/:
                sortFieldString = "t.subtotal";
                break;
            case Enums.kTransactionsSortTypePayee /*2*/:
                sortFieldString = "UPPER(t.payee)";
                break;
            case Enums.kTransactionsSortTypeClass /*3*/:
                sortFieldString = "UPPER(s.classID)";
                break;
            case Enums.kTransactionsSortTypeCategory /*4*/:
                sortFieldString = "UPPER(s.categoryID)";
                break;
            case Enums.kTransactionsSortTypeMemo /*5*/:
                sortFieldString = "UPPER(s.memo)";
                break;
            case Enums.kTransactionsSortTypeID /*6*/:
                sortFieldString = "UPPER(t.checkNumber)";
                break;
            case Enums.kTransactionsSortTypeCleared /*7*/:
                sortFieldString = "t.cleared";
                break;
            case Enums.kTransactionsSortTypeDateAmount /*8*/:
                return "(t.date + " + timeOffsetForCurrentTimezone() + ")/86400 " + orderString + ", t.subTotal DESC, t.timestamp " + orderString + ", t.transactionID " + orderString;
            default:
                return "t.date " + orderString + ", t.timestamp " + orderString + ", t.transactionID " + orderString;
        }
        return sortFieldString + " " + orderString + ", t.date " + orderString + ", t.timestamp " + orderString + ", t.transactionID " + orderString;
    }

    private static long timeOffsetForCurrentTimezone() {
        return TimeZone.getDefault().getOffset(0) / 1000;
    }

    @SuppressWarnings("SizeReplaceableByIsEmpty") // Android's StringBuilder doesn't have isEmpty() so cannot replace sb.length() > 0 with sb.isEmpty()
    private static String getInClauseForAccounts(String accounts) {
        if (accounts == null || accounts.isEmpty()) return "";
        if (!accounts.contains(";")) return " t.accountID=" + AccountClass.idForAccount(accounts);
        
        String[] names = accounts.split(";");
        StringBuilder sb = new StringBuilder();
        for (String name : names) {
            int id = AccountClass.idForAccount(name);
            if (id != 0) {
                if (sb.length() > 0) sb.append(",");
                sb.append(id);
            }
        }
        return sb.length() > 0 ? " t.accountID IN (" + sb + ")" : "";
    }

    @SuppressWarnings("SizeReplaceableByIsEmpty") // Android's StringBuilder doesn't have isEmpty() so cannot replace sb.length() > 0 with sb.isEmpty()
    private static String getInClause(String field, String values, String unfiledLabel) {
        if (values == null || values.isEmpty()) return "";
        String[] parts = values.split(";");
        StringBuilder sb = new StringBuilder();
        boolean hasUnfiled = false;
        for (String part : parts) {
            if (Objects.equals(part, unfiledLabel)) {
                hasUnfiled = true;
                continue;
            }
            if (sb.length() > 0) sb.append(",");
            sb.append(Database.SQLFormat(part));
        }
        
        String inClause = "";
        if (sb.length() > 0) {
            inClause = field + " IN (" + sb + ")";
        }
        
        if (hasUnfiled) {
            String unfiledCondition = "(" + field + " = '' OR " + field + " IS NULL)";
            if (!inClause.isEmpty()) {
                return "(" + inClause + " OR " + unfiledCondition + ")";
            } else {
                return unfiledCondition;
            }
        }
        return inClause;
    }

    private static String queryWithFilterWhereClause(FilterClass filter) {
        String where = "deleted=0";
        int type = filter.getType();
        if (type == Enums.kTransactionTypeRepeating /*5*/) {
            where = where.concat(" AND t.type = " + type);
        } else if (type == Enums.kTransactionTypeAll /*4*/) {
            where = where.concat(" AND t.type <> 5");
        } else if (type == Enums.kTransactionTypeTransferFrom /*3*/ || type == Enums.kTransactionTypeTransferTo /*2*/) {
            where = where.concat(" AND t.type >= 2 AND t.type <= 3");
        } else {
            where = where.concat(" AND t.type = " + type);
        }
        if (!filter.allAccounts()) {
            String inClause = getInClauseForAccounts(filter.getAccount());
            if (!inClause.isEmpty()) {
                where = where.concat(" AND " + inClause);
            }
        } else if (Enums.kViewAccountsTotalWorth/*2*/ == Prefs.getIntPref(Prefs.VIEWACCOUNTS)) {
            where = where.concat(" AND t.accountID IN (SELECT accountID FROM accounts WHERE deleted=0 AND totalWorth=1)");
        } else if (Enums.kViewAccountsNonZero/*1*/ == Prefs.getIntPref(Prefs.VIEWACCOUNTS)) {
            where = where.concat(" AND t.accountID IN (SELECT accountID FROM transactions WHERE deleted=0 AND type<>5 GROUP BY accountID HAVING (sum(subTotal) < -0.005) OR (sum(subTotal) > 0.005))");
        }
        if (!(filter.getDate() == null || filter.getDate().isEmpty() || filter.getDate().equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL)))) {
            if (filter.getDate().equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_RECENTLYCHANGED))) {
                filter.allAccounts();
            } else if (filter.getDate().equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_MODIFIEDTODAY))) {
                where = where.concat(" AND (t.timestamp >= " + (CalExt.beginningOfToday().getTimeInMillis() / 1000) + " AND t.timestamp <= " + (CalExt.endOfToday().getTimeInMillis() / 1000) + ")");
            } else {
                long fromDate;
                long toDate;
                if (filter.getDate().equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM))) {
                    if (filter.getDateFrom() != null) {
                        fromDate = CalExt.beginningOfDay(filter.getDateFrom()).getTimeInMillis() / 1000;
                    } else {
                        fromDate = CalExt.distantPast().getTimeInMillis() / 1000;
                    }
                    if (filter.getDateTo() != null) {
                        toDate = CalExt.endOfDay(filter.getDateTo()).getTimeInMillis() / 1000;
                    } else {
                        toDate = CalExt.distantFuture().getTimeInMillis() / 1000;
                    }
                } else {
                    fromDate = FilterClass.convertFilterDateIsFromDate(filter.getDate(), true);
                    toDate = FilterClass.convertFilterDateIsFromDate(filter.getDate(), false);
                }
                where = where + " AND t.date>=" + fromDate + " AND t.date<=" + toDate;
            }
        }
        if (!filter.getPayee().isEmpty()) {
            String inClause = getInClause("t.payee", filter.getPayee(), null);
            if (!inClause.isEmpty()) {
                where = where.concat(" AND " + inClause);
            }
        }
        if (!filter.getCheckNumber().isEmpty()) {
            where = where.concat(" AND t.checkNumber LIKE " + Database.SQLFormat(filter.getCheckNumber()));
        }
        if (filter.getCleared() == Enums.kClearedCleared /*1*/) {
            where = where.concat(" AND t.cleared = 1");
        } else if (filter.getCleared() == Enums.kClearedUncleared /*0*/) {
            where = where.concat(" AND t.cleared = 0");
        }
        if (!filter.getCategory().isEmpty() && !filter.getCategory().equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES))) {
            String category = filter.getCategory();
            if (category.contains("%")) {
                where = where.concat(" AND s.categoryID LIKE " + Database.SQLFormat(category));
            } else {
                String inClause = getInClause("s.categoryID", category, SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED));
                if (!inClause.isEmpty()) {
                    where = where.concat(" AND " + inClause);
                }
            }
        }
        if (filter.getClassName().isEmpty() || filter.getClassName().equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES))) {
            return where;
        }
        String inClause = getInClause("s.classID", filter.getClassName(), SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED));
        if (!inClause.isEmpty()) {
            where = where.concat(" AND " + inClause);
        }
        return where;
    }

    private static String queryWithFilterSpotlightClause(String spotlight) {
        if (spotlight == null || spotlight.isEmpty()) {
            return "1";
        }
        if (spotlight.startsWith("<")) {
            return "s.amount < " + CurrencyExt.amountFromString(spotlight.replace("<", ""));
        }
        if (spotlight.startsWith("=")) {
            return "s.amount = " + CurrencyExt.amountFromString(spotlight.replace("=", ""));
        }
        if (spotlight.startsWith(">")) {
            return "s.amount > " + CurrencyExt.amountFromString(spotlight.replace(">", ""));
        }
        if (spotlight.contains("...")) {
            int index = spotlight.indexOf("...");
            String fromStr = spotlight.substring(0, index).trim();
            String toStr = spotlight.substring(index + 3).trim();

            boolean hasNegative = fromStr.startsWith("-") || toStr.startsWith("-");
            boolean hasExplicitPositive = fromStr.startsWith("+") || toStr.startsWith("+");

            double from = CurrencyExt.amountFromString(fromStr);
            double to = CurrencyExt.amountFromString(toStr);

            double min = Math.min(from, to);
            double max = Math.max(from, to);

            if (hasNegative && !hasExplicitPositive && max <= 0.0d) {
                // Explicit negative range (e.g. -20...-100 or -100...-20) -> withdrawals only
                return "s.amount >= " + min + " AND s.amount <= " + max;
            } else if (hasExplicitPositive && !hasNegative && min >= 0.0d) {
                // Explicit positive range (e.g. +20...+100 or +100...+20) -> deposits only
                return "s.amount >= " + min + " AND s.amount <= " + max;
            } else if (!hasNegative && !hasExplicitPositive && min >= 0.0d) {
                // Unsigned range (e.g. 20...100 or 100...20) -> match both deposits and withdrawals in range
                return "((s.amount >= " + min + " AND s.amount <= " + max + ") OR (s.amount >= " + (-max) + " AND s.amount <= " + (-min) + "))";
            } else {
                // Cross-zero range (e.g. -20...100)
                return "s.amount >= " + min + " AND s.amount <= " + max;
            }
        }

        String amountWhere = getSingleAmountWhereClause(spotlight);

        return "t.checkNumber LIKE " + Database.SQLFormat("%" + spotlight + "%") + " OR " + "t.payee LIKE " + Database.SQLFormat("%" + spotlight + "%") + " OR " + "s.memo LIKE " + Database.SQLFormat("%" + spotlight + "%") + " OR " + "s.categoryID LIKE " + Database.SQLFormat("%" + spotlight + "%") + " OR " + "s.classID LIKE " + Database.SQLFormat("%" + spotlight + "%") + " OR " + "s.currencyCode LIKE " + Database.SQLFormat("%" + spotlight + "%") + " " + amountWhere;
    }

    private static String getSingleAmountWhereClause(String spotlight) {
        String trimmed = spotlight.trim();
        double aNum = CurrencyExt.amountFromString(trimmed);
        String amountWhere = "";
        if (trimmed.startsWith("-") && aNum < 0.0d) {
            // Explicit negative single amount (e.g. -50) -> withdrawal only
            amountWhere = "OR s.amount = " + aNum;
        } else if (trimmed.startsWith("+") && aNum > 0.0d) {
            // Explicit positive single amount (e.g. +50) -> deposit only
            amountWhere = "OR s.amount = " + aNum;
        } else if (aNum > 0.0d) {
            // Unsigned single amount (e.g. 50) -> match both deposit (+50) and withdrawal (-50)
            amountWhere = "OR s.amount = " + aNum + " OR s.amount = " + (-1.0d * aNum);
        }
        return amountWhere;
    }

    public static ArrayList<TransactionClass> queryWithFilter(FilterClass filter) {
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"t.transactionID", "t.subTotal"};
        double runningBalance = 0.0d;
        ArrayList<TransactionClass> list = new ArrayList<>();
        qb.setDistinct(true);
        qb.setTables("transactions t INNER JOIN splits s ON t.transactionID=s.transactionID");
        String where = queryWithFilterWhereClause(filter) + " AND (" + queryWithFilterSpotlightClause(filter.getSpotlight()) + ")";
        Cursor curs = Database.query(qb, projection, where, null, null, null, queryWithFilterOrderByClause());
        if (curs.getCount() == 0) {
            curs.close();
        } else {
            boolean descending = Prefs.getStringPref(Prefs.NEWESTTRANSACTIONFIRST).equals(SMMoney.getAppContext().getString(R.string.TRANSACTIONS_OPTIONS_DESCENDING));
            // When descending is requested:
            // SQLite returns the rows in the exact DESC order specified by queryWithFilterOrderByClause().
            // We iterate from top (newest) to bottom (oldest).
            // But running balance accumulates chronologically (from oldest to newest).
            // So:
            // 1. If ASC (oldest first): we read curs from start to end, accumulating runningBalance += amount, and list.add(transaction).
            // 2. If DESC (newest first): we read curs from start to end, which is in exact DESC order.
            //    To compute runningBalance accurately from the earliest record, we first collect all transactions,
            //    compute running balance from earliest to latest, then present in the cursor's order.
            ArrayList<TransactionClass> orderedTransactions = new ArrayList<>(curs.getCount());
            while (curs.moveToNext()) {
                int transactionID = curs.getInt(0);
                double amount = curs.getDouble(1);
                TransactionClass transaction = new TransactionClass(transactionID);
                transaction.setSubTotal(amount);
                transaction.dirty = false;
                orderedTransactions.add(transaction);
            }
            curs.close();

            if (descending) {
                // orderedTransactions is [newest, ..., oldest].
                // Accumulate running balance from oldest (end of list) to newest (start of list).
                for (int i = orderedTransactions.size() - 1; i >= 0; i--) {
                    TransactionClass tx = orderedTransactions.get(i);
                    runningBalance += tx.getSubTotal();
                    tx.runningBalance = runningBalance;
                }
                list.addAll(orderedTransactions);
            } else {
                // orderedTransactions is [oldest, ..., newest].
                for (int i = 0; i < orderedTransactions.size(); i++) {
                    TransactionClass tx = orderedTransactions.get(i);
                    runningBalance += tx.getSubTotal();
                    tx.runningBalance = runningBalance;
                }
                list.addAll(orderedTransactions);
            }
        }
        return list;
    }

    public static TransactionClass[] queryWithFilterToCArray(FilterClass filter) {
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"t.transactionID", "t.subTotal"};
        double runningBalance = 0.0d;
        qb.setDistinct(true);
        qb.setTables("transactions t INNER JOIN splits s ON t.transactionID=s.transactionID");
        String where = queryWithFilterWhereClause(filter) + " AND (" + queryWithFilterSpotlightClause(filter.getSpotlight()) + ")";
        Cursor curs = Database.query(qb, projection, where, null, null, null, queryWithFilterOrderByClause());
        int cursCount = curs.getCount();
        if (cursCount == 0) {
            curs.close();
            return null;
        }
        TransactionClass[] list = new TransactionClass[cursCount];
        int i = 0;
        while (curs.moveToNext()) {
            int transactionID = curs.getInt(0);
            double amount = curs.getDouble(1);
            TransactionClass transaction = new TransactionClass(transactionID);
            transaction.setSubTotal(amount);
            transaction.runningBalance = runningBalance + amount;
            runningBalance += amount;
            transaction.dirty = false;
            int i2 = i + 1;
            list[i] = transaction;
            i = i2;
        }
        curs.close();
        return list;
    }

    public static ArrayList<TransactionClass> queryWithFilterOrderByAccount(FilterClass filter) {
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"t.transactionID", "t.subTotal"};
        double runningBalance = 0.0d;
        ArrayList<TransactionClass> list = new ArrayList<>();
        qb.setDistinct(true);
        qb.setTables("transactions t INNER JOIN splits s ON t.transactionID=s.transactionID");
        String where = queryWithFilterWhereClause(filter) + " AND (" + queryWithFilterSpotlightClause(filter.getSpotlight()) + ")";
        Cursor curs = Database.query(qb, projection, where, null, null, null, "t.accountID ASC");
        if (curs.getCount() == 0) {
            curs.close();
        } else {
            boolean descending = Prefs.getStringPref(Prefs.NEWESTTRANSACTIONFIRST).equals(SMMoney.getAppContext().getString(R.string.TRANSACTIONS_OPTIONS_DESCENDING));
            if (descending) {
                curs.moveToLast();
            } else {
                curs.moveToFirst();
            }
            while (true) {
                int transactionID = curs.getInt(0);
                double amount = curs.getDouble(1);
                TransactionClass transaction = new TransactionClass(transactionID);
                transaction.setSubTotal(amount);
                transaction.runningBalance = runningBalance + amount;
                runningBalance += amount;
                transaction.dirty = false;
                if (descending) {
                    list.add(0, transaction);
                } else {
                    list.add(transaction);
                }
                if (descending) {
                    if (!curs.moveToPrevious()) {
                        break;
                    }
                } else if (!curs.moveToNext()) {
                    break;
                }
            }
            curs.close();
        }
        return list;
    }

    public static boolean splitIDExistsWithinFilter(int splitID, FilterClass filter) {
        int transactionID = 0;
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"t.transactionID", "s.splitID"};
        qb.setTables("transactions t INNER JOIN splits s ON t.transactionID=s.transactionID");
        Cursor curs = Database.query(qb, projection, "s.splitID=" + splitID + " AND " + queryWithFilterWhereClause(filter) + " AND (" + queryWithFilterSpotlightClause(filter.getSpotlight()) + ")", null, null, null, null);
        while (curs.moveToNext()) {
            transactionID = curs.getInt(0);
        }
        curs.close();
        return transactionID != 0;
    }

    public static double balanceWithFilter(FilterClass filter) {
        double amount = 0.0d;
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        qb.setDistinct(true);
        String[] projection = new String[1];
        projection[0] = "sum(s.amount " + (filter.allAccounts() ? "/ (SELECT CASE WHEN exchangeRate >0 THEN exchangeRate ELSE 1.0 END FROM accounts WHERE accountID = t.accountID )" : "") + ")";
        qb.setTables("transactions t INNER JOIN splits s ON t.transactionID=s.transactionID");
        Cursor curs = Database.query(qb, projection, queryWithFilterWhereClause(filter) + " AND (" + queryWithFilterSpotlightClause(filter.getSpotlight()) + ")", null, null, null, null);
        if (curs.getCount() > 0) {
            curs.moveToFirst();
            amount = curs.getDouble(0);
        }
        curs.close();
        return amount;
    }

    public static double cashFlowBalanceWith(int type, GregorianCalendar fromDate, GregorianCalendar toDate, Set<Integer> filteredAccountIds) {
        double amount = 0.0d;
        
        String accountsWhere;
        if (filteredAccountIds != null) {
            StringBuilder idList = new StringBuilder();
            boolean first = true;
            for (Integer id : filteredAccountIds) {
                if (!first) idList.append(",");
                idList.append(id);
                first = false;
            }
            // Include only filtered accounts, but explicitly exclude ANY transfer to another active account in the DB
            accountsWhere = " AND t.accountID IN (" + idList + ") AND (NOT s.transferToAccountID IN (SELECT accountID FROM accounts WHERE deleted=0))";
        } else {
            int viewAccountType = Prefs.getIntPref(Prefs.VIEWACCOUNTS);
            accountsWhere = getAccountsWhere(viewAccountType);
        }
        
        StringBuilder append = new StringBuilder("SELECT  sum(s.amount / (SELECT CASE WHEN exchangeRate >0 THEN exchangeRate ELSE 1.0 END FROM accounts WHERE accountID = t.accountID )) FROM transactions t INNER JOIN splits s ON t.transactionID=s.transactionID WHERE deleted=0 AND type<>5 AND ").append(type == 0 ? -1.0d : 1.0d).append(" * s.amount > 0 AND t.date>=");
        if (fromDate == null) {
            fromDate = CalExt.distantPast();
        }
        append = append.append(CalExt.beginningOfDay(fromDate).getTimeInMillis() / 1000).append(" AND t.date<=");
        if (toDate == null) {
            toDate = CalExt.distantFuture();
        }
        // Use endOfDay(toDate) instead of beginningOfDay(toDate) to ensure transactions on the last day are included!
        Cursor curs = Database.rawQuery(append.append(CalExt.endOfDay(toDate).getTimeInMillis() / 1000).append(" ").append(accountsWhere).toString(), null);
        if (curs.getCount() > 0) {
            curs.moveToFirst();
            amount = curs.getDouble(0);
        }
        curs.close();
        return amount;
    }

    private static String getAccountsWhere(int viewAccountType) {
        String accountsWhere = "";
        if (Enums.kViewAccountsTotalWorth/*2*/ == viewAccountType) {
            accountsWhere = " AND t.accountID IN (SELECT accountID FROM accounts WHERE deleted=0 AND totalWorth=1)  AND (NOT s.transferToAccountID IN (SELECT accountID FROM accounts WHERE deleted=0 AND totalWorth=1))";
        } else if (Enums.kViewAccountsNonZero/*1*/ == viewAccountType) {
            accountsWhere = " AND t.accountID IN (SELECT accountID FROM transactions WHERE deleted=0 AND type<>5 GROUP BY accountID HAVING (sum(subTotal) < -0.005) OR (sum(subTotal) > 0.005))";
        }
        return accountsWhere;
    }

    public static void rollupTransactionsInFilter(ArrayList<TransactionClass> transactions, FilterClass filter) {
        Hashtable<String, Hashtable<String, Hashtable<String, Double>>> accountListings = new Hashtable<>();
        GregorianCalendar lastDate = null;
        Iterator<TransactionClass> it = transactions.iterator();
        while (it.hasNext()) {
            TransactionClass transaction = it.next();
            Hashtable<String, Hashtable<String, Double>> accountRollup = accountListings.get(transaction.getAccount());
            if (accountRollup == null) {
                accountListings.put(transaction.getAccount(), new Hashtable<>());
                accountRollup = accountListings.get(transaction.getAccount());
            }
            for (SplitsClass splitsClass : transaction.getSplits()) {
                Double amount;
                if (splitsClass.getCategory() == null) {
                    continue;
                }
                Hashtable<String, Double> categoryRollup = accountRollup != null ? accountRollup.get(splitsClass.getCategory()) : null;
                if (categoryRollup == null) {
                    categoryRollup = new Hashtable<>();
                    if (accountRollup != null) {
                        accountRollup.put(splitsClass.getCategory(), categoryRollup);
                    }
                }
                if (transaction.getCleared()) {
                    amount = categoryRollup.get("cleared");
                    if (amount == null) {
                        amount = 0.0d;
                    }
                    categoryRollup.put("cleared", amount + splitsClass.getAmount());
                } else {
                    amount = categoryRollup.get("uncleared");
                    if (amount == null) {
                        amount = 0.0d;
                    }
                    categoryRollup.put("uncleared", amount + splitsClass.getAmount());
                }
            }
            lastDate = transaction.getDate();
        }
        it = transactions.iterator();
        while (it.hasNext()) {
            TransactionClass transaction = it.next();
            disconnectionTransfersForTransaction(transaction);
            transaction.deleteFromDatabase();
        }
        if (lastDate != null && lastDate.getTimeInMillis() > System.currentTimeMillis()) {
            lastDate = new GregorianCalendar();
        }
        Enumeration<String> e = accountListings.keys();
        while (e.hasMoreElements()) {
            String accountNameKey = e.nextElement();
            Hashtable<String, Hashtable<String, Double>> accountRollup = accountListings.get(accountNameKey);
            if (accountRollup == null) {
                continue;
            }
            AccountClass accountRecord = AccountDB.recordFor(accountNameKey);
            String accountCurrencyCode = accountRecord != null ? accountRecord.getCurrencyCode() : null;
            TransactionClass transaction = new TransactionClass();
            transaction.setAccount(accountNameKey);
            transaction.setDate(lastDate);
            if (filter.getPayee() == null || filter.getPayee().isEmpty()) {
                transaction.setPayee(SMMoney.getAppContext().getString(R.string.TOOLS_ROLLUP));
            } else {
                transaction.setPayee(filter.getPayee());
            }
            transaction.setCleared(false);
            TransactionClass clearedTransaction = new TransactionClass();
            clearedTransaction.setAccount(accountNameKey);
            clearedTransaction.setDate(lastDate);
            if (filter.getPayee() == null || filter.getPayee().isEmpty()) {
                clearedTransaction.setPayee(SMMoney.getAppContext().getString(R.string.TOOLS_ROLLUP));
            } else {
                clearedTransaction.setPayee(filter.getPayee());
            }
            clearedTransaction.setCleared(true);
            Enumeration<String> en = accountRollup.keys();
            while (en.hasMoreElements()) {
                String categoryKey = en.nextElement();
                Hashtable<String, Double> categoryRollup = accountRollup.get(categoryKey);
                if (categoryRollup == null) {
                    continue;
                }
                Double amount = categoryRollup.get("uncleared");
                if (!(amount == null || amount == 0.0d)) {
                    SplitsClass split = new SplitsClass();
                    split.hydrated = true;
                    split.setCategory(categoryKey);
                    split.setAmount(amount);
                    split.setCurrencyCode(accountCurrencyCode);
                    transaction.getSplits().add(split);
                    transaction.setSubTotal(transaction.getSubTotal() + split.getAmount());
                }
                amount = categoryRollup.get("cleared");
                if (!(amount == null || amount == 0.0d)) {
                    SplitsClass split = new SplitsClass();
                    split.hydrated = true;
                    split.setCategory(categoryKey);
                    split.setAmount(amount);
                    split.setCurrencyCode(accountCurrencyCode);
                    clearedTransaction.getSplits().add(split);
                    clearedTransaction.setSubTotal(clearedTransaction.getSubTotal() + split.getAmount());
                }
            }
            if (transaction.getNumberOfSplits() > 1 || transaction.getSubTotal() != 0.0d) {
                transaction.getSplits().remove(0);
                transaction.setMemo(SMMoney.getAppContext().getString(R.string.TOOLS_ROLLUP_NOTE));
                transaction.initType();
                transaction.saveToDatabase();
            }
            if (clearedTransaction.getNumberOfSplits() > 1 || clearedTransaction.getSubTotal() != 0.0d) {
                clearedTransaction.getSplits().remove(0);
                clearedTransaction.setMemo(SMMoney.getAppContext().getString(R.string.TOOLS_ROLLUP_NOTE));
                clearedTransaction.initType();
                clearedTransaction.saveToDatabase();
            }
        }
    }

    private static void disconnectionTransfersForTransaction(TransactionClass transaction) {
        for (SplitsClass split : transaction.getSplits()) {
            if (split.getTransferToAccount() != null && !split.getTransferToAccount().isEmpty()) {
                AccountClass transferToAccountRecord = AccountDB.recordFor(split.getTransferToAccount());
                if (transferToAccountRecord == null) {
                    split.setCategory(split.getTransferToAccount());
                    split.setTransferToAccount("");
                } else {
                    double amount;
                    String str;
                    boolean regularTransfer = Objects.equals(split.getCurrencyCode(), transferToAccountRecord.getCurrencyCode());
                    TransactionTransferRetVals ret = new TransactionTransferRetVals();
                    String transferToAccount = split.getTransferToAccount();
                    String account = transaction.getAccount();
                    GregorianCalendar date = transaction.getDate();
                    if (regularTransfer) {
                        amount = (-1.0d * split.getAmount()) / split.getXrate();
                    } else {
                        amount = -1.0d * split.getAmount();
                    }
                    if (regularTransfer) {
                        str = null;
                    } else {
                        str = split.getCurrencyCode();
                    }
                    transactionGetTransfer(transferToAccount, account, date, amount, str, ret);
                    int transferRecID = ret.transferRecID;
                    int transferSplitItem = ret.transferSplitItem;
                    if (transferRecID != 0) {
                        disconnectTransferRecord(transferRecID, transferSplitItem);
                    }
                }
            }
        }
    }

    private static void disconnectTransferRecord(int transferRecID, int transferSplitItem) {
        TransactionClass transferRec = new TransactionClass(transferRecID);
        if (transferRec.getPayee() == null || transferRec.getPayee().isEmpty()) {
            transferRec.setPayee(transferRec.getTransferToAccountAtIndex(transferSplitItem));
        } else if (transferRec.getCategoryAtIndex(transferSplitItem) == null || transferRec.getCategoryAtIndex(transferSplitItem).isEmpty()) {
            transferRec.setCategoryAtIndex(transferRec.getTransferToAccountAtIndex(transferSplitItem), transferSplitItem);
        }
        transferRec.setTransferToAccountAtIndex(null, transferSplitItem);
        transferRec.initType();
        transferRec.saveToDatabase();
    }

    public static void transactionGetTransfer(String transToAccount, String transFromAccount, GregorianCalendar transDate, double transAmount, String tToCurrencyCode, TransactionTransferRetVals ret) {
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"transactionID"};
        ret.transferRecID = 0;
        ret.transferSplitItem = 0;
        if (transToAccount != null && !transToAccount.isEmpty()) {
            int transToAccountID = AccountDB.uniqueID(transToAccount);
            qb.setDistinct(true);
            qb.setTables(Database.TRANSACTIONS_TABLE_NAME);
            Cursor curs = Database.query(qb, projection, "deleted=0 AND accountID=" + transToAccountID + " AND date=" + (transDate.getTimeInMillis() / 1000) + " AND type<>" + 5, null, null, null, null);
            if (curs.getCount() == 0) {
                curs.close();
                return;
            }
            curs.moveToPosition(-1);
            while (curs.moveToNext()) {
                int transactionID = curs.getInt(0);
                int splitIndex = 0;
                for (SplitsClass split : new TransactionClass(transactionID).getSplits()) {
                    double diff = transAmount - split.getAmount();
                    if (CurrencyExt.amountAsCurrency(transAmount).equals(CurrencyExt.amountAsCurrency(split.getAmount()))) {
                        diff = 0.0d;
                    }
                    if (diff < -9.0E-6d || diff > 1.0E-6d) {
                        if (tToCurrencyCode != null) {
                            if (!tToCurrencyCode.equals(split.getCurrencyCode())) {
                                continue;
                            }
                        } else {
                            continue;
                        }
                        splitIndex++;
                    }
                    if (transFromAccount.compareToIgnoreCase(split.getTransferToAccount() == null ? "" : split.getTransferToAccount()) == 0) {
                        ret.transferRecID = transactionID;
                        ret.transferSplitItem = splitIndex;
                        curs.close();
                        return;
                    }
                    splitIndex++;
                }
            }
            curs.close();
        }
    }

    public static int getRepeatingTransactionFor(TransactionClass aTransaction) {                              // the transaction for which we want to get the repeating transaction
        int i = 0;                                                                                                      // the return value. It should be the ID of the repeating transaction that matches the passed on transaction
        if (aTransaction.getAccount() == null || aTransaction.getAccount().isEmpty()) {                             //check if the passed in transaction has a null/empty account ID. If so, it doesn't 'exist'
            return 0;                                                                                                   // there will be no repeating tranaction is the account ID is null/empty so return 0
        }
        int accountID = AccountDB.uniqueID(aTransaction.getAccount());                                                  //set accountID to the accountID of the passed in transaction
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        qb.setTables("transactions t INNER JOIN repeatingTransactions r ON t.transactionID = r.transactionID");
        Cursor curs = Database.query(qb, new String[]{"t.transactionID", "r.repeatingID"}, "t.deleted=0 AND t.type=5 AND t.accountID=" + accountID + " AND t.payee=" + Database.SQLFormat(aTransaction.getPayee()) + " AND t.subTotal=" + aTransaction.getSubTotal(), null, null, null, null); // This query returns a single line. It has the transactionID and repeatingID of the transaction that matches the accountID, payee and subtotal of the passed in transaction
        while (curs.moveToNext()) {
            i = curs.getInt(0);                                                                             // gets the transactionID of the line produced by the DB query
            RepeatingTransactionClass repeatingTransaction = new RepeatingTransactionClass(curs.getInt(1)); //get the repeatingID from the database query and pass it to the constructor of the RepeatingTransaction class to make a new RT object
            repeatingTransaction.hydrate();                                                                            //populates the repeatingTransaction with all the RT fields from the database (via a further query on the RepeatingTransactions table using the repeatingID
            if (repeatingTransaction.matchesHistoricalOccurrence(aTransaction.getDate())) {                           //checks if the repeatingTransaction matches this historical or current transaction date
                TransactionClass transactionClass = new TransactionClass(i);                                           //creates a new transactionClass object with a transactionID of i
                transactionClass.hydrate();                                                                            //populates the new transactionClass object with the rest of the info from the database for the 'i'th transaction
                if (transactionClass.getNumberOfSplits() == aTransaction.getNumberOfSplits()) {                        //checks if the 'i'th transaction has the same number of splits as the passed in transaction
                    int splitIndex = 0;
                    for (SplitsClass split : transactionClass.getSplits()) {                                                                             //loop through each splitClass object
                        SplitsClass matchSplit = aTransaction.getSplits().get(splitIndex);
                        if (matchSplit.amountAsString().equals(split.amountAsString())) {                              //check if the amount of each split is the same and proceed if so
                            if (matchSplit.getCategory().equals(split.getCategory())) {                                //check if the category is the same and proceed if so
                                if (matchSplit.getTransferToAccount() != null && split.getTransferToAccount() != null && !matchSplit.getTransferToAccount().equalsIgnoreCase(split.getTransferToAccount())) {
                                    i = 0;
                                    break;
                                }
                                splitIndex++;
                            } else {
                                i = 0;
                                break;
                            }
                        } else {
                            i = 0;
                            break;
                        }
                    }
                    //break;
                } else {
                    i = 0;
                }
            } else {
                i = 0;
            }
            if (i != 0) {
                break;
            }
        }
        curs.close();
        return i;
    }

    /**
     * Reschedules notifications/alarms for all repeating transactions that have notifications enabled.
     * Retained for future lifecycle management, including:
     * - Rescheduling alarms after device reboot (BOOT_COMPLETED broadcast receiver).
     * - Resyncing alarms when global notification settings or permissions are toggled.
     * - Restoring notifications following database import/restore.
     */
    public static void setupNotifications() {
        for (RepeatingTransactionClass repeatingTrans : queryAllRepeatingTransactionsWithLocalNotifications()) {
            repeatingTrans.setupNotification(SMMoney.getAppContext());
        }
    }

    public static void addRepeatingTransactions() {
        Log.d("NOTIFY", "addRepeatingTransactions() called. RECURPOSTINGENABLED=" + Prefs.getBooleanPref(Prefs.RECURPOSTINGENABLED));
        if (!Prefs.getBooleanPref(Prefs.RECURPOSTINGENABLED)) {
            return;
        }
        GregorianCalendar processRepeatingEventsThrough = new GregorianCalendar();
        processRepeatingEventsThrough.add(Calendar.DAY_OF_YEAR, Prefs.getIntPref(Prefs.RECURRDAYSINADVANCE));
        addRepeatingEventsThroughDate(processRepeatingEventsThrough, SMMoney.getAppContext(), true);
    }

    public static void addRepeatingEventsThroughDate(GregorianCalendar checkDate, RepeatingActivity repeating) {
        addRepeatingEventsThroughDate(checkDate, repeating, false);
    }

    private static void addRepeatingEventsThroughDate(GregorianCalendar checkDate, Context context, boolean ignoreRepeating) {
        checkDate = CalExt.beginningOfDay(checkDate);
        for (RepeatingTransactionClass repeatingTransaction : queryAllRepeatingTransactions()) {
            if (repeatingTransaction.getTransaction() != null && repeatingTransaction.getTransaction().getDate() != null) {
                repeatingTransaction.hydrate();
                if (repeatingTransaction.getSendLocalNotifications() && ignoreRepeating) {
                    repeatingTransaction.setupNotification(context);
                } else {
                    while (!CalExt.beginningOfDay(repeatingTransaction.getTransaction().getDate()).after(checkDate)) {
                        postTransactionOnDate(repeatingTransaction, repeatingTransaction.getTransaction().getDate());
                        GregorianCalendar lastDate = repeatingTransaction.getTransaction().getDate();
                        if (repeatingTransaction.getType() == 5 || repeatingTransaction.getTransaction().getDate().after(repeatingTransaction.getEndDate())) {
                            repeatingTransaction.getTransaction().deleteFromDatabase();
                            repeatingTransaction.deleteFromDatabase();
                            repeatingTransaction.saveToDatabase();
                            break;
                        }
                        repeatingTransaction.advanceTransactionDateToNextPostDateAfterDate(repeatingTransaction.getTransaction().getDate());
                        if (repeatingTransaction.getTransaction().dirty) {
                            repeatingTransaction.dirty = true;
                        }
                        if (repeatingTransaction.getType() == 5 || repeatingTransaction.getTransaction().getDate().after(repeatingTransaction.getEndDate())) {
                            repeatingTransaction.getTransaction().deleteFromDatabase();
                            repeatingTransaction.deleteFromDatabase();
                            repeatingTransaction.saveToDatabase();
                            break;
                        }
                        if (CalExt.beginningOfDay(repeatingTransaction.getLastProcessedDate()).before(CalExt.beginningOfDay(lastDate))) {
                            repeatingTransaction.setLastProcessedDate(lastDate);
                        }
                        repeatingTransaction.saveToDatabase();
                    }
                }
            }
        }
    }

    public static void fixRepeatingTransactionsThatDontRepeatOnDate() {
        for (RepeatingTransactionClass r : queryAllRepeatingTransactions()) {
            r.hydrate();
            TransactionClass typeFive = r.getTransaction();
            if (typeFive == null) {
                Log.i(SMMoney.TAG, "repeating Transaction is unlinked");
            } else if (new RepeatingTransactionClass(typeFive, true).getTransaction() == null) {
                r.advanceTransactionDateToNextPostDateAfterDateIgnoringCurrentlySetDate(typeFive.getDate());
                r.saveToDatabase();
            }
        }
    }

    public static ArrayList<RepeatingTransactionClass> queryAllRepeatingTransactions() {
        ArrayList<RepeatingTransactionClass> array = new ArrayList<>();
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"repeatingID"};
        qb.setTables(Database.REPEATINGTRANSACTIONS_TABLE_NAME);
        Cursor curs = Database.query(qb, projection, "deleted=0", null, null, null, null);
        while (curs.moveToNext()) {
            RepeatingTransactionClass rtc = new RepeatingTransactionClass(curs.getInt(0));
            rtc.hydrate();
            array.add(rtc);
        }
        curs.close();
        return array;
    }

    public static ArrayList<RepeatingTransactionClass> queryAllRepeatingTransactionsIncludingDeleted() {
        ArrayList<RepeatingTransactionClass> array = new ArrayList<>();
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"repeatingID"};
        qb.setTables(Database.REPEATINGTRANSACTIONS_TABLE_NAME);
        Cursor curs = Database.query(qb, projection, null, null, null, null, null);
        while (curs.moveToNext()) {
            array.add(new RepeatingTransactionClass(curs.getInt(0)));
        }
        curs.close();
        return array;
    }

    public static ArrayList<RepeatingTransactionClass> queryAllRepeatingTransactionsWithLocalNotifications() {
        ArrayList<RepeatingTransactionClass> array = new ArrayList<>();
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String[] projection = new String[]{"repeatingID"};
        qb.setTables(Database.REPEATINGTRANSACTIONS_TABLE_NAME);
        Cursor curs = Database.query(qb, projection, "deleted=0 AND sendLocalNotifications=1", null, null, null, null);
        while (curs.moveToNext()) {
            array.add(new RepeatingTransactionClass(curs.getInt(0)));
        }
        curs.close();
        return array;
    }

    public static void postTransactionOnDate(RepeatingTransactionClass repeatingTransaction, GregorianCalendar date) {
        TransactionClass transaction = repeatingTransaction.getTransaction().copy();
        transaction.initType();
        transaction.isRepeatingTransaction = false;
        transaction.setImageLocation("");
        transaction.setCleared(false);
        transaction.setDate(date);
        transaction.saveToDatabase();
        for (int i = 0; i < transaction.getNumberOfSplits(); i++) {
            String transferToString = transaction.getTransferToAccountAtIndex(i);
            if (transferToString != null && !transferToString.isEmpty()) {
                TransactionClass transferRecord = new TransactionClass();
                transferRecord.setAccount(transaction.getTransferToAccountAtIndex(i));
                transferRecord.setPayee(transaction.getPayee());
                transferRecord.setTransferToAccount(transaction.getAccount());
                transferRecord.setCategory(transaction.getCategoryAtIndex(i));
                transferRecord.setClassName(transaction.getCategoryAtIndex(i));
                transferRecord.setMemo(transaction.getMemoAtIndex(i));
                transferRecord.setCurrencyCode(transaction.getCurrencyCodeAtIndex(i));
                transferRecord.setSubTotal((-transaction.getAmountAtIndex(i)) / transaction.getXrateAtIndex(i));
                transferRecord.setAmount((-transaction.getAmountAtIndex(i)) / transaction.getXrateAtIndex(i));
                transferRecord.setXrate(1.0d / transaction.getXrateAtIndex(i));
                transferRecord.setDate(transaction.getDate());
                transferRecord.setCleared(transaction.getCleared());
                transferRecord.initType();
                transferRecord.saveToDatabase();
            }
        }
    }

    public static void postTransactionOnDateWithSubtotal(RepeatingTransactionClass repeatingTransaction, GregorianCalendar date, double subtotal) {
        TransactionClass transaction = repeatingTransaction.getTransaction().copy();
        transaction.initType();
        transaction.isRepeatingTransaction = false;
        transaction.setImageLocation("");
        transaction.setCleared(false);
        transaction.setSubTotal(subtotal);
        transaction.setDate(date);
        transaction.saveToDatabase();
        for (int i = 0; i < transaction.getNumberOfSplits(); i++) {
            String transferToString = transaction.getTransferToAccountAtIndex(i);
            if (transferToString != null && !transferToString.isEmpty()) {
                TransactionClass transferRecord = new TransactionClass();
                transferRecord.setAccount(transaction.getTransferToAccountAtIndex(i));
                transferRecord.setPayee(transaction.getPayee());
                transferRecord.setTransferToAccount(transaction.getAccount());
                transferRecord.setCategory(transaction.getCategoryAtIndex(i));
                transferRecord.setClassName(transaction.getCategoryAtIndex(i));
                transferRecord.setMemo(transaction.getMemoAtIndex(i));
                transferRecord.setCurrencyCode(transaction.getCurrencyCodeAtIndex(i));
                transferRecord.setSubTotal((-transaction.getSubTotal()) / transaction.getXrateAtIndex(i));
                transferRecord.setAmount((-transaction.getAmountAtIndex(i)) / transaction.getXrateAtIndex(i));
                transferRecord.setXrate(1.0d / transaction.getXrateAtIndex(i));
                transferRecord.setDate(transaction.getDate());
                transferRecord.setCleared(transaction.getCleared());
                transferRecord.initType();
                transferRecord.saveToDatabase();
            }
        }
    }

    /**
     * Skips one or more occurrences of a repeating transaction up to the specified date
     * without posting any transaction to the ledger.
     * Retained for future UI and notification actions (e.g., a "Skip" button on repeating
     * transaction lists or an interactive "Skip" action on notification reminders).
     */
    @SuppressWarnings("unused")
    public static void skipTransactionToDate(RepeatingTransactionClass repeatingTransaction, GregorianCalendar date) {
        repeatingTransaction.advanceTransactionDateToNextPostDateAfterDate(date);
        if (CalExt.beginningOfDay(repeatingTransaction.getLastProcessedDate()).before(date)) {
            repeatingTransaction.setLastProcessedDate(date);
        }
        repeatingTransaction.setupNotification(SMMoney.getAppContext());
        repeatingTransaction.saveToDatabase();
    }

    public static void deleteRecordsFromAccount(String act) {
        FilterClass filter = new FilterClass();
        filter.setAccount(act);
        for (TransactionClass trans : queryWithFilter(filter)) {
            disconnectionTransfersForTransaction(trans);
            trans.deleteFromDatabase();
        }
    }

    public static void deleteRepeatingRecordsFromAccount(String account) {
        Database.execSQL("UPDATE repeatingTransactions SET deleted='1', timestamp=" + System.currentTimeMillis() + " WHERE transactionID IN (SELECT transactionID FROM transactions WHERE deleted = 0 AND accountID IN (SELECT accountID FROM accounts WHERE account LIKE " + Database.SQLFormat(account) + " AND deleted = 0))");
    }

    public static void deleteRepetaingRecordsFromTransactionForAccount(String account) {
        Database.execSQL("UPDATE transactions SET deleted='1', timestamp=" + System.currentTimeMillis() + " WHERE type=" + 5 + " AND accountID IN (SELECT accountID FROM accounts WHERE account = " + Database.SQLFormat(account) + ")");
    }

    public static int transactionIDForOFXID(String ofxID) {
        int transactionID = 0;
        if (match_ofxid_statement == null) {
            match_ofxid_statement = "SELECT transactionID FROM transactions WHERE deleted=0 AND ofxid LIKE ?";
        }
        Cursor c = Database.rawQuery(match_ofxid_statement, new String[]{ofxID});
        if (c.getCount() > 0) {
            c.moveToFirst();
            transactionID = c.getInt(0);
        }
        c.close();
        return transactionID;
    }

    public static int transactionIDForCheckNumber(String checkNumber, double amount, GregorianCalendar date, String account) {
        int transactionID = 0;
        if (match_ofxCheck_statement == null) {
            match_ofxCheck_statement = "SELECT transactionID FROM transactions WHERE deleted=0 AND checkNumber LIKE ?  AND subTotal > ? AND subTotal < ? AND date >= ? AND date <= ? AND (ofxID ISNULL OR (NOT LENGTH(ofxID) > 0)) AND accountID IN (SELECT accountID FROM accounts WHERE account LIKE ?)";
        }
        Cursor c = Database.rawQuery(match_ofxCheck_statement, new String[]{checkNumber, String.valueOf(amount - 1.0E-6d), String.valueOf(1.0E-6d + amount), String.valueOf((CalExt.beginningOfDay(date).getTimeInMillis() / 1000) - 15552000), String.valueOf((CalExt.endOfDay(date).getTimeInMillis() / 1000) + 15552000), account});
        if (c.getCount() > 0) {
            c.moveToFirst();
            transactionID = c.getInt(0);
        }
        c.close();
        return transactionID;
    }

    public static int transactionIDForAmount(double amount, GregorianCalendar date, String account) {
        int transactionID = 0;
        if (match_ofxAmountDate_statement == null) {
            match_ofxAmountDate_statement = "SELECT transactionID FROM transactions WHERE deleted=0 AND subTotal > ? AND subTotal < ? AND date >= ? AND date <= ? AND (ofxID ISNULL OR (NOT LENGTH(ofxID) > 0)) AND accountID IN (SELECT accountID FROM accounts WHERE account LIKE ?)";
        }
        Cursor c = Database.rawQuery(match_ofxAmountDate_statement, new String[]{String.valueOf(amount - 1.0E-6d), String.valueOf(1.0E-6d + amount), String.valueOf((CalExt.beginningOfDay(date).getTimeInMillis() / 1000) - 15552000), String.valueOf((CalExt.endOfDay(date).getTimeInMillis() / 1000) + 15552000), account});
        if (c.getCount() > 0) {
            c.moveToFirst();
            transactionID = c.getInt(0);
        }
        c.close();
        return transactionID;
    }

    public static TransactionClass closestTransactionMatchFor(String payee, String account) {
        TransactionClass transaction = null;
        if (select_matching_statement == null) {
            select_matching_statement = "SELECT transactionID FROM transactions WHERE deleted=0 AND payee LIKE ? AND type<>? ORDER BY date DESC";
        }
        Cursor c = Database.rawQuery(select_matching_statement, new String[]{payee + "%", "5"});
        int count = c.getCount();
        if (count > 0) {
            c.moveToFirst();
            transaction = new TransactionClass(c.getInt(0));
            if ((transaction.getType() == 3 || transaction.getType() == 2) && !transaction.getAccount().equals(account) && count > 1) {
                c.moveToNext();
                transaction = new TransactionClass(c.getInt(0));
            }
        }
        c.close();
        return transaction;
    }
}
