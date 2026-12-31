package com.example.smmoney.views.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.repositories.TransactionRegisterItem
import com.example.smmoney.views.transactions.components.AdjustBalanceDialog
import com.example.smmoney.views.transactions.components.ComposeBalanceBar
import com.example.smmoney.views.transactions.components.FutureBalanceBottomSheet
import com.example.smmoney.views.transactions.components.RegisterExportDialog
import com.example.smmoney.views.transactions.components.RegisterSortDialog
import com.example.smmoney.views.transactions.components.RegisterToolsBottomSheet
import com.example.smmoney.views.transactions.components.SplitsPeekDialog
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import com.example.smmoney.theme.expenseOrNegative
import com.example.smmoney.theme.incomeOrPositive
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionRegisterScreen(
    viewModel: TransactionRegisterViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEditTransaction: (transactionId: Int) -> Unit,
    onNavigateToCreateTransaction: (accountName: String?) -> Unit,
    onNavigateToDuplicateTransaction: (transactionId: Int, overrideDateMillis: Long?) -> Unit = { _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()
    var transactionToDelete by remember { mutableStateOf<TransactionRegisterItem?>(null) }
    var transactionToDuplicate by remember { mutableStateOf<TransactionRegisterItem?>(null) }
    var ghostTransactionActionTarget by remember { mutableStateOf<TransactionRegisterItem?>(null) }
    var showCustomDatePickerForDuplicate by remember { mutableStateOf(false) }
    var resetSwipeMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    var showToolsSheet by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showGoToDatePicker by remember { mutableStateOf(false) }
    var showAdjustBalanceDialog by remember { mutableStateOf(false) }
    var showMarkAllClearedConfirmation by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showRollupConfirmation by remember { mutableStateOf(false) }
    var transactionForSplitsPeek by remember { mutableStateOf<TransactionRegisterItem?>(null) }
    val toolsSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val futureSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (uiState.isSearchActive) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            placeholder = { Text(stringResource(R.string.BUDGET_SEARCH_ACCOUNTS_HINT)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = uiState.title,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setSearchActive(!uiState.isSearchActive) }) {
                        Icon(
                            imageVector = if (uiState.isSearchActive) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (uiState.isSearchActive) "Close Search" else "Search"
                        )
                    }
                    if (!uiState.isSearchActive) {
                        IconButton(onClick = { showSortDialog = true }) {
                            Icon(Icons.Default.SwapVert, contentDescription = "Sort Register")
                        }
                        IconButton(onClick = { showToolsSheet = true }) {
                            Icon(Icons.Default.Tune, contentDescription = "Register Tools")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            ComposeBalanceBar(
                currentBalanceType = uiState.currentBalanceType,
                balanceAmountStr = uiState.balanceAmountFormatted,
                onPreviousBalanceType = { viewModel.previousBalanceType() },
                onNextBalanceType = { viewModel.nextBalanceType() },
                onBalanceTypeClicked = { viewModel.onBalanceBarCenterClicked() },
                applyNavigationBarsPadding = true
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToCreateTransaction(uiState.accountName) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading && uiState.transactions.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.transactions.isEmpty()) {
                Text(
                    text = "No transactions found",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(
                        items = uiState.transactions,
                        key = { if (it.isProjected) "proj_${it.repeatingScheduleId}_${it.date.timeInMillis}" else it.transactionId }
                    ) { item ->
                        val resetCount = resetSwipeMap[item.transactionId] ?: 0
                        val dismissState = key(item.transactionId, resetCount) {
                            rememberSwipeToDismissBoxState()
                        }
                        var hasRequestedAction by remember(item.transactionId, resetCount) { mutableStateOf(false) }

                        LaunchedEffect(dismissState.settledValue) {
                            when (dismissState.settledValue) {
                                SwipeToDismissBoxValue.EndToStart -> {
                                    hasRequestedAction = true
                                    transactionToDelete = item
                                }
                                SwipeToDismissBoxValue.StartToEnd -> {
                                    hasRequestedAction = true
                                    transactionToDuplicate = item
                                }
                                SwipeToDismissBoxValue.Settled -> {}
                            }
                        }

                        // When user cancels action or after dialog closes, animate the row smoothly back to normal position,
                        // and only AFTER the slide-back animation finishes, advance resetSwipeMap
                        // so that gestures and settled state are cleanly re-initialized for the next swipe.
                        val isItemResetNeeded = hasRequestedAction &&
                            transactionToDelete == null &&
                            transactionToDuplicate == null &&
                            !showCustomDatePickerForDuplicate &&
                            (dismissState.currentValue != SwipeToDismissBoxValue.Settled ||
                                dismissState.settledValue != SwipeToDismissBoxValue.Settled)

                        LaunchedEffect(isItemResetNeeded) {
                            if (isItemResetNeeded) {
                                hasRequestedAction = false
                                dismissState.reset() // Performs smooth spring animation back to rest!
                                val currentCount = resetSwipeMap[item.transactionId] ?: 0
                                resetSwipeMap = resetSwipeMap + (item.transactionId to currentCount + 1)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {
                            if (item.isProjected) {
                                GhostTransactionRow(
                                    item = item,
                                    showRunningBalance = uiState.showRunningBalance,
                                    onClick = { ghostTransactionActionTarget = item },
                                    onPostClick = { viewModel.postProjectedTransaction(item) }
                                )
                            } else {
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = true,
                                    enableDismissFromEndToStart = true,
                                    backgroundContent = {
                                        val direction = dismissState.dismissDirection
                                        val isDuplicating = direction == SwipeToDismissBoxValue.StartToEnd
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    if (isDuplicating) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.error
                                                )
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = if (isDuplicating) Alignment.CenterStart else Alignment.CenterEnd
                                        ) {
                                            if (isDuplicating) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.ContentCopy,
                                                        contentDescription = "Duplicate",
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Duplicate",
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = MaterialTheme.colorScheme.onError
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    TransactionRow(
                                        item = item,
                                        showRunningBalance = uiState.showRunningBalance,
                                        onClick = { onNavigateToEditTransaction(item.transactionId) },
                                        onClearedToggled = { viewModel.toggleTransactionCleared(item) },
                                        isSplitsPeekOpen = transactionForSplitsPeek?.transactionId == item.transactionId,
                                        onSplitsPeekClick = { transactionForSplitsPeek = item },
                                        onDismissSplitsPeek = { transactionForSplitsPeek = null }
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 6.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }
    }

    transactionToDelete?.let { tx ->
        val onCancel = {
            transactionToDelete = null
        }

        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text(stringResource(R.string.GENERAL_DELETE)) },
            text = { Text("Are you sure you want to delete this transaction for ${tx.payee.ifEmpty { tx.category }}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(tx)
                        transactionToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DELETE), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }

    // Duplicate Transaction Dialog (Keep old date / Use today's date / Pick custom date)
    transactionToDuplicate?.let { tx ->
        if (!showCustomDatePickerForDuplicate) {
            AlertDialog(
                onDismissRequest = { transactionToDuplicate = null },
                title = { Text(stringResource(R.string.DUPLICATE_TRANSACTION_TITLE)) },
                text = {
                    Column {
                        Text("Select a date for the duplicated transaction:")
                        Spacer(modifier = Modifier.height(16.dp))

                        // Option 1: Use Today's Date
                        Surface(
                            onClick = {
                                val txId = tx.transactionId
                                transactionToDuplicate = null
                                onNavigateToDuplicateTransaction(txId, System.currentTimeMillis())
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.DUPLICATE_TRANSACTION_PRESENT_TIME),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Option 2: Keep Original Date
                        Surface(
                            onClick = {
                                val txId = tx.transactionId
                                transactionToDuplicate = null
                                onNavigateToDuplicateTransaction(txId, null) // Keeps original date
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.DUPLICATE_TRANSACTION_EXISTING_TIME),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Option 3: Pick Custom Date
                        Surface(
                            onClick = {
                                showCustomDatePickerForDuplicate = true
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Pick Custom Date...",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { transactionToDuplicate = null }) {
                        Text(stringResource(R.string.GENERAL_CANCEL))
                    }
                }
            )
        } else {
            // Material 3 DatePickerDialog for Custom Date
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = tx.date.timeInMillis
            )
            DatePickerDialog(
                onDismissRequest = {
                    showCustomDatePickerForDuplicate = false
                    transactionToDuplicate = null
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val selectedMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                            val txId = tx.transactionId
                            showCustomDatePickerForDuplicate = false
                            transactionToDuplicate = null
                            onNavigateToDuplicateTransaction(txId, selectedMillis)
                        }
                    ) {
                        Text(stringResource(R.string.GENERAL_DONE))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCustomDatePickerForDuplicate = false
                            transactionToDuplicate = null
                        }
                    ) {
                        Text(stringResource(R.string.GENERAL_CANCEL))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }

    // Register Tools Bottom Sheet
    if (showToolsSheet) {
        RegisterToolsBottomSheet(
            sheetState = toolsSheetState,
            accountName = uiState.accountName,
            onDismissRequest = { showToolsSheet = false },
            onSortClick = { showSortDialog = true },
            onGoToDateClick = { showGoToDatePicker = true },
            onAdjustBalanceClick = { showAdjustBalanceDialog = true },
            onMarkAllClearedClick = { showMarkAllClearedConfirmation = true },
            onExportClick = { showExportDialog = true },
            onRollupClick = { showRollupConfirmation = true }
        )
    }

    // Go to Date Picker
    if (showGoToDatePicker) {
        val goToDateState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showGoToDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedMillis = goToDateState.selectedDateMillis ?: System.currentTimeMillis()
                        showGoToDatePicker = false
                        // Find closest transaction item on or before this date
                        val targetIndex = uiState.transactions.indexOfFirst {
                            it.date.timeInMillis <= pickedMillis
                        }.let { if (it >= 0) it else 0 }
                        if (uiState.transactions.isNotEmpty()) {
                            coroutineScope.launch {
                                listState.animateScrollToItem(targetIndex)
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoToDatePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            DatePicker(state = goToDateState)
        }
    }

    // Sort Register Dialog
    if (showSortDialog) {
        RegisterSortDialog(
            currentSortField = uiState.sortField,
            isDescending = uiState.isSortDescending,
            onDismissRequest = { showSortDialog = false },
            onApplySort = { field, isDesc ->
                viewModel.setSort(field, isDesc)
            }
        )
    }

    // Mark All Cleared Confirmation Dialog
    if (showMarkAllClearedConfirmation) {
        AlertDialog(
            onDismissRequest = { showMarkAllClearedConfirmation = false },
            title = { Text(stringResource(R.string.TOOLS_MARKCLEARED)) },
            text = { Text("Are you sure you want to mark all visible transactions as cleared?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.markAllAsCleared()
                        showMarkAllClearedConfirmation = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_OK))
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkAllClearedConfirmation = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }

    // Adjust Balance Dialog
    if (showAdjustBalanceDialog) {
        AdjustBalanceDialog(
            accountName = uiState.accountName ?: "Account",
            currencyCode = uiState.currencyCode,
            onDismissRequest = { showAdjustBalanceDialog = false },
            onConfirmAdjustment = { statementBal, onlyCleared ->
                viewModel.applyBalanceAdjustment(statementBal, onlyCleared)
            }
        )
    }

    // Export Dialog (CSV / QIF)
    if (showExportDialog) {
        RegisterExportDialog(
            accountName = uiState.accountName,
            onDismissRequest = { showExportDialog = false }
        )
    }

    // Rollup Confirmation Dialog
    if (showRollupConfirmation) {
        AlertDialog(
            onDismissRequest = { showRollupConfirmation = false },
            title = {
                Text(
                    text = "Rollup Transactions",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Rollup will permanently compress ${uiState.transactions.size} visible transactions into summary records.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "⚠️ What will be affected:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "• Historical Reporting & Charts: Periodic reports AND CHARTS (monthly/annual net worth & cash flow timelines) before this date will no longer reflect past trends. All category totals will be stamped on one single date.\n• Details Lost: Individual payees, check numbers, notes, classes, and receipt photos will be permanently deleted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "✓ What is preserved:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "• Overall and Cleared account balances.\n• All-time category totals (consolidated as splits).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "This action CANNOT be undone.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.rollupTransactions()
                        showRollupConfirmation = false
                    }
                ) {
                    Text("Rollup & Compress", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRollupConfirmation = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }

    if (uiState.showFutureBalanceSheet) {
        FutureBalanceBottomSheet(
            sheetState = futureSheetState,
            onDismissRequest = { viewModel.setFutureBalanceSheetVisible(false) },
            onConfigChanged = {
                viewModel.refresh()
            }
        )
    }

    ghostTransactionActionTarget?.let { ghostTx ->
        AlertDialog(
            onDismissRequest = { ghostTransactionActionTarget = null },
            title = { Text(stringResource(R.string.SCHEDULED_TRANSACTION_TITLE)) },
            text = {
                Column {
                    Text(
                        text = "Projected repeating occurrence on ${ghostTx.formattedDate}:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${ghostTx.payee.ifEmpty { ghostTx.category }} — ${CurrencyExt.amountAsCurrency(ghostTx.subTotal, ghostTx.accountCurrency)}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.postProjectedTransaction(ghostTx)
                        ghostTransactionActionTarget = null
                    }
                ) {
                    Text(stringResource(R.string.SCHEDULED_POST_NOW), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            viewModel.deleteRepeatingSeries(ghostTx)
                            ghostTransactionActionTarget = null
                        }
                    ) {
                        Text(stringResource(R.string.SCHEDULED_DELETE_SERIES), color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(
                        onClick = {
                            viewModel.skipProjectedOccurrence(ghostTx)
                            ghostTransactionActionTarget = null
                        }
                    ) {
                        Text(stringResource(R.string.SCHEDULED_SKIP_OCCURRENCE))
                    }
                }
            }
        )
    }
}

/**
 * Distinct, beautiful Material 3 styling for Projected / Ghost Repeating Transactions.
 * - Exactly 61.dp row height (168 physical pixels at 2.75x density).
 * - Subtle tertiary tint & 85% opacity to convey unposted status.
 * - "SCHEDULED" badge.
 * - 1-tap inline "Post" button when canPostNow == true.
 */
@Composable
private fun GhostTransactionRow(
    item: TransactionRegisterItem,
    showRunningBalance: Boolean,
    onClick: () -> Unit,
    onPostClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Slot (exactly 36.dp wide + 6.dp spacer = 42.dp total):
        // Replaces the 36.dp Checkbox on normal rows with a 36.dp "Post" button or placeholder
        if (item.canPostNow) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onPostClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Post",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        } else {
            // Empty spacer occupying exact 36.dp to maintain identical alignment for subsequent unposted items
            Spacer(modifier = Modifier.size(36.dp))
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Date Column: Compact Date & Scheduled Pill Badge (68.dp wide, vertically aligned with normal rows)
        Column(
            modifier = Modifier.width(68.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.formattedDate,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFFF9800)
            )
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFFF9800).copy(alpha = 0.15f))
                    .padding(horizontal = 4.dp, vertical = 0.5.dp)
            ) {
                Text(
                    text = "SCHEDULED",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Center Column: Payee & Italicized Category / Repeating Info
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            val displayName = when {
                item.isTransfer && !item.transferToAccount.isNullOrBlank() -> "<${item.transferToAccount}>"
                item.payee.isNotBlank() -> item.payee
                else -> item.category.ifEmpty { "Projected Transaction" }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.EventRepeat,
                    contentDescription = "Projected Repeating",
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(14.dp)
                )
            }

            val subtitle = when {
                item.category.isNotBlank() && item.className.isNotBlank() -> "${item.category}/${item.className}"
                item.category.isNotBlank() -> item.category
                item.memo.isNotBlank() -> item.memo
                else -> "Projected Repeating"
            }

            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right Column: Signed Projected Amount & Forward Running Balance
        val isNegative = !item.isDeposit || item.subTotal < 0
        val amountColor = if (isNegative) {
            MaterialTheme.colorScheme.expenseOrNegative.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.incomeOrPositive.copy(alpha = 0.85f)
        }

        val signedAmountVal = if (isNegative) -kotlin.math.abs(item.subTotal) else kotlin.math.abs(item.subTotal)
        val formattedAmount = CurrencyExt.amountAsCurrency(signedAmountVal, item.accountCurrency)
        val formattedRunningBalance = CurrencyExt.amountAsCurrency(item.runningBalance, item.accountCurrency)

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = formattedAmount,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )

            if (showRunningBalance) {
                Text(
                    text = formattedRunningBalance,
                    fontSize = 11.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Clean, compact transaction row satisfying:
 * 1. Compact 'yy' date on EVERY row (no grouped date divider banners).
 * 2. Instant inline checkbox for Cleared status (cleared = reconciled).
 * 3. Fast scanability with 2-line structure.
 */
@Composable
private fun TransactionRow(
    item: TransactionRegisterItem,
    showRunningBalance: Boolean,
    onClick: () -> Unit,
    onClearedToggled: () -> Unit,
    isSplitsPeekOpen: Boolean = false,
    onSplitsPeekClick: () -> Unit = {},
    onDismissSplitsPeek: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(61.dp)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Non-negotiable Checkbox for 1-tap inline clearing
        Checkbox(
            checked = item.isCleared,
            onCheckedChange = { onClearedToggled() },
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Left Column: Compact Date ('yy', e.g. 22/12/26) & Check / ID Number
        Column(
            modifier = Modifier.width(68.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.formattedDate,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.checkNumber.ifEmpty { item.formattedTime },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Center Column: Payee (Row 1) & Category / Memo (Row 2)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            val displayName = when {
                item.isTransfer && !item.transferToAccount.isNullOrBlank() -> "<${item.transferToAccount}>"
                item.payee.isNotBlank() -> item.payee
                else -> item.category.ifEmpty { "Transaction" }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (item.isRepeating) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = "Repeating",
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            if (item.isSplit) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable(onClick = onSplitsPeekClick)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "Split ▾",
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        if (isSplitsPeekOpen) {
                            SplitsPeekDialog(
                                item = item,
                                onDismissRequest = onDismissSplitsPeek
                            )
                        }
                    }

                    if (item.category.isNotBlank()) {
                        Text(
                            text = item.category,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                val subtitle = when {
                    item.category.isNotBlank() && item.className.isNotBlank() -> "${item.category}/${item.className}"
                    item.category.isNotBlank() -> item.category
                    item.memo.isNotBlank() -> item.memo
                    else -> ""
                }

                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        val isForeign = item.exchangeRate > 0 && item.exchangeRate != 1.0 && !item.currencyCode.equals(item.accountCurrency, ignoreCase = true)

        // Subordinated FX Column: Foreign Amount (Row 1) & FX Rate (Row 2), right-aligned
        if (isForeign) {
            Spacer(modifier = Modifier.width(10.dp))
            val foreignSymbol = java.util.Currency.getInstance(item.currencyCode)?.symbol ?: item.currencyCode
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$foreignSymbol${String.format(Locale.US, "%.2f", item.amount)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1
                )
                Text(
                    text = "@ ${String.format(Locale.US, "%.3f", item.exchangeRate)}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Right Column: Home Account Currency Amount (Row 1) & Running Balance (Row 2)
        // Expenses/Withdrawals are negative amounts in Red; Deposits/Incomes are positive in Green
        val isNegative = !item.isDeposit || item.subTotal < 0
        val amountColor = if (isNegative) {
            MaterialTheme.colorScheme.expenseOrNegative
        } else {
            MaterialTheme.colorScheme.incomeOrPositive
        }

        // Ensure proper signed currency display:
        // - Withdrawals show with negative sign (e.g. -$45.00)
        // - Deposits show positive (e.g. $45.00)
        val signedAmountVal = if (isNegative) -kotlin.math.abs(item.subTotal) else kotlin.math.abs(item.subTotal)
        val formattedAmount = CurrencyExt.amountAsCurrency(signedAmountVal, item.accountCurrency)
        val formattedRunningBalance = CurrencyExt.amountAsCurrency(item.runningBalance, item.accountCurrency)

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = formattedAmount,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )

            if (showRunningBalance) {
                Text(
                    text = formattedRunningBalance,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 1
                )
            }
        }
    }
}
