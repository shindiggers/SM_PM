package com.example.smmoney.views.budgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.misc.Prefs
import java.util.Date
import java.util.GregorianCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetPeriodBottomSheet(
    currentPeriod: Int,
    sheetState: SheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    ),
    onDismissRequest: () -> Unit,
    onPeriodChanged: (newPeriod: Int) -> Unit,
    onJumpToToday: () -> Unit,
    onJumpToDate: (year: Int, month: Int, day: Int) -> Unit
) {
    val defaultAnchorString = stringResource(R.string.GENERAL_DEFAULT)
    var selectedPeriod by remember(currentPeriod) { mutableIntStateOf(currentPeriod) }
    var selectedAnchorDate by remember {
        val pref = Prefs.getStringPref(Prefs.BUDGETSTARTDATE)
        mutableStateOf(pref.ifEmpty { defaultAnchorString })
    }
    var isCustomAnchor by remember {
        mutableStateOf(!selectedAnchorDate.equals(defaultAnchorString, ignoreCase = true))
    }
    var showAnchorDatePicker by remember { mutableStateOf(false) }
    var showJumpDatePicker by remember { mutableStateOf(false) }

    // 8 clean options (excluding Daily for the high-level budget dashboard)
    // Left column: Weekly -> Bi-weekly -> 4-Weeks -> Monthly
    val column1 = listOf(
        Enums.kBudgetPeriodWeek to stringResource(R.string.REPEATING_FREQUENCY_WEEKLY),
        Enums.kBudgetPeriodBiweekly to stringResource(R.string.BUDGETS_BIWEEKLY),
        Enums.kBudgetPeriod4Weeks to stringResource(R.string.BUDGETS_4WEEKS),
        Enums.kBudgetPeriodMonth to stringResource(R.string.REPEATING_FREQUENCY_MONTHLY)
    )
    // Right column: Bi-monthly -> Quarterly -> Half-yearly -> Yearly
    val column2 = listOf(
        Enums.kBudgetPeriodBimonthly to stringResource(R.string.BUDGETS_BIMONTHLY),
        Enums.kBudgetPeriodQuarter to stringResource(R.string.REPEATING_FREQUENCY_QUARTERLY),
        Enums.kBudgetPeriodHalfYear to stringResource(R.string.BUDGETS_HALFYEAR),
        Enums.kBudgetPeriodYear to stringResource(R.string.REPEATING_FREQUENCY_YEARLY)
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header: Title
            Text(
                text = stringResource(R.string.BUDGET_SCHEDULE_TITLE),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Section 1: Frequency in 2 Columns
            Text(
                text = stringResource(R.string.BUDGET_FREQUENCY_SECTION),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                // Column 1
                Column(modifier = Modifier.weight(1f)) {
                    column1.forEach { (period, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPeriod = period
                                    Prefs.setPref(Prefs.DISPLAY_BUDGETPERIOD, period)
                                    onPeriodChanged(period)
                                }
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPeriod == period,
                                onClick = {
                                    selectedPeriod = period
                                    Prefs.setPref(Prefs.DISPLAY_BUDGETPERIOD, period)
                                    onPeriodChanged(period)
                                },
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Column 2
                Column(modifier = Modifier.weight(1f)) {
                    column2.forEach { (period, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPeriod = period
                                    Prefs.setPref(Prefs.DISPLAY_BUDGETPERIOD, period)
                                    onPeriodChanged(period)
                                }
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPeriod == period,
                                onClick = {
                                    selectedPeriod = period
                                    Prefs.setPref(Prefs.DISPLAY_BUDGETPERIOD, period)
                                    onPeriodChanged(period)
                                },
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            // Section 2: Anchor
            Text(
                text = stringResource(R.string.BUDGET_ANCHOR_SECTION),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Default Calendar Anchor
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            isCustomAnchor = false
                            Prefs.setPref(Prefs.BUDGETSTARTDATE, defaultAnchorString)
                            onPeriodChanged(currentPeriod)
                        }
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = !isCustomAnchor,
                        onClick = {
                            isCustomAnchor = false
                            Prefs.setPref(Prefs.BUDGETSTARTDATE, defaultAnchorString)
                            onPeriodChanged(currentPeriod)
                        },
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.BUDGET_ANCHOR_CALENDAR_DEFAULT),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Custom Anchor Date
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            isCustomAnchor = true
                            if (selectedAnchorDate.equals(defaultAnchorString, ignoreCase = true)) {
                                selectedAnchorDate = CalExt.descriptionWithMediumDate(GregorianCalendar())
                            }
                            Prefs.setPref(Prefs.BUDGETSTARTDATE, selectedAnchorDate)
                            onPeriodChanged(currentPeriod)
                        }
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isCustomAnchor,
                        onClick = {
                            isCustomAnchor = true
                            if (selectedAnchorDate.equals(defaultAnchorString, ignoreCase = true)) {
                                selectedAnchorDate = CalExt.descriptionWithMediumDate(GregorianCalendar())
                            }
                            Prefs.setPref(Prefs.BUDGETSTARTDATE, selectedAnchorDate)
                            onPeriodChanged(currentPeriod)
                        },
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.BUDGET_ANCHOR_CUSTOM_DATE),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (isCustomAnchor) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 36.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedAnchorDate,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { showAnchorDatePicker = true },
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.BUDGET_ANCHOR_CHOOSE_DATE),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            // Section 3: Jump to (Today / Pick date)
            Text(
                text = stringResource(R.string.BUDGET_JUMP_TO),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AssistChip(
                    onClick = {
                        onJumpToToday()
                        onDismissRequest()
                    },
                    label = { Text(stringResource(R.string.GENERAL_TODAY)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.weight(1f)
                )

                AssistChip(
                    onClick = { showJumpDatePicker = true },
                    label = { Text(stringResource(R.string.BUDGET_PICK_DATE)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Anchor Date Picker Dialog
    if (showAnchorDatePicker) {
        val initialCal = if (isCustomAnchor && !selectedAnchorDate.equals(defaultAnchorString, ignoreCase = true)) {
            CalExt.dateFromDescriptionWithMediumDate(selectedAnchorDate) ?: GregorianCalendar()
        } else {
            GregorianCalendar()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialCal.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { showAnchorDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = GregorianCalendar().apply { time = Date(millis) }
                            val newAnchor = CalExt.descriptionWithMediumDate(picked)
                            selectedAnchorDate = newAnchor
                            Prefs.setPref(Prefs.BUDGETSTARTDATE, newAnchor)
                            onPeriodChanged(currentPeriod)
                        }
                        showAnchorDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_OK))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnchorDatePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = {
                    Text(
                        text = stringResource(R.string.BUDGET_ANCHOR_CHOOSE_DATE),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 12.dp)
                    )
                }
            )
        }
    }

    // Jump to Date Picker Dialog
    if (showJumpDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showJumpDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = GregorianCalendar().apply { time = Date(millis) }
                            onJumpToDate(
                                picked.get(java.util.Calendar.YEAR),
                                picked.get(java.util.Calendar.MONTH),
                                picked.get(java.util.Calendar.DAY_OF_MONTH)
                            )
                        }
                        showJumpDatePicker = false
                        onDismissRequest()
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_OK))
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDatePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            // TODO: Re-evaluate showModeToggle = true once Google resolves Issue b/497072444
            // (DatePicker flickers / dropped frames during AnimatedContent transition from DisplayMode.Input back to Picker).
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = {
                    Text(
                        text = stringResource(R.string.TRANSACTIONS_OPTIONS_GOTO),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 12.dp)
                    )
                }
            )
        }
    }
}
