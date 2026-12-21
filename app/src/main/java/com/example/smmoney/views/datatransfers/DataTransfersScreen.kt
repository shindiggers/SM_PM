package com.example.smmoney.views.datatransfers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.smmoney.R
import com.example.smmoney.database.AccountDB
import com.example.smmoney.importexport.DatabaseTriageResult
import com.example.smmoney.importexport.DetectedFileType
import com.example.smmoney.importexport.ExportConfig
import com.example.smmoney.importexport.ExportDateRange
import com.example.smmoney.importexport.ExportFormat
import com.example.smmoney.importexport.ExportStatus
import com.example.smmoney.importexport.ImportTriageResult
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Prefs
import com.example.smmoney.records.AccountClass
import java.util.Date
import java.util.GregorianCalendar

@Composable
fun DataTransfersScreen(
    onNavigateBack: () -> Unit,
    onNavigateToQifOptions: () -> Unit,
    onBackupDatabaseSave: () -> Unit,
    onBackupDatabaseShare: () -> Unit,
    onRestoreDatabasePick: () -> Unit,
    onExecuteRestoreDatabase: (String) -> Unit,
    pendingDatabaseTriage: DatabaseTriageResult?,
    onDismissDatabaseTriage: () -> Unit,
    onImportFilePick: () -> Unit,
    pendingImportTriage: ImportTriageResult?,
    onDismissImportTriage: () -> Unit,
    onExecuteImport: (tempFilePath: String, fileType: DetectedFileType, targetAccount: String?) -> Unit,
    onExportSaveToDevice: (ExportConfig) -> Unit,
    onExportShare: (ExportConfig) -> Unit
) {
    // Export configuration state
    var selectedFormat by remember { mutableStateOf(ExportFormat.CSV) }
    var allAccountsSelected by remember { mutableStateOf(true) }
    var selectedAccounts by remember { mutableStateOf(setOf<String>()) }
    var selectedDateRange by remember { mutableStateOf(ExportDateRange.ALL) }
    var customStartDate by remember { mutableStateOf<GregorianCalendar?>(null) }
    var customEndDate by remember { mutableStateOf<GregorianCalendar?>(null) }
    var selectedStatus by remember { mutableStateOf(ExportStatus.ALL) }

    // Dialogs
    var showAccountSelectorDialog by remember { mutableStateOf(false) }
    var showCustomDateRangeDialog by remember { mutableStateOf(false) }
    var showEncodingDialog by remember { mutableStateOf(false) }

    // Encoding preference
    var fileEncoding by remember {
        mutableStateOf(Prefs.getStringPref(Prefs.ENCODING).ifEmpty { "UTF-8" })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.TOOLS_FILETRANSFERS), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // ---------------------------------------------------------
            // 1. FULL DATABASE BACKUP & RESTORE
            // ---------------------------------------------------------
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.BACKUP_RESTORE_SECTION_TITLE),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.BACKUP_RESTORE_SECTION_DESC),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onBackupDatabaseSave,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.BACKUP_SAVE_BUTTON))
                        }
                        OutlinedButton(
                            onClick = onBackupDatabaseShare,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.BACKUP_SHARE_BUTTON))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRestoreDatabasePick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(imageVector = Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.RESTORE_DATABASE_BUTTON))
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ---------------------------------------------------------
            // 2. EXPORT DATA (CUSTOM SCOPE)
            // ---------------------------------------------------------
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.EXPORT_TRANSACTIONS_TITLE),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Format selector
                    Text(
                        text = stringResource(R.string.EXPORT_FORMAT_LABEL),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ExportFormat.entries.forEach { format ->
                            FilterChip(
                                selected = selectedFormat == format,
                                onClick = { selectedFormat = format },
                                label = { Text(format.displayName) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Account Scope
                    Text(
                        text = stringResource(R.string.EXPORT_ACCOUNTS_SCOPE_LABEL),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAccountSelectorDialog = true }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            val allAccountsLabel = stringResource(R.string.FILTERS_ALL_ACCOUNTS)
                            val noAccountsLabel = stringResource(R.string.EXPORT_ACCOUNTS_NONE_SELECTED)
                            val accountSummary = if (allAccountsSelected) {
                                allAccountsLabel
                            } else if (selectedAccounts.isEmpty()) {
                                noAccountsLabel
                            } else {
                                "${selectedAccounts.size} account(s) selected: " + selectedAccounts.joinToString(", ")
                            }
                            Text(text = accountSummary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = stringResource(R.string.EXPORT_ACCOUNTS_TAP_CUSTOMIZE), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // Date Range Scope
                    Text(
                        text = stringResource(R.string.EXPORT_DATE_RANGE_LABEL),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ExportDateRange.entries.forEach { range ->
                            val rangeLabel = when (range) {
                                ExportDateRange.ALL -> stringResource(R.string.FILTER_DATES_ALL)
                                ExportDateRange.THIS_MONTH -> stringResource(R.string.FILTER_DATES_THISMONTH)
                                ExportDateRange.LAST_MONTH -> stringResource(R.string.FILTER_DATES_LASTMONTH)
                                ExportDateRange.THIS_YEAR -> stringResource(R.string.FILTER_DATES_THISYEAR)
                                ExportDateRange.CUSTOM -> stringResource(R.string.FILTER_DATES_CUSTOM)
                            }
                            FilterChip(
                                selected = selectedDateRange == range,
                                onClick = {
                                    selectedDateRange = range
                                    if (range == ExportDateRange.CUSTOM) {
                                        showCustomDateRangeDialog = true
                                    }
                                },
                                label = {
                                    if (range == ExportDateRange.CUSTOM && customStartDate != null && customEndDate != null) {
                                        Text("${CalExt.descriptionWithShortDate(customStartDate)} - ${CalExt.descriptionWithShortDate(customEndDate)}")
                                    } else {
                                        Text(rangeLabel)
                                    }
                                }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // Status Scope
                    Text(
                        text = stringResource(R.string.EXPORT_STATUS_LABEL),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ExportStatus.entries.forEach { status ->
                            val statusLabel = when (status) {
                                ExportStatus.ALL -> stringResource(R.string.EXPORT_STATUS_ALL)
                                ExportStatus.CLEARED_ONLY -> stringResource(R.string.EXPORT_STATUS_CLEARED_ONLY)
                                ExportStatus.UNCLEARED_ONLY -> stringResource(R.string.EXPORT_STATUS_UNCLEARED_ONLY)
                            }
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(statusLabel) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Export Action Buttons
                    val currentExportConfig = ExportConfig(
                        format = selectedFormat,
                        allAccounts = allAccountsSelected,
                        selectedAccounts = selectedAccounts,
                        dateRange = selectedDateRange,
                        customStartDate = customStartDate,
                        customEndDate = customEndDate,
                        status = selectedStatus
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onExportSaveToDevice(currentExportConfig) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.EXPORT_SAVE_BUTTON))
                        }
                        OutlinedButton(
                            onClick = { onExportShare(currentExportConfig) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.EXPORT_SHARE_BUTTON))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ---------------------------------------------------------
            // 3. IMPORT TRANSACTIONS
            // ---------------------------------------------------------
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.IMPORT_TRANSACTIONS_TITLE),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.IMPORT_TRANSACTIONS_DESC),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onImportFilePick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.IMPORT_SELECT_FILE_BUTTON))
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ---------------------------------------------------------
            // 4. TRANSFER SETTINGS & ENCODING
            // ---------------------------------------------------------
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.TRANSFER_SETTINGS_TITLE),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Text Encoding Option
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEncodingDialog = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(stringResource(R.string.TRANSFER_SETTINGS_ENCODING_TITLE), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(2.dp))
                        val encodingSubtitle = when (fileEncoding) {
                            "UTF-8" -> stringResource(R.string.TRANSFER_SETTINGS_ENCODING_UTF8_SUB)
                            "ISO-8859-1" -> stringResource(R.string.TRANSFER_SETTINGS_ENCODING_LATIN1_SUB)
                            "UTF-16" -> "Unicode (UTF-16)"
                            else -> fileEncoding
                        }
                        Text(encodingSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    HorizontalDivider()

                    // QIF Format Options Navigation
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateToQifOptions)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(stringResource(R.string.QIFOPTIONS_TITLE), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(stringResource(R.string.TRANSFER_SETTINGS_QIF_DESC), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // -------------------------------------------------------------
    // DIALOGS & TRIAGE SHEETS
    // -------------------------------------------------------------

    // Account Multi-Select Bottom Sheet
    if (showAccountSelectorDialog) {
        AccountSelectorBottomSheet(
            allAccountsSelected = allAccountsSelected,
            selectedAccounts = selectedAccounts,
            onDismiss = { showAccountSelectorDialog = false },
            onConfirm = { isAll, accounts ->
                allAccountsSelected = isAll
                selectedAccounts = accounts
                showAccountSelectorDialog = false
            }
        )
    }

    // Custom Date Range Dialog
    if (showCustomDateRangeDialog) {
        CustomDateRangeDialog(
            initialStartDate = customStartDate ?: CalExt.beginningOfMonth(GregorianCalendar()),
            initialEndDate = customEndDate ?: CalExt.endOfMonth(GregorianCalendar()),
            onDismiss = { showCustomDateRangeDialog = false },
            onConfirm = { start, end ->
                customStartDate = start
                customEndDate = end
                showCustomDateRangeDialog = false
            }
        )
    }

    // Encoding Dialog
    if (showEncodingDialog) {
        val encodings = listOf(
            "UTF-8" to stringResource(R.string.TRANSFER_SETTINGS_ENCODING_UTF8_SUB),
            "ISO-8859-1" to stringResource(R.string.TRANSFER_SETTINGS_ENCODING_LATIN1_SUB),
            "UTF-16" to "Unicode (UTF-16)"
        )
        Dialog(onDismissRequest = { showEncodingDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.PREFERENCES_ENCODING), style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    encodings.forEach { (code, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    fileEncoding = code
                                    Prefs.setPref(Prefs.ENCODING, code)
                                    showEncodingDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = fileEncoding == code, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.align(Alignment.End)) {
                        TextButton(onClick = { showEncodingDialog = false }) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }

    // Database Restore Triage & Confirmation Dialog
    pendingDatabaseTriage?.let { triage ->
        when (triage) {
            is DatabaseTriageResult.Valid -> {
                AlertDialog(
                    onDismissRequest = onDismissDatabaseTriage,
                    icon = { Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    title = { Text("Restore Database?") },
                    text = {
                        Column {
                            Text(
                                text = stringResource(R.string.RESTORE_WARNING_MSG),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Detected Backup Details:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("• Accounts: ${triage.accountsCount}", style = MaterialTheme.typography.bodySmall)
                                    Text("• Transactions: ${triage.transactionsCount}", style = MaterialTheme.typography.bodySmall)
                                    if (triage.latestTransactionDate != null) {
                                        Text("• Latest Date: ${triage.latestTransactionDate}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("• Schema Version: v${triage.databaseVersion}", style = MaterialTheme.typography.bodySmall)
                                    if (triage.willMigrate) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            stringResource(R.string.RESTORE_MIGRATION_NOTE),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onExecuteRestoreDatabase(triage.tempFilePath)
                                onDismissDatabaseTriage()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(stringResource(R.string.RESTORE_ACTION_CONFIRM))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onDismissDatabaseTriage) {
                            Text(stringResource(R.string.GENERAL_CANCEL))
                        }
                    }
                )
            }
            is DatabaseTriageResult.Invalid -> {
                AlertDialog(
                    onDismissRequest = onDismissDatabaseTriage,
                    icon = { Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    title = { Text(stringResource(R.string.RESTORE_CANNOT_TITLE)) },
                    text = { Text(triage.reason, style = MaterialTheme.typography.bodyMedium) },
                    confirmButton = {
                        Button(onClick = onDismissDatabaseTriage) {
                            Text(stringResource(R.string.GENERAL_OK))
                        }
                    }
                )
            }
        }
    }

    // Import File Triage & Confirmation Dialog
    pendingImportTriage?.let { triage ->
        when (triage) {
            is ImportTriageResult.Success -> {
                var selectedTargetAccount by remember {
                    mutableStateOf(triage.suggestedAccountName ?: "")
                }
                AlertDialog(
                    onDismissRequest = onDismissImportTriage,
                    icon = { Icon(imageVector = Icons.Default.FileUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    title = { Text(stringResource(R.string.IMPORT_CONFIRM_TITLE)) },
                    text = {
                        Column {
                            Text("Detected Format: ${triage.fileType.displayName}", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Estimated Records: ~${triage.estimatedRecordsCount}", style = MaterialTheme.typography.bodyMedium)
                            if (triage.suggestedAccountName != null) {
                                Text("File Account: ${triage.suggestedAccountName}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Sample Lines:", style = MaterialTheme.typography.labelSmall)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    triage.sampleHeadersOrLines.take(3).forEach { line ->
                                        Text(line, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onExecuteImport(triage.tempFilePath, triage.fileType, selectedTargetAccount.ifEmpty { null })
                                onDismissImportTriage()
                            }
                        ) {
                            Text(stringResource(R.string.IMPORT_CONFIRM_ACTION))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onDismissImportTriage) {
                            Text(stringResource(R.string.GENERAL_CANCEL))
                        }
                    }
                )
            }
            is ImportTriageResult.Error -> {
                AlertDialog(
                    onDismissRequest = onDismissImportTriage,
                    icon = { Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    title = { Text(stringResource(R.string.IMPORT_ERROR_TITLE)) },
                    text = { Text(triage.message, style = MaterialTheme.typography.bodyMedium) },
                    confirmButton = {
                        Button(onClick = onDismissImportTriage) {
                            Text(stringResource(R.string.GENERAL_OK))
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountSelectorBottomSheet(
    allAccountsSelected: Boolean,
    selectedAccounts: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (all: Boolean, accounts: Set<String>) -> Unit
) {
    var isAll by remember { mutableStateOf(allAccountsSelected) }
    var currentSelection by remember { mutableStateOf(selectedAccounts) }
    var hideZeroAccounts by remember { mutableStateOf(false) }

    val allAccountsList = remember {
        AccountDB.queryOnViewType(0) ?: arrayListOf<AccountClass>()
    }

    val displayedAccounts = remember(hideZeroAccounts, allAccountsList) {
        if (!hideZeroAccounts) {
            allAccountsList
        } else {
            allAccountsList.filter { kotlin.math.abs(it.balanceCurrent()) > 0.005 }
        }
    }

    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.SELECT_ACCOUNTS_DIALOG_TITLE),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Option 1: All Accounts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAll = true }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = isAll, onClick = { isAll = true })
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.FILTERS_ALL_ACCOUNTS),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Option 2: Select Specific Accounts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAll = false }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = !isAll, onClick = { isAll = false })
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.SELECT_SPECIFIC_ACCOUNTS_OPTION),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (!isAll) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Toggle & Quick Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.HIDE_ZERO_BALANCE_ACCOUNTS),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = hideZeroAccounts,
                        onCheckedChange = { hideZeroAccounts = it }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            currentSelection = displayedAccounts.map { it.account }.toSet()
                        }
                    ) {
                        Text("Select All", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(
                        onClick = {
                            currentSelection = emptySet()
                        }
                    ) {
                        Text("Clear", style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Scrollable account checklist with comfortable height
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    displayedAccounts.forEach { account ->
                        val name = account.account
                        val isChecked = currentSelection.contains(name)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentSelection = if (isChecked) {
                                        currentSelection - name
                                    } else {
                                        currentSelection + name
                                    }
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = null // Click handled by parent Row for smooth touch target
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onConfirm(isAll, currentSelection)
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            }
        }
    }
}

@Composable
private fun CustomDateRangeDialog(
    initialStartDate: GregorianCalendar,
    initialEndDate: GregorianCalendar,
    onDismiss: () -> Unit,
    onConfirm: (start: GregorianCalendar, end: GregorianCalendar) -> Unit
) {
    var startDate by remember { mutableStateOf(initialStartDate) }
    var endDate by remember { mutableStateOf(initialEndDate) }
    var activePicker by remember { mutableStateOf<String?>(null) } // "START" or "END"

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.CUSTOM_DATE_RANGE_TITLE),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Start Date Box
                Text(stringResource(R.string.START_DATE_LABEL), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activePicker = "START" }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(CalExt.descriptionWithMediumDate(startDate), style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(stringResource(R.string.CHANGE_DATE_ACTION), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // End Date Box
                Text(stringResource(R.string.END_DATE_LABEL), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activePicker = "END" }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(CalExt.descriptionWithMediumDate(endDate), style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(stringResource(R.string.CHANGE_DATE_ACTION), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.GENERAL_CANCEL))
                    }
                    Button(
                        onClick = {
                            if (startDate.after(endDate)) {
                                onConfirm(endDate, startDate)
                            } else {
                                onConfirm(startDate, endDate)
                            }
                        }
                    ) {
                        Text(stringResource(R.string.GENERAL_APPLY))
                    }
                }
            }
        }
    }

    // Modal Single Date Picker for Start or End date
    activePicker?.let { target ->
        val initialCal = if (target == "START") startDate else endDate
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialCal.timeInMillis
        )
        DatePickerDialog(
            onDismissRequest = { activePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val selectedCal = GregorianCalendar().apply { time = Date(millis) }
                            if (target == "START") {
                                startDate = selectedCal
                            } else {
                                endDate = selectedCal
                            }
                        }
                        activePicker = null
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_OK))
                }
            },
            dismissButton = {
                TextButton(onClick = { activePicker = null }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = {
                    Text(
                        text = if (target == "START") stringResource(R.string.SELECT_START_DATE_TITLE) else stringResource(R.string.SELECT_END_DATE_TITLE),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 12.dp)
                    )
                }
            )
        }
    }
}
