package com.example.smmoney.views.budgets

import android.database.Cursor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.database.Database
import com.example.smmoney.misc.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetSortFilterBottomSheet(
    currentSortType: BudgetSortType,
    currentSortOrder: BudgetSortOrder,
    sheetState: SheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    ),
    onDismissRequest: () -> Unit,
    onSortChanged: (BudgetSortType, BudgetSortOrder) -> Unit,
    onPrefsChanged: () -> Unit = {}
) {
    var selectedSortType by remember { mutableStateOf(currentSortType) }
    var selectedSortOrder by remember { mutableStateOf(currentSortOrder) }

    var hideZeroActuals by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETHIDEZEROSACTUALS)) }
    var showUnbudgeted by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETSHOWUNBUDGETED)) }
    var includeUnbudgetedInTotals by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETINCLUDEUNBUDGETED)) }
    var showCents by remember { mutableStateOf(Prefs.getBooleanPref(Prefs.BUDGETSHOWCENTS)) }

    // Live counts for Category and Account inclusion
    var categoryCounts by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var accountCounts by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // State for viewing in-sheet sub-screens: Categories or Accounts scope
    var activeScopeMode by remember { mutableStateOf<BudgetScopeMode?>(null) }

    val coroutineScope = rememberCoroutineScope()

    suspend fun refreshCounts() {
        withContext(Dispatchers.IO) {
            var catIncluded = 0
            var catTotal = 0
            val catCursor: Cursor? = Database.rawQuery(
                "SELECT includeInBudgets FROM categories WHERE deleted=0 AND category != ''",
                null
            )
            catCursor?.use {
                while (it.moveToNext()) {
                    catTotal++
                    val inc = if (it.isNull(0)) 1 else it.getInt(0)
                    if (inc == 1) catIncluded++
                }
            }

            var accIncluded = 0
            var accTotal = 0
            val accCursor: Cursor? = Database.rawQuery(
                "SELECT includeInBudgets FROM accounts WHERE deleted=0 AND account != ''",
                null
            )
            accCursor?.use {
                while (it.moveToNext()) {
                    accTotal++
                    val inc = if (it.isNull(0)) 1 else it.getInt(0)
                    if (inc == 1) accIncluded++
                }
            }

            withContext(Dispatchers.Main) {
                categoryCounts = Pair(catIncluded, catTotal)
                accountCounts = Pair(accIncluded, accTotal)
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshCounts()
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        AnimatedContent(
            targetState = activeScopeMode,
            transitionSpec = {
                if (targetState != null) {
                    // Entering scope: slide up and expand
                    slideInVertically { it / 3 } + fadeIn() togetherWith fadeOut()
                } else {
                    // Exiting scope: fade/slide back down to compact
                    fadeIn() togetherWith slideOutVertically { it / 3 } + fadeOut()
                }
            },
            label = "sheet_scope_transition",
            modifier = Modifier.fillMaxWidth()
        ) { targetMode ->
            if (targetMode != null) {
                // Expanding to 92% screen height: spacious canvas for list + keyboard
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.92f)
                ) {
                    BudgetScopeSelectionScreen(
                        mode = targetMode,
                        onNavigateBack = {
                            activeScopeMode = null
                            onPrefsChanged()
                            coroutineScope.launch {
                                refreshCounts()
                            }
                        }
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // ================= 1. SORT BY & ORDER (COMPACT HEADER + SEGMENTED BUTTON) =================
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.BUDGET_SECTION_SORT_BY),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Segmented Order Control (Ascending vs Descending) - sized to match standard 32dp switch track height
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.height(32.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isAsc = selectedSortOrder == BudgetSortOrder.ASCENDING
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isAsc) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                                modifier = Modifier
                                    .height(32.dp)
                                    .clickable {
                                        selectedSortOrder = BudgetSortOrder.ASCENDING
                                        onSortChanged(selectedSortType, selectedSortOrder)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 14.dp)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Asc",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isAsc) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (!isAsc) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                                modifier = Modifier
                                    .height(32.dp)
                                    .clickable {
                                        selectedSortOrder = BudgetSortOrder.DESCENDING
                                        onSortChanged(selectedSortType, selectedSortOrder)
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 14.dp)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Desc",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (!isAsc) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2-Column Sort Types Grid (Category, Actual, Budgeted, % Budgeted, Variance)
                val sortTypes = listOf(
                    BudgetSortType.CATEGORY to stringResource(R.string.GENERAL_CATEGORY),
                    BudgetSortType.BUDGETED to stringResource(R.string.BUDGET_LBL_BUDGETED),
                    BudgetSortType.ACTUAL to stringResource(R.string.BUDGET_LBL_ACTUAL),
                    BudgetSortType.PERCENTAGE to stringResource(R.string.BUDGETS_PERCENTAGE),
                    BudgetSortType.VARIANCE to stringResource(R.string.BUDGET_LBL_VARIANCE)
                )

                for (i in sortTypes.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val first = sortTypes[i]
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedSortType = first.first
                                    onSortChanged(selectedSortType, selectedSortOrder)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedSortType == first.first,
                                onClick = {
                                    selectedSortType = first.first
                                    onSortChanged(selectedSortType, selectedSortOrder)
                                },
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = first.second,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (i + 1 < sortTypes.size) {
                            val second = sortTypes[i + 1]
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedSortType = second.first
                                        onSortChanged(selectedSortType, selectedSortOrder)
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedSortType == second.first,
                                    onClick = {
                                        selectedSortType = second.first
                                        onSortChanged(selectedSortType, selectedSortOrder)
                                    },
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = second.second,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // ================= 2. BUDGET SCOPE (CATEGORIES & ACCOUNTS INCLUSION) =================
                Text(
                    text = stringResource(R.string.BUDGET_SECTION_SCOPE),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Categories in Budgets (Tapping switches in-place inside the sheet!)
                        val catText = categoryCounts?.let { "${it.first} of ${it.second}" } ?: ""
                        ScopeRow(
                            icon = Icons.Default.Category,
                            title = stringResource(R.string.BUDGET_CATEGORIES_IN_BUDGETS),
                            countSummary = catText,
                            onClick = { activeScopeMode = BudgetScopeMode.CATEGORIES }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Accounts in Budgets (Tapping switches in-place inside the sheet!)
                        val accText = accountCounts?.let { "${it.first} of ${it.second}" } ?: ""
                        ScopeRow(
                            icon = Icons.Default.AccountBalance,
                            title = stringResource(R.string.BUDGET_ACCOUNTS_IN_BUDGETS),
                            countSummary = accText,
                            onClick = { activeScopeMode = BudgetScopeMode.ACCOUNTS }
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // ================= 3. DISPLAY OPTIONS =================
                Text(
                    text = stringResource(R.string.BUDGET_SECTION_DISPLAY_OPTIONS),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Hide Zero Actuals
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val updated = !hideZeroActuals
                            hideZeroActuals = updated
                            Prefs.setPref(Prefs.BUDGETHIDEZEROSACTUALS, updated)
                            onPrefsChanged()
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.BUDGETS_HIDEZEROACTUALS),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = hideZeroActuals,
                        onCheckedChange = { checked ->
                            hideZeroActuals = checked
                            Prefs.setPref(Prefs.BUDGETHIDEZEROSACTUALS, checked)
                            onPrefsChanged()
                        }
                    )
                }

                // Show Unbudgeted Categories
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val updated = !showUnbudgeted
                            showUnbudgeted = updated
                            Prefs.setPref(Prefs.BUDGETSHOWUNBUDGETED, updated)
                            onPrefsChanged()
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.BUDGET_SHOWUNBUDGETED),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = showUnbudgeted,
                        onCheckedChange = { checked ->
                            showUnbudgeted = checked
                            Prefs.setPref(Prefs.BUDGETSHOWUNBUDGETED, checked)
                            onPrefsChanged()
                        }
                    )
                }

                // Include Unbudgeted in Totals
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val updated = !includeUnbudgetedInTotals
                            includeUnbudgetedInTotals = updated
                            Prefs.setPref(Prefs.BUDGETINCLUDEUNBUDGETED, updated)
                            onPrefsChanged()
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.BUDGET_INCLUDEUNBUDGETED),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = includeUnbudgetedInTotals,
                        onCheckedChange = { checked ->
                            includeUnbudgetedInTotals = checked
                            Prefs.setPref(Prefs.BUDGETINCLUDEUNBUDGETED, checked)
                            onPrefsChanged()
                        }
                    )
                }

                // Show Cents in Amounts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val updated = !showCents
                            showCents = updated
                            Prefs.setPref(Prefs.BUDGETSHOWCENTS, updated)
                            onPrefsChanged()
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.BUDGET_SHOWCENTS),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = showCents,
                        onCheckedChange = { checked ->
                            showCents = checked
                            Prefs.setPref(Prefs.BUDGETSHOWCENTS, checked)
                            onPrefsChanged()
                        }
                    )
                }
            }
        }
    }
}
}

@Composable
private fun ScopeRow(
    icon: ImageVector,
    title: String,
    countSummary: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (countSummary.isNotEmpty()) {
            Text(
                text = countSummary,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
