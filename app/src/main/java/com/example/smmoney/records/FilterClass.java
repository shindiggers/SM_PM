package com.example.smmoney.records;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteQueryBuilder;
import android.util.Log;
import android.util.Xml;

import com.example.smmoney.R;
import com.example.smmoney.SMMoney;
import com.example.smmoney.database.Database;
import com.example.smmoney.database.TransactionDB;
import com.example.smmoney.misc.CalExt;
import com.example.smmoney.misc.Enums;
import com.example.smmoney.misc.PocketMoneyThemes;
import com.example.smmoney.views.splits.SplitsActivity;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xmlpull.v1.XmlSerializer;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

public class FilterClass extends PocketMoneyRecordClass implements Serializable {
    public static final String XML_LISTTAG_FILTERS = "FILTERS";
    public static final String XML_RECORDTAG_FILTER = "FILTERCLASS";
    private String account = "";
    private String category = "";
    private String checkNumber = "";
    private String className = "";
    private int cleared;
    private boolean currentAccount;
    private String currentElementValue;
    private boolean customFilter;
    private String date = "";
    private GregorianCalendar dateFrom = null;
    private GregorianCalendar dateTo = null;
    public int filterID = 0;
    private String filterName = "";
    private double internalFromDate = 0.0d;
    private double internalToDate = 0.0d;
    private String payee = "";
    private String spotlight = "";
    private int type;

    public static ArrayList<String> transactionTypes() {
        ArrayList<String> list = new ArrayList<>();
        list.add(SMMoney.getAppContext().getString(R.string.GENERAL_WITHDRAWAL));
        list.add(SMMoney.getAppContext().getString(R.string.GENERAL_DEPOSIT));
        list.add(SMMoney.getAppContext().getString(R.string.GENERAL_TRANSFER));
        list.add(SMMoney.getAppContext().getString(R.string.PREFERENCES_SHOW_ALL));
        return list;
    }

    public static ArrayList<String> clearedTypes() {
        ArrayList<String> list = new ArrayList<>();
        list.add(SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_UNCLEARED));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DOESNTMATTER));
        return list;
    }

    public static ArrayList<String> dateRanges() {
        ArrayList<String> list = new ArrayList<>();
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_MODIFIEDTODAY));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_TODAY));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_YESTERDAY));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST30DAYS));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST60DAYS));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST90DAYS));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISWEEK));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTWEEK));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISMONTH));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTMONTH));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISQUARTER));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTQUARTER));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISYEAR));
        list.add(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTYEAR));
        list.add("Projected");
        return list;
    }

    public FilterClass() {
        setCleared(Enums.kClearedDoesntMatter /*2*/);
        setType(Enums.kTransactionTypeAll /*4*/);
        this.customFilter = false;
    }

    public FilterClass(String act) {
        setCleared(Enums.kClearedDoesntMatter /*2*/);
        setType(Enums.kTransactionTypeAll /*4*/);
        this.customFilter = false;
        setAccount(act);
    }

    public FilterClass(int pk) {
        this.filterID = pk;
        this.hydrated = false;
        this.dirty = false;
    }

    public void setClearedFromString(String aString) {
        if (aString.equals(SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED))) {
            setCleared(Enums.kClearedCleared /*1*/);
        } else if (aString.equals(SMMoney.getAppContext().getString(R.string.FILTER_UNCLEARED))) {
            setCleared(Enums.kClearedUncleared/*0*/);
        } else {
            setCleared(Enums.kClearedDoesntMatter /*2*/);
        }
    }

    public String clearedAsString() {
        return switch (getCleared()) {
            case PocketMoneyThemes.kThemeBlack /*0*/ -> SMMoney.getAppContext().getString(R.string.FILTER_UNCLEARED);
            case SplitsActivity.RESULT_CHANGED /*1*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED);
            default -> SMMoney.getAppContext().getString(R.string.FILTER_DOESNTMATTER);
        };
    }

    public void setTypeFromString(String aString) {
        if (aString.equals(SMMoney.getAppContext().getString(R.string.GENERAL_WITHDRAWAL))) {
            setType(Enums.kTransactionTypeWithdrawal /*0*/);
        } else if (aString.equals(SMMoney.getAppContext().getString(R.string.GENERAL_DEPOSIT))) {
            setType(Enums.kTransactionTypeDeposit /*1*/);
        } else if (aString.equals(SMMoney.getAppContext().getString(R.string.GENERAL_TRANSFER))) {
            setType(Enums.kTransactionTypeTransferFrom /*3*/);
        } else {
            setType(Enums.kTransactionTypeAll /*4*/);
        }
    }

    public String typeAsString() {
        return switch (getType()) {
            case Enums.kTransactionTypeWithdrawal /*0*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_WITHDRAWAL);
            case Enums.kTransactionTypeDeposit /*1*/ -> SMMoney.getAppContext().getString(R.string.GENERAL_DEPOSIT); /*2*/
            case Enums.kTransactionTypeTransferTo, Enums.kTransactionTypeTransferFrom /*3*/ ->
                    SMMoney.getAppContext().getString(R.string.GENERAL_TRANSFER);
            default -> SMMoney.getAppContext().getString(R.string.PREFERENCES_SHOW_ALL);
        };
    }

    public void setCustomFilter(boolean aBool) {
        this.customFilter = aBool;
    }

    // Invoked via reflection in PocketMoneySyncClass
    @SuppressWarnings("unused")
    public static FilterClass recordWithServerID(String serverID) {
        FilterClass record = null;
        if (serverID == null || serverID.isEmpty()) {
            return null;
        }
        Cursor c = Database.rawQuery("SELECT filterID FROM filters WHERE serverID=" + Database.SQLFormat(serverID), null);
        if (c.getCount() > 0) {
            c.moveToFirst();
            record = new FilterClass(c.getInt(0));
        }
        c.close();
        return record;
    }

    public void setFilterName(String aString) {
        if (this.filterName != null || aString != null) {
            if (this.filterName == null || !this.filterName.equals(aString)) {
                this.dirty = true;
                this.filterName = aString;
            }
        }
    }

    public String getFilterName() {
        hydrate();
        return this.filterName;
    }

    public void setType(int atype) {
        if (this.type != atype) {
            this.dirty = true;
            this.type = atype;
            if (this.type != 4) {
                this.customFilter = true;
            }
        }
    }

    public int getType() {
        hydrate();
        return this.type;
    }

    private double internalDateAsDateUsingFromDate(boolean isFromDate) {
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL).equals(this.date)) {
            return Enums.kDateRangeNone; /*0.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_TODAY).equals(this.date)) {
            return Enums.kDateRangeToday; /*1.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_YESTERDAY).equals(this.date)) {
            return Enums.kDateRangeYesterday; /*2.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST30DAYS).equals(this.date)) {
            return Enums.kDateRangeLast30Days; /*15.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST60DAYS).equals(this.date)) {
            return Enums.kDateRangeLast60Days; /*16.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST90DAYS).equals(this.date)) {
            return Enums.kDateRangeLast90Days; /*17.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISWEEK).equals(this.date)) {
            return Enums.kDateRangeCurrentWeek; /*3.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTWEEK).equals(this.date)) {
            return Enums.kDateRangeLastWeek; /*4.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISMONTH).equals(this.date)) {
            return Enums.kDateRangeCurrentMonth; /*5.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTMONTH).equals(this.date)) {
            return Enums.kDateRangeLastMonth; /*6.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISQUARTER).equals(this.date)) {
            return Enums.kDateRangeCurrentQuarter; /*7.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTQUARTER).equals(this.date)) {
            return Enums.kDateRangeLastQuarter; /*8.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISYEAR).equals(this.date)) {
            return Enums.kDateRangeCurrentYear; /*9.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTYEAR).equals(this.date)) {
            return Enums.kDateRangeLastYear; /*10.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_RECENTLYCHANGED).equals(this.date)) {
            return Enums.kDateRangeRecentChanges; /*11.0d*/
        }
        if (SMMoney.getAppContext().getString(R.string.FILTER_DATES_MODIFIEDTODAY).equals(this.date)) {
            return Enums.kDateRangeModifiedToday; /*14.0d*/
        }
        if (isFromDate) {
            if (this.dateFrom != null) {
                return (double) (this.dateFrom.getTimeInMillis() / 1000);
            }
            return Enums.kDateRangeNoFromDate; /*12.0d*/
        } else if (this.dateTo != null) {
            return (double) (this.dateTo.getTimeInMillis() / 1000);
        } else {
            return Enums.kDateRangeNoToDate; /*13.0d*/
        }
    }

    private GregorianCalendar dateFromInternalDate(double internalDate) {
        if (Enums.kDateRangeOther /*18.0d*/ >= internalDate) {
            return null;
        }
        GregorianCalendar cal = new GregorianCalendar();
        cal.setTimeInMillis(((long) internalDate) * 1000);
        return cal;
    }

    private String dateStringFromDBDate(double internalDate) {
        return switch ((int) internalDate) {
            case Enums.kDateRangeNone /*0*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL);
            case Enums.kDateRangeToday /*1*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_TODAY);
            case Enums.kDateRangeYesterday /*2*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_YESTERDAY);
            case Enums.kDateRangeCurrentWeek /*3*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISWEEK);
            case Enums.kDateRangeLastWeek /*4*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTWEEK);
            case Enums.kDateRangeCurrentMonth /*5*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISMONTH);
            case Enums.kDateRangeLastMonth /*6*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTMONTH);
            case Enums.kDateRangeCurrentQuarter /*7*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISQUARTER);
            case Enums.kDateRangeLastQuarter /*8*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTQUARTER);
            case Enums.kDateRangeCurrentYear /*9*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISYEAR);
            case Enums.kDateRangeLastYear /*10*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTYEAR);
            case Enums.kDateRangeRecentChanges /*11*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_RECENTLYCHANGED);
            case Enums.kDateRangeModifiedToday /*14*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_MODIFIEDTODAY);
            case Enums.kDateRangeLast30Days /*15*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST30DAYS);
            case Enums.kDateRangeLast60Days /*16*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST60DAYS);
            case Enums.kDateRangeLast90Days /*17*/ -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST90DAYS);
            case 18 -> "Projected";
            default -> SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM);
        };
    }

    public boolean isCustomDate() {
        return SMMoney.getAppContext().getString(R.string.FILTER_DATES_CUSTOM).equals(this.date);
    }

    public String customDateString() {
        return (getDateFrom() != null ? CalExt.descriptionWithMediumDate(getDateFrom()) : "*") + "<->" + (getDateTo() != null ? CalExt.descriptionWithMediumDate(getDateTo()) : "*");
    }

    public boolean allAccounts() {
        return getAccount() == null || getAccount().isEmpty() || this.account.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS));
    }

    public String getDate() {
        hydrate();
        if (this.date != null) {
            return this.date;
        }
        return SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL);
    }

    public void setDateFrom(GregorianCalendar aDate) {
        if (this.dateFrom != null || aDate != null) {
            if (this.dateFrom == null || !this.dateFrom.equals(aDate)) {
                this.dirty = true;
                this.dateFrom = aDate;
            }
        }
    }

    public GregorianCalendar getDateFrom() {
        hydrate();
        return this.dateFrom;
    }

    public void setDateTo(GregorianCalendar aDate) {
        if (this.dateTo != null || aDate != null) {
            if (this.dateTo == null || !this.dateTo.equals(aDate)) {
                this.dirty = true;
                this.dateTo = aDate;
            }
        }
    }

    public GregorianCalendar getDateTo() {
        hydrate();
        return this.dateTo;
    }

    public boolean customFilter() {
        return this.customFilter || getAccount() == null || !this.spotlight.isEmpty();
    }

    public String getAccount() {
        hydrate();
        return this.account;
    }

    public void setDate(String aString) {
        if (this.date != null || aString != null) {
            if (this.date == null || !this.date.equals(aString)) {
                this.dirty = true;
                this.date = aString;
                if (!this.date.isEmpty() && !this.date.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL))) {
                    this.customFilter = true;
                }
            }
        }
    }

    public String getCategory() {
        hydrate();
        return this.category;
    }

    public void setAccount(String aString) {
        if (aString == null) aString = "";
        if (!this.account.equals(aString)) {
            this.account = aString;
            this.dirty = true;
            if (this.account.isEmpty() || this.account.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS))) {
                this.customFilter = true;
            }
        }
    }

    public String getPayee() {
        hydrate();
        return this.payee;
    }

    public void setCategory(String aString) {
        if (this.category != null || aString != null) {
            if (this.category == null || !this.category.equals(aString)) {
                this.category = java.util.Objects.requireNonNullElse(aString, "");
                this.dirty = true;
                if (!this.category.isEmpty() && !this.category.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES))) {
                    this.customFilter = true;
                }
            }
        }
    }

    public String getCheckNumber() {
        hydrate();
        return this.checkNumber;
    }

    public void setPayee(String aString) {
        if (this.payee != null || aString != null) {
            if (this.payee == null || !this.payee.equals(aString)) {
                this.dirty = true;
                this.payee = aString;
                if (!this.payee.isEmpty()) {
                    this.customFilter = true;
                }
            }
        }
    }

    public String getClassName() {
        hydrate();
        return this.className;
    }

    public void setCleared(int clearIt) {
        if (this.cleared != clearIt) {
            this.dirty = true;
            this.cleared = clearIt;
            if (this.cleared != Enums.kClearedDoesntMatter /*2*/) {
                this.customFilter = true;
            }
        }
    }

    public int getCleared() {
        hydrate();
        return this.cleared;
    }

    public void setSpotlight(String aString) {
        if (this.spotlight != null || aString != null) {
            if (this.spotlight == null || !this.spotlight.equals(aString)) {
                this.dirty = true;
                this.spotlight = aString;
            }
        }
    }

    public String getSpotlight() {
        hydrate();
        return this.spotlight;
    }

    public static ArrayList<String> parseItems(String commaOrSemicolonSeparated) {
        ArrayList<String> list = new ArrayList<>();
        if (commaOrSemicolonSeparated != null && !commaOrSemicolonSeparated.trim().isEmpty()) {
            String[] parts = commaOrSemicolonSeparated.split("[,;]");
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    list.add(trimmed);
                }
            }
        }
        return list;
    }

    public boolean hasCriteria() {
        hydrate();
        boolean hasType = (this.type != Enums.kTransactionTypeAll);
        boolean hasCleared = (this.cleared != Enums.kClearedDoesntMatter);
        boolean hasDate = (this.date != null && !this.date.isEmpty() && !this.date.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL)));
        boolean hasCategory = (this.category != null && !this.category.isEmpty() && !this.category.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES)));
        boolean hasPayee = (this.payee != null && !this.payee.isEmpty() && !this.payee.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_PAYEES)));
        boolean hasClass = (this.className != null && !this.className.isEmpty() && !this.className.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES)));
        boolean hasId = (this.checkNumber != null && !this.checkNumber.isEmpty() && !this.checkNumber.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_IDS)));
        boolean hasSpotlight = (this.spotlight != null && !this.spotlight.isEmpty());
        return hasType || hasCleared || hasDate || hasCategory || hasPayee || hasClass || hasId || hasSpotlight;
    }

    public String generateSummaryString() {
        hydrate();
        ArrayList<String> parts = new ArrayList<>();

        // Date
        if (this.date != null && !this.date.isEmpty() && !this.date.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL))) {
            if (isCustomDate()) {
                parts.add(customDateString());
            } else {
                parts.add(this.date);
            }
        }

        // Transaction Type
        if (this.type != Enums.kTransactionTypeAll) {
            switch (this.type) {
                case Enums.kTransactionTypeWithdrawal -> parts.add(SMMoney.getAppContext().getString(R.string.GENERAL_WITHDRAWAL));
                case Enums.kTransactionTypeDeposit -> parts.add(SMMoney.getAppContext().getString(R.string.GENERAL_DEPOSIT));
                case Enums.kTransactionTypeTransferTo, Enums.kTransactionTypeTransferFrom -> parts.add(SMMoney.getAppContext().getString(R.string.GENERAL_TRANSFER));
            }
        }

        // Cleared status
        if (this.cleared != Enums.kClearedDoesntMatter) {
            if (this.cleared == Enums.kClearedCleared) {
                parts.add(SMMoney.getAppContext().getString(R.string.GENERAL_CLEARED));
            } else if (this.cleared == Enums.kClearedUncleared) {
                parts.add(SMMoney.getAppContext().getString(R.string.FILTER_UNCLEARED));
            }
        }

        // Accounts
        if (this.account != null && !this.account.isEmpty() && !this.account.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS)) && !this.account.equals(SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT))) {
            ArrayList<String> items = parseItems(this.account);
            if (items.size() == 1) {
                parts.add(items.get(0));
            } else if (items.size() > 1) {
                parts.add(items.size() + " Accounts");
            }
        }

        // Categories
        if (this.category != null && !this.category.isEmpty() && !this.category.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES))) {
            ArrayList<String> items = parseItems(this.category);
            if (items.size() == 1) {
                parts.add(items.get(0));
            } else if (items.size() > 1) {
                parts.add(items.size() + " Categories");
            }
        }

        // Payees
        if (this.payee != null && !this.payee.isEmpty() && !this.payee.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_PAYEES))) {
            ArrayList<String> items = parseItems(this.payee);
            if (items.size() == 1) {
                parts.add(items.get(0));
            } else if (items.size() > 1) {
                parts.add(items.size() + " Payees");
            }
        }

        // Classes
        if (this.className != null && !this.className.isEmpty() && !this.className.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES))) {
            ArrayList<String> items = parseItems(this.className);
            if (items.size() == 1) {
                parts.add(items.get(0));
            } else if (items.size() > 1) {
                parts.add(items.size() + " Classes");
            }
        }

        // IDs
        if (this.checkNumber != null && !this.checkNumber.isEmpty() && !this.checkNumber.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_IDS))) {
            ArrayList<String> items = parseItems(this.checkNumber);
            if (items.size() == 1) {
                parts.add(items.get(0));
            } else if (items.size() > 1) {
                parts.add(items.size() + " IDs");
            }
        }

        if (parts.isEmpty()) {
            return SMMoney.getAppContext().getString(R.string.FILTERS_DISPLAY_ALL_TRANS);
        }

        return String.join(" • ", parts);
    }

    public FilterClass copy() {
        FilterClass dup = new FilterClass();
        if (this.timestamp != null) {
            dup.timestamp = (GregorianCalendar) this.timestamp.clone();
        } else {
            dup.timestamp = new GregorianCalendar();
        }
        dup.setFilterName(getFilterName());
        dup.setType(getType());
        dup.setDate(getDate());
        if (getDateFrom() != null) {
            dup.setDateFrom((GregorianCalendar) getDateFrom().clone());
        }
        if (getDateTo() != null) {
            dup.setDateTo((GregorianCalendar) getDateTo().clone());
        }
        dup.setAccount(getAccount());
        dup.currentAccount = this.currentAccount;
        dup.setCategory(getCategory());
        dup.setPayee(getPayee());
        dup.setCheckNumber(getCheckNumber());
        dup.setClassName(getClassName());
        dup.setCleared(getCleared());
        dup.setSpotlight(getSpotlight());
        dup.customFilter = this.customFilter;
        return dup;
    }

    public void setCheckNumber(String aString) {
        if (this.checkNumber != null || aString != null) {
            if (this.checkNumber == null || !this.checkNumber.equals(aString)) {
                this.checkNumber = java.util.Objects.requireNonNullElse(aString, "");
                this.dirty = true;
                if (!this.checkNumber.isEmpty()) {
                    this.customFilter = true;
                }
            }
        }
    }

    public boolean isValidSplit(SplitsClass split) {
        return TransactionDB.splitIDExistsWithinFilter(split.splitID, this);
    }

    public void hydrate() {
        if (!this.hydrated) {
            SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
            String where = "filterID=" + this.filterID;
            String[] projection = new String[]{"deleted", "timestamp", "filterName", "type", "dateFrom", "dateTo", "accountID", "categoryID", "payee", "classID", "checkNumber", "cleared", "spotlight", "serverID"};
            qb.setTables(Database.FILTERS_TABLE_NAME);
            Cursor curs = Database.query(qb, projection, where, null, null, null, null);
            if (curs.getCount() != 0) {
                curs.moveToFirst();
                boolean wasDirty = this.dirty;
                int col = 1;
                setDeleted(curs.getInt(0) == 1);
                this.timestamp = new GregorianCalendar();
                int col2 = col + 1;
                this.timestamp.setTimeInMillis(((long) curs.getDouble(col)) * 1000);
                col = col2 + 1;
                String str = curs.getString(col2);
                if (str == null) {
                    str = "";
                }
                setFilterName(str);
                col2 = col + 1;
                setType(curs.getInt(col));
                col = col2 + 1;
                long dateFrom = (long) curs.getDouble(col2);
                col2 = col + 1;
                long dateTo = (long) curs.getDouble(col);
                if (12 == dateFrom && 13 == dateTo) {
                    setDate(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL));
                } else {
                    setDate(dateStringFromDBDate((double) dateFrom));
                }
                setDateFrom(dateFromInternalDate((double) dateFrom));
                setDateTo(dateFromInternalDate((double) dateTo));
                col = col2 + 1;
                String accountVal = curs.getString(col2);
                if (accountVal != null && !accountVal.isEmpty()) {
                    try {
                        int acctID = Integer.parseInt(accountVal);
                        if (acctID == Enums.kFilterCurrentAccountID) {
                            setAccount(SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT));
                        } else {
                            setAccount(AccountClass.accountForID(acctID));
                        }
                    } catch (NumberFormatException e) {
                        setAccount(accountVal); // Multi-select string
                    }
                } else {
                    setAccount("");
                }
                col2 = col + 1;
                str = curs.getString(col);
                if (str == null) {
                    str = "";
                }
                setCategory(str);
                col = col2 + 1;
                str = curs.getString(col2);
                if (str == null) {
                    str = "";
                }
                setPayee(str);
                col2 = col + 1;
                str = curs.getString(col);
                if (str == null) {
                    str = "";
                }
                setClassName(str);
                col = col2 + 1;
                str = curs.getString(col2);
                if (str == null) {
                    str = "";
                }
                setCheckNumber(str);
                col2 = col + 1;
                setCleared(curs.getInt(col));
                col = col2 + 1;
                str = curs.getString(col2);
                if (str == null) {
                    str = "";
                }
                setSpotlight(str);
                str = curs.getString(col);
                if (str == null) {
                    str = "";
                }
                setServerID(str);
                if (!wasDirty && this.dirty) {
                    this.dirty = false;
                }
            } else {
                this.timestamp = new GregorianCalendar();
            }
            this.hydrated = true;
            curs.close();
        }
    }

    public void setClassName(String aString) {
        if (this.className != null || aString != null) {
            if (this.className == null || !this.className.equals(aString)) {
                this.className = java.util.Objects.requireNonNullElse(aString, "");
                this.dirty = true;
                if (!this.className.isEmpty() && !this.className.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES))) {
                    this.customFilter = true;
                }
            }
        }
    }

    public void saveToDataBaseAndUpdateTimeStamp(boolean updateTimeStamp) {
        if (this.dirty) {
            if (this.filterID == 0) {
                this.filterID = insertIntoDatabase(this.filterName);
            }
            dehydrateAndUpdateTimeStamp(updateTimeStamp);
        }
    }

    public void deleteFromDatabase() {
        ContentValues values = new ContentValues();
        values.put("timestamp", System.currentTimeMillis());
        values.put("deleted", Boolean.TRUE);
        Database.update(Database.FILTERS_TABLE_NAME, values, "filterID=" + this.filterID, null);
    }

    private static int insertIntoDatabase(String name) {
        if (name == null) {
            name = "";
        }
        ContentValues content = new ContentValues();
        content.put("filterName", name);
        content.put("deleted", 0);
        content.put("serverID", Database.newServerID());
        content.put("timestamp", System.currentTimeMillis() / 1000);
        long id = Database.insert(Database.FILTERS_TABLE_NAME, null, content);
        if (id == -1) {
            id = 0;
        }
        return (int) id;
    }

    public static ArrayList<FilterClass> query() {
        ArrayList<FilterClass> theList = new ArrayList<>();
        SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
        String where = "deleted=0 AND filterName NOT IN (select account from accounts where deleted=0)  AND filterName <> '" + SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS) + "'";
        String[] projection = new String[]{"filterID"};
        qb.setTables(Database.FILTERS_TABLE_NAME);
        Cursor curs = Database.query(qb, projection, where, null, null, null, "UPPER(filterName)");
        if (curs.getCount() > 0) {
            curs.moveToFirst();
            do {
                theList.add(new FilterClass(curs.getInt(0)));
            } while (curs.moveToNext());
            curs.close();
        }
        return theList;
    }

    public void dehydrateAndUpdateTimeStamp(boolean updateTimeStamp) {
        if (this.dirty) {
            ContentValues content = new ContentValues();
            content.put("deleted", this.deleted);
            String str = "timestamp";
            long currentTimeMillis = (updateTimeStamp || this.timestamp == null) ? System.currentTimeMillis() / 1000 : this.timestamp.getTimeInMillis() / 1000;
            content.put(str, currentTimeMillis);
            content.put("filterName", this.filterName);
            content.put("type", this.type);
            content.put("dateFrom", internalDateAsDateUsingFromDate(true));
            content.put("dateTo", internalDateAsDateUsingFromDate(false));
            if (this.account.contains(";") || this.account.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS))) {
                content.put("accountID", this.account);
            } else {
                int acctID;
                if (this.account.equals(SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT)) || this.account.equals("Current Account") && AccountClass.idForAccount("Current Account") == 0) {
                    acctID = Enums.kFilterCurrentAccountID;
                } else {
                    acctID = AccountClass.idForAccount(this.account);
                }
                content.put("accountID", acctID);
            }
            content.put("categoryID", this.category);
            content.put("payee", this.payee);
            content.put("checkNumber", this.checkNumber);
            content.put("classID", this.className);
            content.put("cleared", this.cleared);
            content.put("spotlight", this.spotlight);
            if (this.serverID == null || this.serverID.isEmpty()) {
                this.serverID = Database.newServerID();
            }
            content.put("serverID", this.serverID);
            Database.update(Database.FILTERS_TABLE_NAME, content, "filterID=" + this.filterID, null);
            this.dirty = false;
        }
        this.hydrated = false;
    }

    public static long convertFilterDateIsFromDate(String fromDateString, boolean isFromDate) {
        long retDate = 0;
        GregorianCalendar cal;
        if (isFromDate) {
            cal = CalExt.beginningOfToday();
            cal.setLenient(true);
            if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_TODAY))) {
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_YESTERDAY))) {
                cal.add(Calendar.DAY_OF_YEAR, -1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST30DAYS))) {
                cal.add(Calendar.DAY_OF_YEAR, -30);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST60DAYS))) {
                cal.add(Calendar.DAY_OF_YEAR, -60);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST90DAYS))) {
                cal.add(Calendar.DAY_OF_YEAR, -90);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISWEEK))) {
                cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTWEEK))) {
                cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
                cal.add(Calendar.DAY_OF_MONTH, -7);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISMONTH))) {
                cal.set(Calendar.DAY_OF_MONTH, 1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTMONTH))) {
                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.add(Calendar.MONTH, -1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISYEAR))) {
                cal.set(Calendar.DAY_OF_YEAR, 1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTYEAR))) {
                cal.set(Calendar.DAY_OF_YEAR, 1);
                cal.add(Calendar.YEAR, -1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISQUARTER))) {
                cal.set(Calendar.MONTH, ((((cal.get(Calendar.MONTH) - 1) / 3) * 3) + 1) - 1);
                cal.set(Calendar.DAY_OF_MONTH, cal.getMinimum(Calendar.DAY_OF_MONTH));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTQUARTER))) {
                cal.set(Calendar.MONTH, ((((cal.get(Calendar.MONTH) - 1) / 3) * 3) + 1) - 1);
                cal.add(Calendar.MONTH, -3);
                cal.set(Calendar.DAY_OF_MONTH, cal.getMinimum(Calendar.DAY_OF_MONTH));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals("Projected")) {
                cal.add(Calendar.DAY_OF_YEAR, 1);
                retDate = cal.getTimeInMillis();
            }
        } else {
            cal = CalExt.endOfToday();
            cal.setLenient(true);
            if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_TODAY))) {
                cal.add(Calendar.DAY_OF_YEAR, 1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_YESTERDAY))) {
                cal.add(Calendar.DAY_OF_YEAR, -1);
                retDate = CalExt.endOfDay(cal).getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST30DAYS))) {
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST60DAYS))) {
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LAST90DAYS))) {
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISWEEK))) {
                cal.set(Calendar.DAY_OF_WEEK, ((cal.getFirstDayOfWeek() + 5) % 7) + 1);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTWEEK))) {
                cal.set(Calendar.DAY_OF_WEEK, ((cal.getFirstDayOfWeek() + 5) % 7) + 1);
                cal.add(Calendar.DAY_OF_YEAR, -7);
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISMONTH))) {
                cal.set(Calendar.DAY_OF_MONTH, getMaxDayForMonth(cal));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTMONTH))) {
                cal.add(Calendar.MONTH, -1);
                cal.set(Calendar.DAY_OF_MONTH, getMaxDayForMonth(cal));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISYEAR))) {
                cal.set(Calendar.DAY_OF_YEAR, getMaxDayForYear(cal.get(Calendar.YEAR)));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTYEAR))) {
                cal.add(Calendar.YEAR, -1);
                cal.set(Calendar.DAY_OF_YEAR, getMaxDayForYear(cal.get(Calendar.YEAR)));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_THISQUARTER))) {
                cal.set(Calendar.MONTH, ((((cal.get(Calendar.MONTH) - 1) / 3) * 3) + 3) - 1);
                cal.set(Calendar.DAY_OF_MONTH, getMaxDayForMonth(cal));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals(SMMoney.getAppContext().getString(R.string.FILTER_DATES_LASTQUARTER))) {
                cal.set(Calendar.MONTH, ((((cal.get(Calendar.MONTH) - 1) / 3) * 3) + 3) - 1);
                cal.add(Calendar.MONTH, -3);
                cal.set(Calendar.DAY_OF_MONTH, getMaxDayForMonth(cal));
                retDate = cal.getTimeInMillis();
            } else if (fromDateString.equals("Projected")) {
                cal.add(Calendar.YEAR, 5);
                retDate = cal.getTimeInMillis();
            }
        }
        return retDate / 1000;
    }

    private static int getMaxDayForMonth(GregorianCalendar cal) {
        switch (cal.get(Calendar.MONTH)) {
            case 0 /*Jan*/:
            case 2 /*Mar*/:
            case 4 /*May*/:
            case 6 /*Ju;*/:
            case 7 /*Aug*/:
            case 9 /*Oct*/:
            case 11 /*Dec*/:
                return 31;
            case 1 /*Feb*/:
                int year = cal.get(Calendar.YEAR);
                if ((year % 4 != 0 || year % 100 == 0) && year % 400 != 0) {
                    return 28;
                }
                return 29;
            case 3 /*Apr*/:
            case 5 /*Jun*/:
            case 8 /*Sep*/:
            case 10 /*Nov*/:
                return 30;
            default:
                return 0;
        }
    }

    private static int getMaxDayForYear(int year) {
        if ((year % 4 != 0 || year % 100 == 0) && year % 400 != 0) {
            return 365;
        }
        return 366;
    }

    public void updateWithXML(String xmlTransaction) {
        this.internalFromDate = 0.0d;
        this.internalToDate = 0.0d;
        try {
            XMLReader xr = SAXParserFactory.newInstance().newSAXParser().getXMLReader();
            InputSource is = new InputSource(new StringReader(xmlTransaction));
            xr.setContentHandler(this);
            xr.parse(is);
        } catch (ParserConfigurationException | IOException | SAXException e) {
            Log.e(SMMoney.TAG, "Exception in FilterClass updateWithXML", e);
        }
        if (0.0d == this.internalFromDate && 0.0d == this.internalToDate) {
            setDate(SMMoney.getAppContext().getString(R.string.FILTER_DATES_ALL));
        } else {
            setDate(dateStringFromDBDate(this.internalFromDate));
        }
        setDateFrom(dateFromInternalDate(this.internalFromDate));
        setDateTo(dateFromInternalDate(this.internalToDate));
    }

    public void startDocument() {
    }

    public void endDocument() {
    }

    public void startElement(String namespaceURI, String localName, String qName, Attributes atts) {
        this.currentElementValue = null;
    }

    public void endElement(String namespaceURI, String localName, String qName) {
        if (this.currentElementValue == null) {
            this.currentElementValue = "";
        }
        switch (localName) {
            case "filterID":
                this.filterID = Integer.parseInt(this.currentElementValue);
                break;
            case "timestamp":
                this.timestamp = CalExt.dateFromDescriptionWithISO861Date(this.currentElementValue);
                break;
            case "deleted":
                boolean z = this.currentElementValue.equals("Y") || this.currentElementValue.equals("1");
                setDeleted(z);
                break;
            case "dateFrom":
                this.internalFromDate = Double.parseDouble(this.currentElementValue);
                break;
            case "dateTo":
                this.internalToDate = Double.parseDouble(this.currentElementValue);
                break;
            case "type":
                setType(Integer.parseInt(this.currentElementValue));
                break;
            case "cleared":
                setCleared(Integer.parseInt(this.currentElementValue));
                break;
            case "account":
                try {
                    // String "UTF-8" used instead of StandardCharsets for API 21 compatibility (URLDecoder(String, Charset) requires API 33+)
                    //noinspection CharsetObjectCanBeUsed
                    setAccount(URLDecoder.decode(this.currentElementValue, "UTF-8"));
                } catch (UnsupportedEncodingException e) {
                    Log.e(SMMoney.TAG, "Error decoding XML", e);
                }
                break;
            case "categoryID":
                try {
                    // String "UTF-8" used instead of StandardCharsets for API 21 compatibility (URLDecoder(String, Charset) requires API 33+)
                    //noinspection CharsetObjectCanBeUsed
                    setCategory(URLDecoder.decode(this.currentElementValue, "UTF-8"));
                } catch (UnsupportedEncodingException e) {
                    Log.e(SMMoney.TAG, "Error decoding XML", e);
                }
                break;
            case "classID":
                try {
                    // String "UTF-8" used instead of StandardCharsets for API 21 compatibility (URLDecoder(String, Charset) requires API 33+)
                    //noinspection CharsetObjectCanBeUsed
                    setClassName(URLDecoder.decode(this.currentElementValue, "UTF-8"));
                } catch (UnsupportedEncodingException e) {
                    Log.e(SMMoney.TAG, "Error decoding XML", e);
                }
                break;
            case "serverID":
                setServerID(this.currentElementValue);
                break;
            case "payee":
            case "checkNumber":
            case "spotlight":
            case "selectedFilterName":
            case "filterName":
                Class<?> c = getClass();
                try {
                    // String "UTF-8" used instead of StandardCharsets for API 21 compatibility (URLDecoder(String, Charset) requires API 33+)
                    //noinspection CharsetObjectCanBeUsed
                    c.getDeclaredField(localName).set(this, URLDecoder.decode(this.currentElementValue, "UTF-8"));
                } catch (Exception e) {
                    Log.i(SMMoney.TAG, "Invalid tag parsing " + c.getName() + " xml[" + localName + "]");
                }
                break;
        }
        this.currentElementValue = null;
    }

    public void characters(char[] ch, int start, int length) {
        if (this.currentElementValue == null) {
            this.currentElementValue = new String(ch, start, length);
        } else {
            this.currentElementValue += new String(ch, start, length);
        }
    }

    private void addText(XmlSerializer body, String text) throws IOException {
        if (text == null) {
            text = "";
        }
        body.text(text);
    }

    private void addTextWithEncoding(XmlSerializer body, String text) throws IOException {
        body.text(text == null ? "" : encode(text));
    }

    public String XMLString() {
        OutputStream output = new OutputStream() {
            private final StringBuilder string = new StringBuilder();

            public void write(int b) {
                this.string.append((char) b);
            }

            @androidx.annotation.NonNull
            @Override
            public String toString() {
                return this.string.toString();
            }
        };
        XmlSerializer body = Xml.newSerializer();
        try {
            String descriptionWithISO861Date;
            body.setOutput(output, "UTF-8");
            body.startTag(null, XML_RECORDTAG_FILTER);
            body.startTag(null, "filterID");
            addText(body, Integer.toString(this.filterID));
            body.endTag(null, "filterID");
            body.startTag(null, "serverID");
            addText(body, getServerID());
            body.endTag(null, "serverID");
            body.startTag(null, "deleted");
            addText(body, getDeleted() ? "Y" : "N");
            body.endTag(null, "deleted");
            body.startTag(null, "timestamp");
            descriptionWithISO861Date = CalExt.descriptionWithISO861Date(this.timestamp == null ? new GregorianCalendar() : this.timestamp);
            addText(body, descriptionWithISO861Date);
            body.endTag(null, "timestamp");
            body.startTag(null, "filterName");
            addTextWithEncoding(body, getFilterName());
            body.endTag(null, "filterName");
            body.startTag(null, "type");
            addText(body, Integer.toString(getType()));
            body.endTag(null, "type");
            body.startTag(null, "dateFrom");
            addText(body, Double.toString(internalDateAsDateUsingFromDate(true)));
            body.endTag(null, "dateFrom");
            body.startTag(null, "dateTo");
            addText(body, Double.toString(internalDateAsDateUsingFromDate(false)));
            body.endTag(null, "dateTo");
            body.startTag(null, "account");
            addTextWithEncoding(body, getAccount());
            body.endTag(null, "account");
            body.startTag(null, "categoryID");
            addTextWithEncoding(body, getCategory());
            body.endTag(null, "categoryID");
            body.startTag(null, "payee");
            addTextWithEncoding(body, getPayee());
            body.endTag(null, "payee");
            body.startTag(null, "checkNumber");
            addTextWithEncoding(body, getCheckNumber());
            body.endTag(null, "checkNumber");
            body.startTag(null, "classID");
            addTextWithEncoding(body, getClassName());
            body.endTag(null, "classID");
            body.startTag(null, "cleared");
            addText(body, Integer.toString(getCleared()));
            body.endTag(null, "cleared");
            body.startTag(null, "spotlight");
            addTextWithEncoding(body, getSpotlight());
            body.endTag(null, "spotlight");
            body.endTag(null, XML_RECORDTAG_FILTER);
            body.flush();
            return output.toString();
        } catch (Exception e) {
            Log.e(SMMoney.TAG, "Error while creating XML");
            return "";
        }
    }

    /**
     * Runs a fast cumulative query counting transactions matching all active filter criteria
     * except for the target lookup dimension, grouped by the target dimension.
     */
    public static java.util.Map<String, Integer> queryItemCountsForFilter(FilterClass filter, int targetLookupType) {
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        if (filter == null) {
            return counts;
        }

        // Determine target column and whether splits table is required
        String targetCol;
        boolean targetIsSplit;
        switch (targetLookupType) {
            case 9 /* FILTER_ACCOUNTS */:
                targetCol = "a.account";
                targetIsSplit = false;
                break;
            case 11 /* FILTER_PAYEES */:
                targetCol = "t.payee";
                targetIsSplit = false;
                break;
            case 14 /* FILTER_CATEGORIES */:
                targetCol = "s.categoryID";
                targetIsSplit = true;
                break;
            case 15 /* FILTER_CLASSES */:
                targetCol = "s.classID";
                targetIsSplit = true;
                break;
            default:
                return counts;
        }

        StringBuilder where = new StringBuilder("t.deleted = 0 AND t.type <> 5");
        ArrayList<String> args = new ArrayList<>();

        // 1. Account criteria (if not target)
        if (targetLookupType != 9) {
            String acc = filter.getAccount();
            if (acc != null && !acc.isEmpty() && !acc.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS))) {
                ArrayList<String> accounts = new ArrayList<>();
                for (String a : acc.split(";")) {
                    String trimmed = a.trim();
                    if (!trimmed.isEmpty() && !trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_ACCOUNTS))
                            && !trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_CURRENT_ACCOUNT))) {
                        // Include real accounts, even if the user named an account "Current Account"
                        accounts.add(trimmed);
                    }
                }
                if (!accounts.isEmpty()) {
                    where.append(" AND a.account IN (");
                    for (int i = 0; i < accounts.size(); i++) {
                        if (i > 0) where.append(",");
                        where.append("?");
                        args.add(accounts.get(i));
                    }
                    where.append(")");
                }
            }
        }

        // 2. Date criteria
        if (filter.getDateFrom() != null && filter.getDateTo() != null) {
            double from = filter.internalDateAsDateUsingFromDate(true);
            double to = filter.internalDateAsDateUsingFromDate(false);
            where.append(" AND t.date >= ? AND t.date <= ?");
            args.add(String.valueOf(from));
            args.add(String.valueOf(to));
        }

        // 3. Cleared criteria
        if (filter.getCleared() == Enums.kClearedCleared) {
            where.append(" AND t.cleared = 1");
        } else if (filter.getCleared() == Enums.kClearedUncleared) {
            where.append(" AND t.cleared = 0");
        }

        // 4. Payee criteria (if not target)
        if (targetLookupType != 11) {
            String payeeStr = filter.getPayee();
            if (payeeStr != null && !payeeStr.isEmpty() && !payeeStr.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_PAYEES))) {
                ArrayList<String> payees = new ArrayList<>();
                for (String p : payeeStr.split(";")) {
                    String trimmed = p.trim();
                    if (!trimmed.isEmpty() && !trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_PAYEES))) {
                        payees.add(trimmed);
                    }
                }
                if (!payees.isEmpty()) {
                    where.append(" AND t.payee IN (");
                    for (int i = 0; i < payees.size(); i++) {
                        if (i > 0) where.append(",");
                        where.append("?");
                        args.add(payees.get(i));
                    }
                    where.append(")");
                }
            }
        }

        // 5. Category criteria (if not target)
        boolean hasCategoryFilter = false;
        if (targetLookupType != 14) {
            String catStr = filter.getCategory();
            if (catStr != null && !catStr.isEmpty() && !catStr.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES))) {
                hasCategoryFilter = true;
                ArrayList<String> categories = new ArrayList<>();
                boolean includeUnfiled = false;
                for (String c : catStr.split(";")) {
                    String trimmed = c.trim();
                    if (trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED))) {
                        includeUnfiled = true;
                    } else if (!trimmed.isEmpty() && !trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CATEGORIES))) {
                        categories.add(trimmed);
                    }
                }
                if (!categories.isEmpty() && includeUnfiled) {
                    where.append(" AND (s.categoryID IN (");
                    for (int i = 0; i < categories.size(); i++) {
                        if (i > 0) where.append(",");
                        where.append("?");
                        args.add(categories.get(i));
                    }
                    where.append(") OR s.categoryID IS NULL OR s.categoryID = '')");
                } else if (!categories.isEmpty()) {
                    where.append(" AND s.categoryID IN (");
                    for (int i = 0; i < categories.size(); i++) {
                        if (i > 0) where.append(",");
                        where.append("?");
                        args.add(categories.get(i));
                    }
                    where.append(")");
                } else if (includeUnfiled) {
                    where.append(" AND (s.categoryID IS NULL OR s.categoryID = '')");
                }
            }
        }

        // 6. Class criteria (if not target)
        boolean hasClassFilter = false;
        if (targetLookupType != 15) {
            String classStr = filter.getClassName();
            if (classStr != null && !classStr.isEmpty() && !classStr.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES))) {
                hasClassFilter = true;
                ArrayList<String> classes = new ArrayList<>();
                boolean includeUnfiled = false;
                for (String cl : classStr.split(";")) {
                    String trimmed = cl.trim();
                    if (trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED))) {
                        includeUnfiled = true;
                    } else if (!trimmed.isEmpty() && !trimmed.equals(SMMoney.getAppContext().getString(R.string.FILTERS_ALL_CLASSES))) {
                        classes.add(trimmed);
                    }
                }
                if (!classes.isEmpty() && includeUnfiled) {
                    where.append(" AND (s.classID IN (");
                    for (int i = 0; i < classes.size(); i++) {
                        if (i > 0) where.append(",");
                        where.append("?");
                        args.add(classes.get(i));
                    }
                    where.append(") OR s.classID IS NULL OR s.classID = '')");
                } else if (!classes.isEmpty()) {
                    where.append(" AND s.classID IN (");
                    for (int i = 0; i < classes.size(); i++) {
                        if (i > 0) where.append(",");
                        where.append("?");
                        args.add(classes.get(i));
                    }
                    where.append(")");
                } else if (includeUnfiled) {
                    where.append(" AND (s.classID IS NULL OR s.classID = '')");
                }
            }
        }

        boolean needSplits = targetIsSplit || hasCategoryFilter || hasClassFilter;

        String sql = buildGroupBySql(targetCol, where.toString(), needSplits);

        Cursor c = Database.rawQuery(sql, args.toArray(new String[0]));
        if (c != null) {
            while (c.moveToNext()) {
                String name = c.getString(0);
                int count = c.getInt(1);
                if (name != null && !name.trim().isEmpty() && count > 0) {
                    counts.put(name.trim(), count);
                }
            }
            c.close();
        }

        // For Category or Class, also count "Unfiled" (where categoryID / classID is null or empty)
        if (targetLookupType == 14 || targetLookupType == 15) {
            String unfiledSql = "SELECT COUNT(DISTINCT t.transactionID) FROM transactions t " +
                    "INNER JOIN accounts a ON t.accountID = a.accountID " +
                    "LEFT JOIN splits s ON t.transactionID = s.transactionID " +
                    "WHERE " + where + " AND (s.splitID IS NULL OR " + targetCol + " IS NULL OR " + targetCol + " = '')";

            Cursor unfiledC = Database.rawQuery(unfiledSql, args.toArray(new String[0]));
            if (unfiledC != null) {
                if (unfiledC.moveToFirst()) {
                    int unfiledCount = unfiledC.getInt(0);
                    if (unfiledCount > 0) {
                        counts.put(SMMoney.getAppContext().getString(R.string.FILTERS_UNFILED), unfiledCount);
                    }
                }
                unfiledC.close();
            }
        }

        return counts;
    }

    private static String buildGroupBySql(String targetCol, String where, boolean needSplits) {
        StringBuilder sql = new StringBuilder("SELECT ");
        sql.append(targetCol).append(", COUNT(DISTINCT t.transactionID) FROM transactions t ");
        sql.append("INNER JOIN accounts a ON t.accountID = a.accountID ");
        if (needSplits) {
            sql.append("LEFT JOIN splits s ON t.transactionID = s.transactionID ");
        }
        sql.append("WHERE ").append(where).append(" AND ").append(targetCol).append(" IS NOT NULL AND ").append(targetCol).append(" != '' ");
        sql.append("GROUP BY ").append(targetCol);
        return sql.toString();
    }
}
