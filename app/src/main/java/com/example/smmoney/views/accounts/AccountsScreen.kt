package com.example.smmoney.views.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import com.example.smmoney.views.accounts.components.QuickTransferBottomSheet
import com.example.smmoney.views.accounts.components.AccountViewOptionsBottomSheet
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import com.example.smmoney.theme.expenseOrNegative
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import com.example.smmoney.R
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.repositories.AccountItem
import com.example.smmoney.views.transactions.components.ComposeBalanceBar

sealed class AccountRowItemUi {
    abstract val key: String

    data class Header(val group: AccountGroupUi) : AccountRowItemUi() {
        override val key: String get() = "header_${group.prefKey}"
    }

    data class Account(val account: AccountItem) : AccountRowItemUi() {
        override val key: String get() = "account_${account.accountId}"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    viewModel: AccountsViewModel,
    onNavigateToAccountRegister: (accountName: String) -> Unit,
    onNavigateToEditAccount: (accountId: Int) -> Unit,
    onNavigateToAllTransactions: () -> Unit,
    onNavigateToRepeating: () -> Unit,
    onNavigateToFilters: () -> Unit,
    onNavigateToNewTransaction: () -> Unit,
    onNavigateToNewAccount: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }
    var accountToDelete by remember { mutableStateOf<AccountItem?>(null) }
    var resetSwipeMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    val quickTransferSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val viewOptionsSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    var isReorderMode by remember { mutableStateOf(false) }

    // Unified flattened items for smooth real-time drag reordering & cross-section type transitions
    var reorderList by remember { mutableStateOf<List<AccountRowItemUi>>(emptyList()) }
    var dragSnapshotList by remember { mutableStateOf<List<AccountRowItemUi>>(emptyList()) }
    var dragInitialType by remember { mutableIntStateOf(-1) }

    // Sync flattened list when not in reorder mode
    // If in reorder mode, update existing items with their newly refreshed Account records (such as updated type)
    // without resetting the user's manual reorder sequence!
    LaunchedEffect(uiState.accountGroups, uiState.allAccounts, uiState.isGroupByAccountType, isReorderMode) {
        if (!isReorderMode) {
            val items = mutableListOf<AccountRowItemUi>()
            if (uiState.isGroupByAccountType) {
                uiState.accountGroups.forEach { group ->
                    items.add(AccountRowItemUi.Header(group))
                    if (group.isExpanded) {
                        group.accounts.forEach { acct ->
                            items.add(AccountRowItemUi.Account(acct))
                        }
                    }
                }
            } else {
                uiState.allAccounts.forEach { acct ->
                    items.add(AccountRowItemUi.Account(acct))
                }
            }
            reorderList = items
        } else {
            // In reorder mode after an account type change or refresh:
            // Update the Account model in-place in reorderList so its .type reflects the newly confirmed type!
            val accountMap = uiState.allAccounts.associateBy { it.accountId }
            reorderList = reorderList.map { item ->
                if (item is AccountRowItemUi.Account) {
                    val freshAccount = accountMap[item.account.accountId] ?: item.account
                    item.copy(account = freshAccount)
                } else {
                    item
                }
            }
        }
    }

    val lazyListState = rememberLazyListState()
    val customScroller = sh.calvin.reorderable.rememberScroller(
        scrollableState = lazyListState,
        pixelAmountProvider = {
            // Calm, controlled glide speed
            (lazyListState.layoutInfo.viewportSize.height * 0.025f)
        }
    )
    val reorderableLazyListState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        // Tight threshold so auto-scroll only engages at the very physical edges of the viewport
        scrollThreshold = 28.dp,
        // Offset the bottom trigger zone so it triggers above the 88.dp balance bar padding
        scrollThresholdPadding = PaddingValues(bottom = 88.dp),
        scroller = customScroller
    ) { from, to ->
        val fromKey = from.key as? String ?: return@rememberReorderableLazyListState
        val toKey = to.key as? String ?: return@rememberReorderableLazyListState

        val fromIndex = reorderList.indexOfFirst { it.key == fromKey }
        val toIndex = reorderList.indexOfFirst { it.key == toKey }

        if (fromIndex != -1 && toIndex != -1 && fromIndex != toIndex) {
            // Boundary Guard: Do not allow moving an account above index 0 if index 0 is a Header
            if (toIndex == 0 && reorderList[0] is AccountRowItemUi.Header) {
                return@rememberReorderableLazyListState
            }
            val currentMutable = reorderList.toMutableList()
            val moved = currentMutable.removeAt(fromIndex)
            currentMutable.add(toIndex, moved)
            reorderList = currentMutable
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isReorderMode) "Reorder Accounts" else stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (isReorderMode) {
                        IconButton(onClick = {
                            // Finalize and persist new account ordering on Done
                            val orderedAccounts = reorderList.filterIsInstance<AccountRowItemUi.Account>().map { it.account }
                            viewModel.onAccountsReordered(orderedAccounts)
                            isReorderMode = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Done", tint = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        IconButton(onClick = { viewModel.setQuickTransferSheetVisible(true) }) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Quick Transfer")
                        }
                        IconButton(onClick = { viewModel.setViewOptionsSheetVisible(true) }) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "View Options",
                                tint = if (uiState.viewAccountsMode != Enums.kViewAccountsAll) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onNavigateToNewAccount) {
                            Icon(Icons.Default.Add, contentDescription = "Add Account")
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options")
                        }
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Reorder Accounts") },
                            leadingIcon = { Icon(Icons.Default.DragHandle, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                isReorderMode = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Quick Transfer") },
                            leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                viewModel.setQuickTransferSheetVisible(true)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Display Options") },
                            leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                viewModel.setViewOptionsSheetVisible(true)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.REPEATING_TRANSACTIONS)) },
                            leadingIcon = { Icon(Icons.Default.Repeat, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onNavigateToRepeating()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.TOOLS_FILTERS)) },
                            leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onNavigateToFilters()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.ALL_TRANSACTIONS)) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onNavigateToAllTransactions()
                            }
                        )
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
                balanceAmountStr = uiState.balanceBarTotals.formattedTotal,
                onPreviousBalanceType = { viewModel.previousBalanceType() },
                onNextBalanceType = { viewModel.nextBalanceType() },
                onBalanceTypeClicked = { viewModel.nextBalanceType() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToNewTransaction,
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
            if (uiState.isLoading && uiState.allAccounts.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = !reorderableLazyListState.isAnyItemDragging,
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    // Special Quick-Access Navigation Rows
                    if (uiState.showRepeatingRow) {
                        item {
                            SpecialNavigationRow(
                                title = stringResource(R.string.REPEATING_TRANSACTIONS),
                                icon = Icons.Default.Repeat,
                                onClick = onNavigateToRepeating
                            )
                        }
                    }

                    if (uiState.showFiltersRow) {
                        item {
                            SpecialNavigationRow(
                                title = stringResource(R.string.TOOLS_FILTERS),
                                icon = Icons.Default.FilterList,
                                onClick = onNavigateToFilters
                            )
                        }
                    }

                    item {
                        SpecialNavigationRow(
                            title = stringResource(R.string.ALL_TRANSACTIONS),
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            onClick = onNavigateToAllTransactions
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                            thickness = 1.dp
                        )
                    }

                    // Render unified list of items (Headers and Accounts)
                    // Uses battle-tested reorderable library with native hardware auto-scrolling
                    items(
                        items = reorderList,
                        key = { it.key }
                    ) { rowItem ->
                        ReorderableItem(
                            state = reorderableLazyListState,
                            key = rowItem.key,
                            enabled = isReorderMode && rowItem is AccountRowItemUi.Account
                        ) { isDragging ->
                            when (rowItem) {
                                is AccountRowItemUi.Header -> {
                                    AccountGroupHeader(
                                        group = rowItem.group,
                                        onToggleExpand = {
                                            viewModel.toggleSectionExpanded(rowItem.group.prefKey, rowItem.group.isExpanded)
                                        }
                                    )
                                }
                                is AccountRowItemUi.Account -> {
                                    val account = rowItem.account
                                    val resetCount = resetSwipeMap[account.accountId] ?: 0

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .zIndex(if (isDragging) 2f else 1f)
                                            .graphicsLayer {
                                                if (isDragging) {
                                                    shadowElevation = 12f
                                                    scaleX = 1.02f
                                                    scaleY = 1.02f
                                                    alpha = 0.95f
                                                }
                                            }
                                    ) {
                                        if (isReorderMode) {
                                            // Reorder Mode: Swiping disabled, native draggableHandle on the right
                                            AccountItemRow(
                                                account = account,
                                                balanceType = uiState.currentBalanceType,
                                                onClick = {},
                                                onInclusionToggled = { viewModel.toggleAccountInclusion(account) },
                                                isReorderMode = true,
                                                dragHandleModifier = Modifier.draggableHandle(
                                                    onDragStarted = {
                                                        dragSnapshotList = reorderList
                                                        dragInitialType = (reorderList.firstOrNull { it.key == rowItem.key } as? AccountRowItemUi.Account)?.account?.type ?: account.type
                                                    },
                                                    onDragStopped = {
                                                        val finalIndex = reorderList.indexOfFirst { it.key == rowItem.key }
                                                        if (finalIndex != -1) {
                                                            var detectedSectionType = -1
                                                            for (i in finalIndex downTo 0) {
                                                                val candidate = reorderList[i]
                                                                if (candidate is AccountRowItemUi.Header) {
                                                                    detectedSectionType = candidate.group.defaultType
                                                                    break
                                                                }
                                                            }

                                                            val currentAccount = (reorderList[finalIndex] as? AccountRowItemUi.Account)?.account ?: account
                                                            if (detectedSectionType != -1 && currentAccount.type != detectedSectionType) {
                                                                viewModel.setPendingTypeChange(currentAccount to detectedSectionType)
                                                            } else {
                                                                val orderedAccounts = reorderList.filterIsInstance<AccountRowItemUi.Account>().map { it.account }
                                                                viewModel.onAccountsReordered(orderedAccounts)
                                                            }
                                                        }
                                                        dragInitialType = -1
                                                    }
                                                )
                                            )
                                        } else {
                                            // Standard Mode: Swipe-to-edit / swipe-to-delete enabled, long-press row enters Reorder Mode
                                            SwipeableAccountRow(
                                                account = account,
                                                balanceType = uiState.currentBalanceType,
                                                resetCount = resetCount,
                                                accountToDelete = accountToDelete,
                                                onResetCompleted = {
                                                    val count = resetSwipeMap[account.accountId] ?: 0
                                                    resetSwipeMap = resetSwipeMap + (account.accountId to count + 1)
                                                },
                                                onClick = { onNavigateToAccountRegister(account.name) },
                                                onLongClick = { isReorderMode = true },
                                                onEdit = { onNavigateToEditAccount(account.accountId) },
                                                onDelete = { accountToDelete = account },
                                                onInclusionToggled = { viewModel.toggleAccountInclusion(account) }
                                            )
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
            }
        }
    }

    accountToDelete?.let { acct ->
        val onCancel = {
            accountToDelete = null
        }

        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text(stringResource(R.string.ACCOUNT_DELETE)) },
            text = { Text(stringResource(R.string.ACCOUNT_DELETE_BODY)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAccount(acct)
                        accountToDelete = null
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

    if (uiState.showQuickTransferSheet) {
        QuickTransferBottomSheet(
            sheetState = quickTransferSheetState,
            accounts = uiState.allAccounts,
            onDismissRequest = { viewModel.setQuickTransferSheetVisible(false) },
            onTransfer = { from, to, amount, date, memo ->
                viewModel.executeQuickTransfer(from, to, amount, date, memo)
            }
        )
    }

    if (uiState.showViewOptionsSheet) {
        AccountViewOptionsBottomSheet(
            sheetState = viewOptionsSheetState,
            currentMode = uiState.viewAccountsMode,
            onDismissRequest = { viewModel.setViewOptionsSheetVisible(false) },
            onSelectMode = { mode ->
                viewModel.setViewAccountsMode(mode)
            }
        )
    }

    uiState.pendingTypeChange?.let { (account, newType) ->
        val oldTypeName = account.typeName
        val newTypeName = when (newType) {
            1 -> stringResource(R.string.ACCOUNTSECTION_CASH)
            2 -> stringResource(R.string.ACCOUNTSECTION_CREDIT)
            3 -> stringResource(R.string.ACCOUNTSECTION_ASSETS)
            4 -> stringResource(R.string.ACCOUNTSECTION_LIABILITIES)
            5 -> stringResource(R.string.ACCOUNTSECTION_ONLINE)
            else -> stringResource(R.string.ACCOUNTSECTION_BANKS)
        }

        AlertDialog(
            onDismissRequest = {
                // Revert to snapshot order before the rejected cross-section drag
                if (dragSnapshotList.isNotEmpty()) {
                    reorderList = dragSnapshotList
                }
                viewModel.setPendingTypeChange(null)
            },
            title = { Text("Change Account Type?") },
            text = {
                Text("Do you want to change the account type for '${account.name}' from $oldTypeName to $newTypeName?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.confirmAccountTypeChange(account, newType)
                        // Immediately update reorderList in-memory so subsequent drags within this session recognize the new type!
                        reorderList = reorderList.map { item ->
                            if (item is AccountRowItemUi.Account && item.account.accountId == account.accountId) {
                                item.copy(account = item.account.copy(type = newType))
                            } else {
                                item
                            }
                        }
                        val orderedAccounts = reorderList.filterIsInstance<AccountRowItemUi.Account>().map { it.account }
                        viewModel.onAccountsReordered(orderedAccounts)
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_YES), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        // User rejected changing account type: revert the dragged account back to its previous section!
                        if (dragSnapshotList.isNotEmpty()) {
                            reorderList = dragSnapshotList
                        }
                        viewModel.setPendingTypeChange(null)
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_NO))
                }
            }
        )
    }
}

@Composable
private fun AccountGroupHeader(
    group: AccountGroupUi,
    onToggleExpand: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (group.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = group.groupTotalFormatted,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SwipeableAccountRow(
    account: AccountItem,
    balanceType: Int,
    resetCount: Int,
    accountToDelete: AccountItem?,
    onResetCompleted: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInclusionToggled: () -> Unit
) {
    val dismissState = key(account.accountId, resetCount) {
        rememberSwipeToDismissBoxState()
    }
    var hasRequestedDelete by remember(account.accountId, resetCount) { mutableStateOf(false) }

    LaunchedEffect(dismissState.settledValue) {
        when (dismissState.settledValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                onEdit()
                dismissState.reset()
                onResetCompleted()
            }
            SwipeToDismissBoxValue.EndToStart -> {
                hasRequestedDelete = true
                onDelete()
            }
            SwipeToDismissBoxValue.Settled -> {}
        }
    }

    // When dialog is dismissed without deleting, smoothly animate back to rest first!
    val isCancelled = hasRequestedDelete && accountToDelete == null &&
        (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart ||
            dismissState.settledValue == SwipeToDismissBoxValue.EndToStart)

    LaunchedEffect(isCancelled) {
        if (isCancelled) {
            hasRequestedDelete = false
            dismissState.reset() // Performs smooth spring animation back to rest
            onResetCompleted() // Then advances resetCount to recreate fresh Settled state
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val color = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Color(0xFF2E7D32) // Forest green for edit
                SwipeToDismissBoxValue.EndToStart -> Color(0xFFC62828) // Deep crimson red for delete
                else -> Color.Transparent
            }

            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                else -> Alignment.Center
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 24.dp),
                contentAlignment = alignment
            ) {
                if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.GENERAL_EDIT),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.GENERAL_EDIT),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.GENERAL_DELETE),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.GENERAL_DELETE),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    ) {
        AccountItemRow(
            account = account,
            balanceType = balanceType,
            onClick = onClick,
            onLongClick = onLongClick,
            onInclusionToggled = onInclusionToggled
        )
    }
}

/**
 * Account Item Row:
 * 1. Checkbox for 1-tap inclusion/exclusion in Net Worth / Balance Bar.
 * 2. Icon + Name + Subtitle (Type & Number).
 * 3. Formatted Balance in Account Currency and converted equivalent.
 * 4. Interactive Drag Handle when in Reorder Mode.
 */
@Composable
private fun AccountItemRow(
    account: AccountItem,
    balanceType: Int,
    onClick: () -> Unit,
    onInclusionToggled: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isReorderMode: Boolean = false,
    dragHandleModifier: Modifier = Modifier
) {
    val balance = when (balanceType) {
        Enums.kBalanceTypeCleared -> account.clearedBalance
        Enums.kBalanceTypeFuture -> account.futureBalance
        Enums.kBalanceTypeAvailableFunds -> account.availableFunds
        else -> account.currentBalance
    }

    val rowClickModifier = if (isReorderMode) {
        Modifier
    } else if (onLongClick != null) {
        Modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick
        )
    } else {
        Modifier.clickable(onClick = onClick)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(61.dp)
            .background(MaterialTheme.colorScheme.surface)
            .then(rowClickModifier)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Non-negotiable Checkbox for inclusion/exclusion from balance calculations
        Checkbox(
            checked = account.isIncludedInTotalWorth,
            onCheckedChange = { onInclusionToggled() },
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Account Type Icon
        val typeIcon = when (account.type) {
            1 -> Icons.Default.Payments
            2, 8 -> Icons.Default.CreditCard
            else -> Icons.Default.AccountBalance
        }

        Icon(
            imageVector = typeIcon,
            contentDescription = null,
            tint = if (account.isIncludedInTotalWorth) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Name and details
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = if (account.accountNumber.isNotBlank()) {
                "${account.typeName} • #${account.accountNumber}"
            } else {
                account.typeName
            }
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Balance
        val formattedBal = CurrencyExt.amountAsCurrency(balance, account.currencyCode)
        val isNegative = balance < 0
        Text(
            text = formattedBal,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isNegative) MaterialTheme.colorScheme.expenseOrNegative else MaterialTheme.colorScheme.onSurface
        )

        // Drag Handle (Shown exclusively in Reorder Mode)
        if (isReorderMode) {
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = dragHandleModifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag to reorder",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        thickness = 0.5.dp
    )
}

@Composable
private fun SpecialNavigationRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        thickness = 0.5.dp
    )
}
