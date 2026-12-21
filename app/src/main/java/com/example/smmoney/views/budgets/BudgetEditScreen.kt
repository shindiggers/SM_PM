package com.example.smmoney.views.budgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import java.util.Calendar
import java.util.GregorianCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditScreen(
    viewModel: BudgetEditViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    var showIntervalSheet by remember { mutableStateOf(false) }
    var editingSegment by remember { mutableStateOf<BudgetScheduleSegment?>(null) }
    var pendingPlan by remember { mutableStateOf<Pair<BudgetAdjustmentPlan, () -> Unit>?>(null) }
    var segmentToDelete by remember { mutableStateOf<BudgetScheduleSegment?>(null) }
    var showDiscardConfirmDialog by remember { mutableStateOf(false) }

    fun handleBackAttempt() {
        if (viewModel.hasGenuineUnsavedChanges()) {
            showDiscardConfirmDialog = true
        } else {
            onNavigateBack()
        }
    }

    // Intercept system back gestures and back button presses
    androidx.activity.compose.BackHandler {
        handleBackAttempt()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.BUDGETS_EDIT_TITLE)) },
                navigationIcon = {
                    IconButton(onClick = { handleBackAttempt() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.checkAndSave() }) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = stringResource(R.string.GENERAL_SAVE)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Settings Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Category Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Category Name Field
                    var showLockedCategoryInfoDialog by remember { mutableStateOf(false) }

                    if (uiState.isEditingExistingCategory) {
                        // Option 3: Leading Lock icon indicates locked; Trailing 'i' in a circle for info
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLockedCategoryInfoDialog = true }
                        ) {
                            OutlinedTextField(
                                value = uiState.categoryName,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(R.string.GENERAL_CATEGORY)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Category Locked",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showLockedCategoryInfoDialog = true }) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Category Info",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (showLockedCategoryInfoDialog) {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            AlertDialog(
                                onDismissRequest = { showLockedCategoryInfoDialog = false },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                title = {
                                    Text(
                                        text = stringResource(R.string.BUDGET_CATEGORY_LOCKED_TITLE),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(R.string.BUDGET_CATEGORY_LOCKED_BODY),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                confirmButton = {
                                    Button(onClick = {
                                        showLockedCategoryInfoDialog = false
                                        val intent = android.content.Intent(
                                            context,
                                            com.example.smmoney.views.lookups.ManagedListActivity::class.java
                                        ).apply {
                                            putExtra("type", com.example.smmoney.views.lookups.LookupsListActivity.FILTER_CATEGORIES)
                                        }
                                        context.startActivity(intent)
                                    }) {
                                        Text(stringResource(R.string.BUDGET_OPEN_CATEGORIES))
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showLockedCategoryInfoDialog = false }) {
                                        Text(stringResource(R.string.BUDGET_GOT_IT))
                                    }
                                }
                            )
                        }
                    } else {
                        // When creating a new budget: fully editable with suggestions and clear button
                        var isCategoryFocused by remember { mutableStateOf(false) }
                        val matchingCategories = remember(uiState.categoryName, uiState.availableCategoryNames) {
                            val q = uiState.categoryName.trim()
                            if (q.isEmpty()) {
                                uiState.availableCategoryNames
                            } else {
                                uiState.availableCategoryNames.filter {
                                    it.contains(q, ignoreCase = true)
                                }
                            }
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = uiState.categoryName,
                                onValueChange = {
                                    viewModel.onCategoryNameChanged(it)
                                    isCategoryFocused = true
                                },
                                label = { Text(stringResource(R.string.GENERAL_CATEGORY)) },
                                isError = uiState.nameError != null,
                                supportingText = uiState.nameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                                trailingIcon = {
                                    if (uiState.categoryName.isNotEmpty()) {
                                        IconButton(onClick = {
                                            viewModel.onCategoryNameChanged("")
                                            isCategoryFocused = true
                                        }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear Category")
                                        }
                                    } else {
                                        IconButton(onClick = { isCategoryFocused = !isCategoryFocused }) {
                                            Icon(
                                                if (isCategoryFocused) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = "Show categories"
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Smooth M3 Card container underneath that stays open while typing
                            if (isCategoryFocused && matchingCategories.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 200.dp)
                                ) {
                                    androidx.compose.foundation.lazy.LazyColumn(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(matchingCategories.size) { index ->
                                            val catName = matchingCategories[index]
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.onCategoryNameChanged(catName)
                                                        isCategoryFocused = false
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = catName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            if (index < matchingCategories.size - 1) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Budget Type: Modern Material 3 Segmented Toggle (Expense vs Income)
                    Text(
                        text = "Type",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isExpense = uiState.budgetType == Enums.kCategoryExpense
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isExpense) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { viewModel.setBudgetType(Enums.kCategoryExpense) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(R.string.BUDGETS_EXPENSES),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isExpense) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (!isExpense) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { viewModel.setBudgetType(Enums.kCategoryIncome) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(R.string.BUDGETS_INCOME),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (!isExpense) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3. Budget Frequency (Period Selector with M3 Dropdown Sheet)
                    var showPeriodPickerSheet by remember { mutableStateOf(false) }
                    val periodLabels = listOf(
                        Enums.kBudgetPeriodMonth to stringResource(R.string.REPEATING_FREQUENCY_MONTHLY),
                        Enums.kBudgetPeriodBiweekly to stringResource(R.string.BUDGETS_BIWEEKLY),
                        Enums.kBudgetPeriod4Weeks to stringResource(R.string.BUDGETS_4WEEKS),
                        Enums.kBudgetPeriodWeek to stringResource(R.string.REPEATING_FREQUENCY_WEEKLY),
                        Enums.kBudgetPeriodQuarter to stringResource(R.string.REPEATING_FREQUENCY_QUARTERLY),
                        Enums.kBudgetPeriodHalfYear to stringResource(R.string.BUDGETS_HALFYEAR),
                        Enums.kBudgetPeriodYear to stringResource(R.string.REPEATING_FREQUENCY_YEARLY),
                        Enums.kBudgetPeriodBimonthly to stringResource(R.string.BUDGETS_BIMONTHLY),
                        Enums.kBudgetPeriodDay to stringResource(R.string.REPEATING_FREQUENCY_DAILY)
                    )
                    val selectedLabel = periodLabels.firstOrNull { it.first == uiState.budgetPeriod }?.second
                        ?: stringResource(R.string.REPEATING_FREQUENCY_MONTHLY)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPeriodPickerSheet = true }
                    ) {
                        OutlinedTextField(
                            value = selectedLabel,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false, // Disables text field focus handling so parent Box receives all touch events
                            label = { Text(stringResource(R.string.BUDGET_FREQUENCY_LABEL)) },
                            trailingIcon = {
                                Icon(Icons.Default.ExpandMore, contentDescription = null)
                            },
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (showPeriodPickerSheet) {
                        androidx.compose.material3.ModalBottomSheet(
                            onDismissRequest = { showPeriodPickerSheet = false }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .padding(bottom = 28.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.BUDGET_SELECT_FREQUENCY),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    androidx.compose.foundation.lazy.LazyColumn(
                                        modifier = Modifier.heightIn(max = 340.dp)
                                    ) {
                                        items(periodLabels.size) { idx ->
                                            val (period, label) = periodLabels[idx]
                                            val isSelected = period == uiState.budgetPeriod
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.setBudgetPeriod(period)
                                                        showPeriodPickerSheet = false
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            if (idx < periodLabels.size - 1) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Advanced Category Options Section (Collapsible)
                    var isAdvancedExpanded by remember { mutableStateOf(false) }

                    HorizontalDivider(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAdvancedExpanded = !isAdvancedExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.BUDGET_ADVANCED_OPTIONS),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (isAdvancedExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (isAdvancedExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. Exclude from Budgets Toggle (Opt-out)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleIncludeInBudgets() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.BUDGET_EXCLUDE_LABEL),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = stringResource(R.string.BUDGET_EXCLUDE_EXPLANATION),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = !uiState.includeInBudgets,
                                    onCheckedChange = { viewModel.toggleIncludeInBudgets() }
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // 2. Roll Up Subcategories Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleIncludeSubcategories() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.BUDGET_ROLLUP_SUB_LABEL),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = stringResource(R.string.BUDGET_ROLLUP_SUB_EXPLANATION),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = uiState.includeSubcategories,
                                    onCheckedChange = { viewModel.toggleIncludeSubcategories() }
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            // 3. Rollover Unspent Balance Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleRollover() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.BUDGET_ROLLOVER_LABEL),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = stringResource(R.string.BUDGET_ROLLOVER_DESC),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = uiState.rollover,
                                    onCheckedChange = { viewModel.toggleRollover() }
                                )
                            }
                        }
                    }
                }
            }

            // Budget Schedule Intervals Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.BUDGETS_SCHEDULE_TITLE),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                editingSegment = null
                                showIntervalSheet = true
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.BUDGETS_ADD_INTERVAL))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    fun formatShortDate(cal: GregorianCalendar): String {
                        val d = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
                        val m = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.MONTH) + 1)
                        val y = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.YEAR) % 100)
                        return "$d/$m/$y"
                    }

                    fun periodShortSuffix(period: Int): String {
                        return when (period) {
                            Enums.kBudgetPeriodMonth -> "/ mo"
                            Enums.kBudgetPeriodWeek -> "/ wk"
                            Enums.kBudgetPeriodBiweekly -> "/ 2-wk"
                            Enums.kBudgetPeriod4Weeks -> "/ 4-wk"
                            Enums.kBudgetPeriodQuarter -> "/ qtr"
                            Enums.kBudgetPeriodHalfYear -> "/ half-yr"
                            Enums.kBudgetPeriodYear -> "/ yr"
                            Enums.kBudgetPeriodBimonthly -> "/ 2-mo"
                            Enums.kBudgetPeriodDay -> "/ day"
                            else -> "/ mo"
                        }
                    }

                    if (uiState.segments.isEmpty()) {
                        Text(
                            text = stringResource(R.string.BUDGETS_INACTIVE_GAP),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.segments.forEach { segment ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            editingSegment = segment
                                            showIntervalSheet = true
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left: Dates & Status Badges
                                        Column(modifier = Modifier.weight(1f)) {
                                            val ongoingStr = stringResource(R.string.BUDGETS_ONGOING)
                                            val dateRangeStr = if (segment.isOngoing) {
                                                "${formatShortDate(segment.fromDate)} → $ongoingStr"
                                            } else {
                                                val toStr = segment.toDate?.let { formatShortDate(it) } ?: ""
                                                "${formatShortDate(segment.fromDate)} → $toStr"
                                            }
                                            Text(
                                                text = dateRangeStr,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val statusText = if (segment.isOngoing) {
                                                    stringResource(R.string.BUDGET_STATUS_ACTIVE)
                                                } else {
                                                    stringResource(R.string.BUDGET_STATUS_COMPLETED)
                                                }
                                                val statusColor = if (segment.isOngoing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                Text(
                                                    text = statusText,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                    color = statusColor
                                                )
                                                if (segment.resetRollover) {
                                                    Text(
                                                        text = " " + stringResource(R.string.BUDGET_STATUS_RESET_ROLLOVER),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.tertiary
                                                    )
                                                }
                                            }
                                        }

                                        // Center/Right: Rate & Frequency
                                        val rateStr = if (segment.isGap) {
                                            stringResource(R.string.BUDGET_STATUS_PAUSED)
                                        } else {
                                            "${CurrencyExt.amountAsCurrency(segment.amount)} ${periodShortSuffix(segment.period)}"
                                        }
                                        Text(
                                            text = rateStr,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (segment.isGap) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                        )

                                        // Optional Delete icon for non-permanent segments
                                        if (segment.sourceRecord != null && uiState.segments.size > 1) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            IconButton(
                                                onClick = { segmentToDelete = segment },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.GENERAL_DELETE),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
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
    }

    // Interval Sheet (Add / Edit)
    if (showIntervalSheet) {
        val segment = editingSegment
        val defaultFrom = segment?.fromDate ?: run {
            if (uiState.segments.isNotEmpty()) {
                val latest = uiState.segments.first().fromDate.clone() as GregorianCalendar
                latest.add(Calendar.MONTH, 1)
                latest.set(Calendar.DAY_OF_MONTH, 1)
                latest
            } else {
                GregorianCalendar().apply { set(Calendar.DAY_OF_MONTH, 1) }
            }
        }
        val defaultAmount = segment?.amount ?: (uiState.segments.firstOrNull()?.amount ?: 0.0)
        val defaultPeriod = segment?.period ?: uiState.budgetPeriod

        BudgetIntervalSheet(
            initialFromDate = defaultFrom,
            initialToDate = segment?.toDate,
            initialIsOngoing = segment?.isOngoing ?: true,
            initialAmount = defaultAmount,
            initialPeriod = defaultPeriod,
            initialResetRollover = segment?.resetRollover ?: false,
            isCategoryRolloverEnabled = uiState.rollover,
            isEdit = segment != null,
            onDismissRequest = {
                showIntervalSheet = false
                editingSegment = null
            },
            onSaveInterval = { from, to, ongoing, amount, period, reset ->
                val plan = viewModel.planScheduleAdjustments(from, to, ongoing, segment?.sourceRecord)
                if (plan.hasChanges) {
                    pendingPlan = plan to {
                        viewModel.applyInterval(from, amount, period, reset, segment?.sourceRecord, plan)
                    }
                } else {
                    viewModel.applyInterval(from, amount, period, reset, segment?.sourceRecord, plan)
                }
                showIntervalSheet = false
                editingSegment = null
            }
        )
    }

    // Overlap Adjustment Confirmation Dialog
    pendingPlan?.let { (plan, applyAction) ->
        AlertDialog(
            onDismissRequest = { pendingPlan = null },
            title = { Text(stringResource(R.string.BUDGETS_OVERLAP_CONFIRM_TITLE)) },
            text = {
                Column {
                    plan.bulletPoints.forEach { bullet ->
                        Text(bullet, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.BUDGETS_OVERLAP_PROMPT_FOOTER), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = {
                    applyAction()
                    pendingPlan = null
                }) {
                    Text(stringResource(R.string.GENERAL_OK))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPlan = null }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }

    // Delete Interval Confirmation Dialog
    segmentToDelete?.let { segment ->
        AlertDialog(
            onDismissRequest = { segmentToDelete = null },
            title = { Text(stringResource(R.string.GENERAL_DELETE)) },
            text = {
                Text(stringResource(R.string.BUDGET_DELETE_INTERVAL_CONFIRM, CalExt.descriptionWithMediumDate(segment.fromDate)))
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteSegment(segment)
                    segmentToDelete = null
                }) {
                    Text(stringResource(R.string.GENERAL_YES))
                }
            },
            dismissButton = {
                TextButton(onClick = { segmentToDelete = null }) {
                    Text(stringResource(R.string.GENERAL_NO))
                }
            }
        )
    }

    // Discard Unsaved Changes Dialog (Guaranteed Zero False Positives)
    if (showDiscardConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.BUDGET_UNSAVED_CHANGES_TITLE),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.BUDGET_UNSAVED_CHANGES_BODY),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirmDialog = false
                        onNavigateBack()
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.BUDGET_DISCARD))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirmDialog = false }) {
                    Text(stringResource(R.string.BUDGET_KEEP_EDITING))
                }
            }
        )
    }
}
