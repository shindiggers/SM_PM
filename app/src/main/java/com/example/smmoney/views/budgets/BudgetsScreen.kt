package com.example.smmoney.views.budgets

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.records.CategoryClass
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    viewModel: BudgetViewModel,
    onNavigateToTransactions: (category: CategoryClass, periodRange: BudgetPeriodRange) -> Unit,
    onNavigateToEditBudget: (category: CategoryClass?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var showSortFilterSheet by remember { mutableStateOf(false) }
    var showPeriodSheet by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<CategoryClass?>(null) }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.GENERAL_BUDGETS)) },
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { showSortFilterSheet = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = stringResource(R.string.TRANSACTIONS_OPTIONS_SORTON)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToEditBudget(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.BUDGETS_NEW)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. Period Navigator Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousPeriod() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.BUDGET_PREV_PERIOD),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showPeriodSheet = true }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.periodRange?.formattedRange ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = uiState.periodRange?.formattedAnchorSummary ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = { viewModel.nextPeriod() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.BUDGET_NEXT_PERIOD),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // 2. Category Items List & Scrolling Summary Card
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp)
                ) {
                    // Summary Card (Scrolls with the list to maximize vertical screen space!)
                    item {
                        BudgetSummaryCardComponent(
                            summary = uiState.summary,
                            progressPercent = uiState.periodRange?.progressPercent ?: 0.0,
                            isCurrentPeriod = uiState.periodRange?.isCurrentPeriod ?: false,
                            showCents = uiState.showCents
                        )
                    }

                    // Income Section Card
                    item {
                        androidx.compose.material3.Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column {
                                BudgetSectionHeader(
                                    title = stringResource(R.string.BUDGETS_INCOME),
                                    itemCount = uiState.incomeItems.size,
                                    actual = uiState.incomeItems.sumOf { it.spent },
                                    budgeted = uiState.incomeItems.sumOf { it.budget },
                                    isExpanded = uiState.isIncomeExpanded,
                                    showCents = uiState.showCents,
                                    isIncome = true,
                                    onToggle = { viewModel.toggleIncomeExpanded() }
                                )
                                if (uiState.isIncomeExpanded) {
                                    uiState.incomeItems.forEach { item ->
                                        SwipeableBudgetItemRow(
                                            item = item,
                                            showCents = uiState.showCents,
                                            onClick = {
                                                uiState.periodRange?.let { range ->
                                                    onNavigateToTransactions(item.category, range)
                                                }
                                            },
                                            onEdit = { onNavigateToEditBudget(item.category) },
                                            onDelete = { categoryToDelete = item.category }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Expense Section Card
                    item {
                        androidx.compose.material3.Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column {
                                BudgetSectionHeader(
                                    title = stringResource(R.string.BUDGETS_EXPENSES),
                                    itemCount = uiState.expenseItems.size,
                                    actual = uiState.expenseItems.sumOf { it.spent },
                                    budgeted = uiState.expenseItems.sumOf { it.budget },
                                    isExpanded = uiState.isExpenseExpanded,
                                    showCents = uiState.showCents,
                                    isIncome = false,
                                    onToggle = { viewModel.toggleExpenseExpanded() }
                                )
                                if (uiState.isExpenseExpanded) {
                                    uiState.expenseItems.forEach { item ->
                                        SwipeableBudgetItemRow(
                                            item = item,
                                            showCents = uiState.showCents,
                                            onClick = {
                                                uiState.periodRange?.let { range ->
                                                    onNavigateToTransactions(item.category, range)
                                                }
                                            },
                                            onEdit = { onNavigateToEditBudget(item.category) },
                                            onDelete = { categoryToDelete = item.category }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Unbudgeted Section Card (Optional)
                    if (uiState.showUnbudgeted && uiState.unbudgetedItems.isNotEmpty()) {
                        item {
                            androidx.compose.material3.Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = androidx.compose.material3.CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column {
                                    BudgetSectionHeader(
                                        title = stringResource(R.string.BUDGETS_NONBUDGETED),
                                        itemCount = uiState.unbudgetedItems.size,
                                        actual = uiState.unbudgetedItems.sumOf { it.spent },
                                        budgeted = 0.0,
                                        isExpanded = uiState.isUnbudgetedExpanded,
                                        showCents = uiState.showCents,
                                        isIncome = false,
                                        onToggle = { viewModel.toggleUnbudgetedExpanded() }
                                    )
                                    if (uiState.isUnbudgetedExpanded) {
                                        uiState.unbudgetedItems.forEach { item ->
                                            SwipeableBudgetItemRow(
                                                item = item,
                                                showCents = uiState.showCents,
                                                onClick = {
                                                    uiState.periodRange?.let { range ->
                                                        onNavigateToTransactions(item.category, range)
                                                    }
                                                },
                                                onEdit = { onNavigateToEditBudget(item.category) },
                                                onDelete = { categoryToDelete = item.category }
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
    }

    // Sort & View Options Sheet
    if (showSortFilterSheet) {
        BudgetSortFilterBottomSheet(
            currentSortType = uiState.sortType,
            currentSortOrder = uiState.sortOrder,
            onDismissRequest = { showSortFilterSheet = false },
            onSortChanged = { type, order ->
                viewModel.setSort(type, order)
            },
            onPrefsChanged = {
                viewModel.loadData()
            }
        )
    }

    // Budget Period Sheet
    if (showPeriodSheet) {
        BudgetPeriodBottomSheet(
            currentPeriod = uiState.periodRange?.periodType ?: viewModel.getBudgetPeriod(),
            onDismissRequest = { showPeriodSheet = false },
            onPeriodChanged = { newPeriod ->
                viewModel.setBudgetPeriod(newPeriod)
            },
            onJumpToToday = {
                viewModel.goToToday()
            },
            onJumpToDate = { year, month, day ->
                viewModel.setDate(year, month, day)
            }
        )
    }

    // Delete Budget Confirmation Dialog
    categoryToDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text(stringResource(R.string.BUDGETCATEGORY_DELETE)) },
            text = { Text(stringResource(R.string.BUDGETCATEGORY_DELETE_BODY)) },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteBudget(cat, keepCategoryBudgetItems = false)
                    categoryToDelete = null
                }) {
                    Text(stringResource(R.string.BUDGETCATEGORY_DELETE_BUDGET))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.deleteBudget(cat, keepCategoryBudgetItems = true)
                    categoryToDelete = null
                }) {
                    Text(stringResource(R.string.BUDGETCATEGORY_DELETE_CATBUD))
                }
            }
        )
    }
}

@Composable
private fun BudgetSectionHeader(
    title: String,
    itemCount: Int,
    actual: Double,
    budgeted: Double,
    isExpanded: Boolean,
    showCents: Boolean,
    isIncome: Boolean,
    onToggle: () -> Unit
) {
    // For expenses/unbudgeted: actual is negative (e.g. -11474.0) while budget is positive/zero (e.g. 0.0).
    // The variance is budget - actual_spent_magnitude:
    // e.g. budget 0 - 11474 = -11474 (negative means over budget / behind).
    val actualMagnitude = abs(actual)
    val diff = if (isIncome) actual - budgeted else budgeted - actualMagnitude
    val ahead = diff >= 0
    val statusColors = com.example.smmoney.theme.getBudgetStatusColors()
    val headerPill = if (ahead) statusColors.aheadPill else statusColors.behindPill

    // Formatter based on the actual value's sign:
    // If negative (e.g. -400.0 or expense -2829.0), format with negative sign: -£400.00
    // If positive (e.g. 250.0), format as positive: £250.00
    // For expenses, actual is passed as negative (or positive magnitude); we ensure negative sign convention:
    fun formatSignedActual(v: Double): String {
        val magnitude = abs(v)
        val formatted = if (showCents) CurrencyExt.amountAsCurrency(magnitude) else CurrencyExt.amountAsCurrencyWithoutCents(magnitude)
        return if (!isIncome && magnitude > 0.0001) "-$formatted"
        else if (v < -0.0001) "-$formatted"
        else formatted
    }

    // For budgeted figures:
    // If isIncome, positive: £8,100
    // If isExpense, negative convention: -£894
    fun formatBudgetAmount(v: Double): String {
        val magnitude = abs(v)
        val formatted = if (showCents) CurrencyExt.amountAsCurrency(magnitude) else CurrencyExt.amountAsCurrencyWithoutCents(magnitude)
        return if (!isIncome && magnitude > 0.0001) "-$formatted" else formatted
    }

    fun formatDiff(v: Double): String {
        val magnitude = abs(v)
        return if (showCents) CurrencyExt.amountAsCurrency(magnitude) else CurrencyExt.amountAsCurrencyWithoutCents(magnitude)
    }

    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Left: "Actual" Header (top) + Actual Total (bottom)
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.BUDGET_LBL_ACTUAL),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = formatSignedActual(actual),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Center: Header Title + Chevron (Top) & "£x ahead" / "£x behind" (Bottom)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (itemCount > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.FORMAT_PARENTHESES, itemCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val statusText = if (ahead) {
                    stringResource(R.string.BUDGET_SUMMARY_AHEAD, formatDiff(diff))
                } else {
                    stringResource(R.string.BUDGET_SUMMARY_BEHIND, formatDiff(diff))
                }
                Spacer(modifier = Modifier.height(2.dp))
                androidx.compose.material3.Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = headerPill.containerColor,
                    border = headerPill.border
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = headerPill.textColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Right: "Budgeted" Header (top) + Budgeted Total (bottom)
            Column(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.BUDGET_LBL_BUDGETED),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = formatBudgetAmount(budgeted),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SwipeableBudgetItemRow(
    item: BudgetItem,
    showCents: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        when (dismissState.currentValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                onEdit()
                dismissState.snapTo(SwipeToDismissBoxValue.Settled)
            }
            SwipeToDismissBoxValue.EndToStart -> {
                onDelete()
                dismissState.snapTo(SwipeToDismissBoxValue.Settled)
            }
            SwipeToDismissBoxValue.Settled -> {}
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
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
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
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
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
        androidx.compose.material3.Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            BudgetItemRow(
                item = item,
                showCents = showCents,
                onClick = onClick
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

@Composable
private fun BudgetItemRow(
    item: BudgetItem,
    showCents: Boolean,
    onClick: () -> Unit
) {
    val isIncomeCategory = item.type == Enums.kCategoryIncome
    val ahead = item.variance >= 0

    // Dynamic label based on the sign of the actual balance:
    val inLabel = stringResource(R.string.BUDGET_ACTUAL_IN)
    val spentLabel = stringResource(R.string.BUDGET_ACTUAL_SPENT)
    val actualLabel = when {
        item.spent > 0.0001 -> inLabel
        item.spent < -0.0001 -> spentLabel
        else -> if (isIncomeCategory) inLabel else spentLabel
    }

    // Signed currency formatting reflecting the true positive/negative sign of the value
    fun formatSignedAmount(v: Double): String {
        val magnitude = abs(v)
        val formatted = if (showCents) CurrencyExt.amountAsCurrency(magnitude) else CurrencyExt.amountAsCurrencyWithoutCents(magnitude)
        return if (v < -0.0001) "-$formatted" else formatted
    }

    fun formatBudgetAmount(v: Double): String {
        val magnitude = abs(v)
        val formatted = if (showCents) CurrencyExt.amountAsCurrency(magnitude) else CurrencyExt.amountAsCurrencyWithoutCents(magnitude)
        return if (!isIncomeCategory && magnitude > 0.0001) "-$formatted" else formatted
    }

    fun formatDiff(v: Double): String {
        val magnitude = abs(v)
        return if (showCents) CurrencyExt.amountAsCurrency(magnitude) else CurrencyExt.amountAsCurrencyWithoutCents(magnitude)
    }

    val varText = if (ahead) {
        stringResource(R.string.BUDGET_SUMMARY_AHEAD, formatDiff(item.variance))
    } else {
        stringResource(R.string.BUDGET_SUMMARY_BEHIND, formatDiff(item.variance))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Line 1: Centered Category Name
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Line 2: In/Spent (LHS) • [ £x ahead/behind ] (Center) • Budget (RHS)
        val statusColors = com.example.smmoney.theme.getBudgetStatusColors()
        val pill = if (ahead) statusColors.aheadPill else statusColors.behindPill

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: In/Spent
            Text(
                text = "$actualLabel: ${formatSignedAmount(item.spent)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            // Center: Pill with border
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(8.dp),
                color = pill.containerColor,
                border = pill.border
            ) {
                Text(
                    text = varText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = pill.textColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // Right: Budget
            Text(
                text = stringResource(R.string.BUDGET_ITEM_BUDGET_LABEL, formatBudgetAmount(item.budget)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Progress bar with Theme Base + Two-Tone Residual (Green cushion / Red excess)
        val themeBaseColor = MaterialTheme.colorScheme.primary
        val greenCushionColor = statusColors.barAheadColor
        val redDeficitColor = statusColors.barBehindColor

        val spentMag = abs(item.spent)
        val budgetMag = abs(item.budget)
        val isNetRefundOnExpense = item.type == Enums.kCategoryExpense && item.spent > 0.0001
        val isNetPayoutOnIncome = item.type == Enums.kCategoryIncome && item.spent < -0.0001

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (budgetMag <= 0.0001) {
                // Unbudgeted or zero budget:
                if (item.spent < -0.0001) {
                    // Actual expenditure: solid red warning
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(redDeficitColor)
                    )
                } else if (item.spent > 0.0001) {
                    // Actual income/refund: solid green
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(greenCushionColor)
                    )
                }
            } else if (item.type == Enums.kCategoryExpense) {
                // ================= EXPENSES =================
                if (isNetRefundOnExpense || spentMag <= 0.0001) {
                    // Edge Case 1: Refund on expense (positive spent) or £0 spent
                    // 100% budget remaining intact -> Solid Green
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(greenCushionColor)
                    )
                } else if (spentMag < budgetMag) {
                    // Under budget: Background is Green (remaining headroom), Left is Theme Color (spent progress)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(greenCushionColor)
                    )
                    val ratio = (spentMag / budgetMag).toFloat().coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(5.dp)
                            .background(themeBaseColor)
                    )
                    // High-contrast 1.5dp separator line at the transition boundary
                    if (ratio in 0.02f..0.98f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(1.5.dp)
                                    .height(5.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }
                    }
                } else if (abs(spentMag - budgetMag) <= 0.0001) {
                    // Exactly at budget: 100% Theme Color
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(themeBaseColor)
                    )
                } else {
                    // Overspent: Total width = spent. Left is Theme Color (budgeted portion), Remainder is Red (excess)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(redDeficitColor)
                    )
                    val ratio = (budgetMag / spentMag).toFloat().coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(5.dp)
                            .background(themeBaseColor)
                    )
                    // High-contrast 1.5dp separator line at the transition boundary
                    if (ratio in 0.02f..0.98f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(1.5.dp)
                                    .height(5.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }
                    }
                }
            } else {
                // ================= INCOME =================
                if (isNetPayoutOnIncome || spentMag <= 0.0001) {
                    // Edge Case 2: Payout/repayment on income (negative spent) or £0 received
                    // Target has 0% progress and is in deficit -> 100% Solid Red
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(redDeficitColor)
                    )
                } else if (spentMag < budgetMag) {
                    // Behind target: Background is Red (shortfall), Left is Theme Color (collected so far)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(redDeficitColor)
                    )
                    val ratio = (spentMag / budgetMag).toFloat().coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(5.dp)
                            .background(themeBaseColor)
                    )
                    if (ratio in 0.02f..0.98f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(1.5.dp)
                                    .height(5.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }
                    }
                } else if (abs(spentMag - budgetMag) <= 0.0001) {
                    // Target met exactly: 100% Theme Color
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(themeBaseColor)
                    )
                } else {
                    // Exceeded target: Total width = received. Left is Theme Color (target), Remainder is Green (surplus)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(greenCushionColor)
                    )
                    val ratio = (budgetMag / spentMag).toFloat().coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(5.dp)
                            .background(themeBaseColor)
                    )
                    if (ratio in 0.02f..0.98f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(1.5.dp)
                                    .height(5.dp)
                                    .background(MaterialTheme.colorScheme.surface)
                            )
                        }
                    }
                }
            }
        }
    }
}
