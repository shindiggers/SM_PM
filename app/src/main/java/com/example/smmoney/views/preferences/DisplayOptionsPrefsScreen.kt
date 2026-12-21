package com.example.smmoney.views.preferences

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.database.Database
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.misc.Prefs
import com.example.smmoney.views.LaunchActivity
import com.example.smmoney.views.budgets.BudgetAccountsSelectionActivity
import com.example.smmoney.views.budgets.BudgetCategoriesSelectionActivity
import com.example.smmoney.views.preferences.components.PreferenceCard
import com.example.smmoney.views.preferences.components.PreferenceClickRow
import com.example.smmoney.views.preferences.components.PreferenceDivider
import com.example.smmoney.views.preferences.components.PreferenceGroupHeader
import com.example.smmoney.views.preferences.components.PreferenceListRow
import com.example.smmoney.views.preferences.components.PreferenceScaffold
import com.example.smmoney.views.preferences.components.PreferenceSwitchRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect

@Composable
fun DisplayOptionsPrefsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Appearance",
        stringResource(R.string.GENERAL_ACCOUNTS),
        stringResource(R.string.PREFS_VIEWOPTIONS_REGISTER),
        stringResource(R.string.EDIT_TRANSACTION_TITLE),
        stringResource(R.string.GENERAL_BUDGETS) + " & " + stringResource(R.string.GENERAL_REPORTS)
    )

    // Theme state
    var themeColor by remember {
        val t = Prefs.getStringPref(Prefs.THEME_COLOR)
        mutableStateOf(t.ifBlank { "Black" })
    }
    var showThemeRestartDialog by remember { mutableStateOf(false) }

    val themeEntries = listOf(
        stringResource(R.string.THEME_COLOR_BLACK),
        stringResource(R.string.THEME_COLOR_BLUE),
        stringResource(R.string.THEME_COLOR_GREEN),
        stringResource(R.string.THEME_COLOR_PURPLE),
        stringResource(R.string.THEME_COLOR_GRAY),
        stringResource(R.string.THEME_COLOR_COFFEE),
        stringResource(R.string.THEME_COLOR_RUBY),
        stringResource(R.string.THEME_COLOR_WHITE)
    )

    // Accounts Display State
    var groupByAccountType by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.GROUPBYACCOUNTTYPE, false)) }
    var allTransactions by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.ALLTRANSACTIONS, true)) }
    var filters by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.FILTERS, false)) }
    var repeatingTransactions by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.REPEATINGTRANSACTIONS, true)) }
    var balanceBarUnified by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BALANCEBARUNIFIED, true)) }

    // Register Display State
    var regId by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_ID_FIELD, true)) }
    var regCategory by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_CATEGORY_FIELD, true)) }
    var regDate by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_DATE_FIELD, true)) }
    var regMemo by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_NOTES_FIELD, false)) }
    var regClass by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_CLASS_FIELD, false)) }
    var regCurrentBalance by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_RUNNING_FIELD, true)) }
    var regTruncateId by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_TRUNCATE_ID, true)) }
    var regForeignAmount by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_FOREIGNAMOUNT, false)) }

    // Edit Transaction Display State
    var editUseLastDate by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.USE_LAST_DATE, false)) }
    var editAutoFill by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.AUTO_FILL, false)) }
    var editAutoSuggest by remember { mutableStateOf(Prefs.getBooleanPref("prefsautosuggest", false)) }
    var editShowTime by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.SHOWTIME, false)) }
    var editTransToAndTo by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_SHOW_TRANSTOANDTO_FIELD, false)) }
    var editCategory by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_CATEGORY_FIELD, true)) }
    var editCatAbovePayee by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.CAT_ABOVE_PAYEE, false)) }
    var editId by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_ID_FIELD, true)) }
    var editCleared by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_CLEARED_FIELD, true)) }
    var editMemo by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_MEMO_FIELD, true)) }
    var editClass by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.EDITTRANSACTION_SHOW_CLASS_FIELD, true)) }
    var editUnlinkId by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.TRANSACTIONS_UNLINK_ID_FIELD, true)) }

    // Budgets & Reports State
    var budgetShowCents by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETSHOWCENTS, false)) }
    var budgetShowUnbudgeted by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETSHOWUNBUDGETED, false)) }
    var budgetIncludeUnbudgeted by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETINCLUDEUNBUDGETED, false)) }
    var budgetHideZeros by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETHIDEZEROSACTUALS, false)) }
    var budgetIncludeTransfers by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETINCLUDETRANSFERS, false)) }
    var reportsGroupSubcat by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.REPORTS_GROUPSUBCATEGORIES, true)) }
    var showSummaryCharts by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.SHOWSUMMARYCHARTS, false)) }

    // Live counts for Category and Account inclusion
    var categoryScopeCount by remember { mutableStateOf<String?>(null) }
    var accountScopeCount by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex == 4) {
            withContext(Dispatchers.IO) {
                var catInc = 0
                var catTot = 0
                val catCursor = Database.rawQuery("SELECT includeInBudgets FROM categories WHERE deleted=0 AND category != ''", null)
                catCursor?.use {
                    while (it.moveToNext()) {
                        catTot++
                        val inc = if (it.isNull(0)) 1 else it.getInt(0)
                        if (inc == 1) catInc++
                    }
                }

                var accInc = 0
                var accTot = 0
                val accCursor = Database.rawQuery("SELECT includeInBudgets FROM accounts WHERE deleted=0 AND account != ''", null)
                accCursor?.use {
                    while (it.moveToNext()) {
                        accTot++
                        val inc = if (it.isNull(0)) 1 else it.getInt(0)
                        if (inc == 1) accInc++
                    }
                }

                withContext(Dispatchers.Main) {
                    categoryScopeCount = "$catInc of $catTot"
                    accountScopeCount = "$accInc of $accTot"
                }
            }
        }
    }

    PreferenceScaffold(
        title = stringResource(R.string.PREFS_VIEWOPTIONS),
        onBack = onBack
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(text = title) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                when (selectedTabIndex) {
                    0 -> { // Appearance & Theme
                        PreferenceGroupHeader(title = "App Theme & Styling")
                        PreferenceCard {
                            PreferenceListRow(
                                icon = Icons.Default.ColorLens,
                                title = stringResource(R.string.INAPPPURCHASES_THEMESTITLE),
                                entries = themeEntries,
                                entryValues = themeEntries,
                                selectedValue = themeColor,
                                onValueSelected = { selected ->
                                    themeColor = selected
                                    Prefs.setPref(Prefs.THEME_COLOR, selected)
                                    PocketMoneyThemes.setTheme(selected)
                                    showThemeRestartDialog = true
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                icon = Icons.Default.AccountBalance,
                                title = stringResource(R.string.SAVE_BALANCES_BAR_UNIFIED),
                                subtitle = "Show unified total balance across accounts",
                                checked = balanceBarUnified,
                                onCheckedChange = { checked ->
                                    balanceBarUnified = checked
                                    Prefs.setPref(Prefs.BALANCEBARUNIFIED, checked)
                                }
                            )
                        }
                    }

                    1 -> { // Accounts Screen Display
                        PreferenceGroupHeader(title = stringResource(R.string.GENERAL_ACCOUNTS))
                        PreferenceCard {
                            PreferenceSwitchRow(
                                title = stringResource(R.string.SHOW_SECTIONS),
                                subtitle = "Group accounts by type (Bank, Credit Card, Cash, etc.)",
                                checked = groupByAccountType,
                                onCheckedChange = { checked ->
                                    groupByAccountType = checked
                                    Prefs.setPref(Prefs.GROUPBYACCOUNTTYPE, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.ALL_TRANSACTIONS),
                                subtitle = "Display 'All Transactions' row on accounts screen",
                                checked = allTransactions,
                                onCheckedChange = { checked ->
                                    allTransactions = checked
                                    Prefs.setPref(Prefs.ALLTRANSACTIONS, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.TOOLS_FILTERS),
                                subtitle = "Show filter toggle toolbar on accounts list",
                                checked = filters,
                                onCheckedChange = { checked ->
                                    filters = checked
                                    Prefs.setPref(Prefs.FILTERS, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.REPEATING_TRANSACTIONS),
                                subtitle = "Show repeating transactions row on accounts list",
                                checked = repeatingTransactions,
                                onCheckedChange = { checked ->
                                    repeatingTransactions = checked
                                    Prefs.setPref(Prefs.REPEATINGTRANSACTIONS, checked)
                                }
                            )
                        }
                    }

                    2 -> { // Transaction Register Display
                        PreferenceGroupHeader(title = stringResource(R.string.PREFS_VIEWOPTIONS_REGISTER))
                        PreferenceCard {
                            PreferenceSwitchRow(
                                title = stringResource(R.string.SHOW_BALANCES_CURRENT),
                                subtitle = "Display running balance column in transaction register",
                                checked = regCurrentBalance,
                                onCheckedChange = { checked ->
                                    regCurrentBalance = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_RUNNING_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_DATE),
                                checked = regDate,
                                onCheckedChange = { checked ->
                                    regDate = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_DATE_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_CATEGORY),
                                checked = regCategory,
                                onCheckedChange = { checked ->
                                    regCategory = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_CATEGORY_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_NOTE),
                                checked = regMemo,
                                onCheckedChange = { checked ->
                                    regMemo = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_NOTES_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_CLASS),
                                checked = regClass,
                                onCheckedChange = { checked ->
                                    regClass = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_CLASS_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_ID),
                                checked = regId,
                                onCheckedChange = { checked ->
                                    regId = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_ID_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.TRUNCATE_ID),
                                subtitle = "Shorten transaction ID numbers in the register row",
                                checked = regTruncateId,
                                onCheckedChange = { checked ->
                                    regTruncateId = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_TRUNCATE_ID, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.EXCHANGERATE_WORKSHEET_FOREIGNAMOUNT),
                                subtitle = "Show foreign transaction amounts if applicable",
                                checked = regForeignAmount,
                                onCheckedChange = { checked ->
                                    regForeignAmount = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_FOREIGNAMOUNT, checked)
                                }
                            )
                        }
                    }

                    3 -> { // Edit Transaction Fields
                        PreferenceGroupHeader(title = "Data Entry & Behavior")
                        PreferenceCard {
                            PreferenceSwitchRow(
                                title = stringResource(R.string.PREFERENCES_USE_LAST_DATE),
                                subtitle = "Default new transactions to date of last entered item",
                                checked = editUseLastDate,
                                onCheckedChange = { checked ->
                                    editUseLastDate = checked
                                    Prefs.setPref(Prefs.USE_LAST_DATE, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.PREFERENCES_AUTOFILL),
                                subtitle = "Auto-fill transaction fields based on previous payee match",
                                checked = editAutoFill,
                                onCheckedChange = { checked ->
                                    editAutoFill = checked
                                    Prefs.setPref(Prefs.AUTO_FILL, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.PREFERENCES_AUTOSUGGEST),
                                subtitle = "Suggest values while typing into fields",
                                checked = editAutoSuggest,
                                onCheckedChange = { checked ->
                                    editAutoSuggest = checked
                                    Prefs.setPref("prefsautosuggest", checked)
                                }
                            )
                        }

                        PreferenceGroupHeader(title = stringResource(R.string.TRANSACTIONS_OPTIONS_SHOW))
                        PreferenceCard {
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_CATEGORY),
                                checked = editCategory,
                                onCheckedChange = { checked ->
                                    editCategory = checked
                                    Prefs.setPref(Prefs.EDITTRANSACTION_SHOW_CATEGORY_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.PREFERENCES_CAT_ABOVE_PAYEE),
                                checked = editCatAbovePayee,
                                onCheckedChange = { checked ->
                                    editCatAbovePayee = checked
                                    Prefs.setPref(Prefs.CAT_ABOVE_PAYEE, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_TIME),
                                checked = editShowTime,
                                onCheckedChange = { checked ->
                                    editShowTime = checked
                                    Prefs.setPref(Prefs.SHOWTIME, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.TRANSACTIONS_OPTIONS_TRANSTOANDTO),
                                checked = editTransToAndTo,
                                onCheckedChange = { checked ->
                                    editTransToAndTo = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_SHOW_TRANSTOANDTO_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_ID),
                                checked = editId,
                                onCheckedChange = { checked ->
                                    editId = checked
                                    Prefs.setPref(Prefs.EDITTRANSACTION_SHOW_ID_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_CLEARED),
                                checked = editCleared,
                                onCheckedChange = { checked ->
                                    editCleared = checked
                                    Prefs.setPref(Prefs.EDITTRANSACTION_SHOW_CLEARED_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_NOTE),
                                checked = editMemo,
                                onCheckedChange = { checked ->
                                    editMemo = checked
                                    Prefs.setPref(Prefs.EDITTRANSACTION_SHOW_MEMO_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.GENERAL_CLASS),
                                checked = editClass,
                                onCheckedChange = { checked ->
                                    editClass = checked
                                    Prefs.setPref(Prefs.EDITTRANSACTION_SHOW_CLASS_FIELD, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.TRANSACTIONS_OPTIONS_UNLINKID),
                                checked = editUnlinkId,
                                onCheckedChange = { checked ->
                                    editUnlinkId = checked
                                    Prefs.setPref(Prefs.TRANSACTIONS_UNLINK_ID_FIELD, checked)
                                }
                            )
                        }
                    }

                    4 -> { // Budgets & Reports Display
                        PreferenceGroupHeader(title = stringResource(R.string.GENERAL_BUDGETS))
                        PreferenceCard {
                            PreferenceClickRow(
                                title = "Categories in Budgets",
                                subtitle = categoryScopeCount ?: "Select which categories are tracked in budgets",
                                onClick = {
                                    context.startActivity(Intent(context, BudgetCategoriesSelectionActivity::class.java))
                                }
                            )
                            PreferenceDivider()
                            PreferenceClickRow(
                                title = "Accounts in Budgets",
                                subtitle = accountScopeCount ?: "Select which accounts contribute to budget spending",
                                onClick = {
                                    context.startActivity(Intent(context, BudgetAccountsSelectionActivity::class.java))
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.BUDGET_SHOWCENTS),
                                subtitle = "Show decimal precision in budget amounts",
                                checked = budgetShowCents,
                                onCheckedChange = { checked ->
                                    budgetShowCents = checked
                                    Prefs.setPref(Prefs.BUDGETSHOWCENTS, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.BUDGET_SHOWUNBUDGETED),
                                subtitle = stringResource(R.string.BUDGET_SHOW_UNBUDGETED_SUMMARY),
                                checked = budgetShowUnbudgeted,
                                onCheckedChange = { checked ->
                                    budgetShowUnbudgeted = checked
                                    Prefs.setPref(Prefs.BUDGETSHOWUNBUDGETED, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.BUDGET_INCLUDEUNBUDGETED),
                                subtitle = stringResource(R.string.BUDGET_INCLUDE_UNBUDGETED_SUMMARY),
                                checked = budgetIncludeUnbudgeted,
                                onCheckedChange = { checked ->
                                    budgetIncludeUnbudgeted = checked
                                    Prefs.setPref(Prefs.BUDGETINCLUDEUNBUDGETED, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.BUDGETS_HIDEZEROACTUALS),
                                subtitle = "Hide budgeted items when actual spend is zero",
                                checked = budgetHideZeros,
                                onCheckedChange = { checked ->
                                    budgetHideZeros = checked
                                    Prefs.setPref(Prefs.BUDGETHIDEZEROSACTUALS, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.BUDGETS_INCLUDETRANSFER),
                                subtitle = "Include transfers in budget calculations",
                                checked = budgetIncludeTransfers,
                                onCheckedChange = { checked ->
                                    budgetIncludeTransfers = checked
                                    Prefs.setPref(Prefs.BUDGETINCLUDETRANSFERS, checked)
                                }
                            )
                        }

                        PreferenceGroupHeader(title = stringResource(R.string.GENERAL_REPORTS))
                        PreferenceCard {
                            PreferenceSwitchRow(
                                title = stringResource(R.string.REPORTS_GROUP_SUBCATEGORIES),
                                subtitle = "Group child subcategories together in report totals",
                                checked = reportsGroupSubcat,
                                onCheckedChange = { checked ->
                                    reportsGroupSubcat = checked
                                    Prefs.setPref(Prefs.REPORTS_GROUPSUBCATEGORIES, checked)
                                }
                            )
                            PreferenceDivider()
                            PreferenceSwitchRow(
                                title = stringResource(R.string.SHOW_CHARTS),
                                subtitle = "Display summary visual charts in reports",
                                checked = showSummaryCharts,
                                onCheckedChange = { checked ->
                                    showSummaryCharts = checked
                                    Prefs.setPref(Prefs.SHOWSUMMARYCHARTS, checked)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showThemeRestartDialog) {
        AlertDialog(
            onDismissRequest = { showThemeRestartDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = { Text(text = stringResource(R.string.GENERAL_RELAUNCH_APP)) },
            text = { Text(text = stringResource(R.string.GENERAL_RELAUNCH_APP_THEME)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val i = Intent(context, LaunchActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        context.startActivity(i)
                        showThemeRestartDialog = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_QUIT))
                }
            },
            dismissButton = {
                TextButton(onClick = { showThemeRestartDialog = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }
}
