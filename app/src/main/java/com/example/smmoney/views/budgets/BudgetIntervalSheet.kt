package com.example.smmoney.views.budgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.CurrencyExt
import com.example.smmoney.misc.Enums
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetIntervalSheet(
    initialFromDate: GregorianCalendar,
    initialToDate: GregorianCalendar?,
    initialIsOngoing: Boolean,
    initialAmount: Double,
    initialPeriod: Int,
    initialResetRollover: Boolean,
    isCategoryRolloverEnabled: Boolean,
    isEdit: Boolean,
    sheetState: SheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    ),
    onDismissRequest: () -> Unit,
    onSaveInterval: (
        fromDate: GregorianCalendar,
        toDate: GregorianCalendar?,
        isOngoing: Boolean,
        amount: Double,
        period: Int,
        resetRollover: Boolean
    ) -> Unit
) {
    var fromDate by remember { mutableStateOf(initialFromDate.clone() as GregorianCalendar) }
    var toDate by remember {
        mutableStateOf(
            initialToDate?.clone() as? GregorianCalendar ?: run {
                val next = initialFromDate.clone() as GregorianCalendar
                next.add(Calendar.MONTH, 1)
                next
            }
        )
    }
    var isOngoing by remember { mutableStateOf(initialIsOngoing) }
    var amountText by remember {
        mutableStateOf(if (initialAmount > 0) CurrencyExt.amountAsString(initialAmount) else "")
    }
    var selectedPeriod by remember { mutableIntStateOf(initialPeriod) }
    var resetRollover by remember { mutableStateOf(initialResetRollover) }

    var activePickerTarget by remember { mutableStateOf<String?>(null) } // "FROM" or "TO"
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

    fun formatShortDate(cal: GregorianCalendar): String {
        val d = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.DAY_OF_MONTH))
        val m = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.MONTH) + 1)
        val y = String.format(java.util.Locale.US, "%02d", cal.get(Calendar.YEAR) % 100)
        return "$d/$m/$y"
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(if (isEdit) R.string.BUDGETS_EDIT_INTERVAL else R.string.BUDGETS_ADD_INTERVAL),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Effective From Date
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activePickerTarget = "FROM" }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Effective From",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Start date of this rate era",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatShortDate(fromDate),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Ongoing Checkbox
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isOngoing = !isOngoing }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isOngoing,
                    onCheckedChange = { isOngoing = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.BUDGETS_ONGOING_CHECKBOX),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Runs continuously until a future rate is added",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Until End Date (if not ongoing)
            if (!isOngoing) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activePickerTarget = "TO" }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Until Date",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "End date of this rate era",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatShortDate(toDate),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // Rate Amount & Frequency
            Text(
                text = "Budget Rate & Frequency",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    modifier = Modifier.weight(1.1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(10.dp))

                val curPeriodLabel = periodLabels.firstOrNull { it.first == selectedPeriod }?.second ?: "Monthly"
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .clickable { showPeriodPickerSheet = true }
                ) {
                    OutlinedTextField(
                        value = curPeriodLabel,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Frequency") },
                        trailingIcon = { Icon(Icons.Default.ExpandMore, contentDescription = null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Reset Rollover Switch (Only shown if category has Rollover turned on)
            if (isCategoryRolloverEnabled) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { resetRollover = !resetRollover }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reset rollover balance",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Wipe past surplus/debt and start fresh from this date",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = resetRollover,
                        onCheckedChange = { resetRollover = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = {
                        val parsedAmount = CurrencyExt.amountFromString(amountText)
                        onSaveInterval(
                            fromDate,
                            if (isOngoing) null else toDate,
                            isOngoing,
                            parsedAmount,
                            selectedPeriod,
                            resetRollover
                        )
                        onDismissRequest()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.GENERAL_SAVE))
                }
            }
        }
    }

    // Modal Period Picker for this interval
    if (showPeriodPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showPeriodPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "SELECT RATE FREQUENCY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        periodLabels.forEachIndexed { idx, (p, label) ->
                            val isSelected = p == selectedPeriod
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedPeriod = p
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
                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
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

    // DatePicker Dialog (with Google bug b/497072444 fix: showModeToggle = false)
    activePickerTarget?.let { target ->
        val initialCal = if (target == "FROM") fromDate else toDate
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialCal.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { activePickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = GregorianCalendar().apply { time = Date(millis) }
                            if (target == "FROM") {
                                fromDate = picked
                                if (!isOngoing && toDate.before(picked)) {
                                    val newTo = picked.clone() as GregorianCalendar
                                    newTo.add(Calendar.MONTH, 1)
                                    toDate = newTo
                                }
                            } else {
                                toDate = picked
                            }
                        }
                        activePickerTarget = null
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_OK))
                }
            },
            dismissButton = {
                TextButton(onClick = { activePickerTarget = null }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}
