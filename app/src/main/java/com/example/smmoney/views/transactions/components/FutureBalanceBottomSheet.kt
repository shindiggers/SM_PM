package com.example.smmoney.views.transactions.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.SMMoney
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Prefs
import com.example.smmoney.views.forecast.FutureBalanceDialogHelper
import java.util.GregorianCalendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FutureBalanceBottomSheet(
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    onConfigChanged: () -> Unit
) {
    val context = SMMoney.getAppContext()
    var showCustomForecastDatePicker by remember { mutableStateOf(false) }
    var showLedgerCutoffDatePicker by remember { mutableStateOf(false) }

    val nextIncomeCal = remember { FutureBalanceDialogHelper.calculateNextIncomeDate() }
    val endOfMonthCal = remember { CalExt.endOfDay(CalExt.endOfMonth(GregorianCalendar())) }
    val currentAsOf = remember { Prefs.getLongPref(Prefs.BALANCEONDATE) }
    val currentIncludeRep = remember { Prefs.getBooleanPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING) }

    val nextIncomeSubtitle = if (nextIncomeCal != null) {
        context.getString(R.string.FUTURE_FORECAST_NEXT_INCOME_SUBTITLE_PREFIX, CalExt.descriptionWithShortDate(nextIncomeCal))
    } else {
        context.getString(R.string.FUTURE_FORECAST_NEXT_INCOME_NONE)
    }

    val endOfMonthSubtitle = context.getString(
        R.string.FUTURE_FORECAST_END_OF_MONTH_SUBTITLE_PREFIX,
        CalExt.descriptionWithShortDate(endOfMonthCal)
    )

    val customDateSubtitle = if (currentAsOf > 0 && currentIncludeRep) {
        val c = GregorianCalendar().apply { timeInMillis = currentAsOf }
        context.getString(R.string.FUTURE_ACTIVE_CUTOFF_PREFIX, CalExt.descriptionWithShortDate(c))
    } else {
        "Choose an arbitrary projection cutoff date"
    }

    val ledgerCutoffSubtitle = if (currentAsOf > 0 && !currentIncludeRep) {
        val c = GregorianCalendar().apply { timeInMillis = currentAsOf }
        context.getString(R.string.FUTURE_ACTIVE_CUTOFF_PREFIX, CalExt.descriptionWithShortDate(c))
    } else {
        "Limit posted transactions to cutoff date (no repeating)"
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.FUTURE_SHEET_TITLE),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Project future balance with repeating transactions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismissRequest) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Forecast Section (Includes Repeating Projections)
            FutureSectionHeader(title = stringResource(R.string.FUTURE_SECTION_FORECAST))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    FutureOptionRow(
                        icon = Icons.Default.Payments,
                        title = stringResource(R.string.FUTURE_FORECAST_NEXT_INCOME_TITLE),
                        subtitle = nextIncomeSubtitle,
                        onClick = {
                            if (nextIncomeCal != null) {
                                Prefs.setPref(Prefs.BALANCEONDATE, CalExt.endOfDay(nextIncomeCal).timeInMillis)
                                Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, true)
                                onDismissRequest()
                                onConfigChanged()
                            } else {
                                showCustomForecastDatePicker = true
                            }
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    FutureOptionRow(
                        icon = Icons.Default.CalendarMonth,
                        title = stringResource(R.string.FUTURE_FORECAST_END_OF_MONTH_TITLE),
                        subtitle = endOfMonthSubtitle,
                        onClick = {
                            val eom = CalExt.endOfDay(CalExt.endOfMonth(GregorianCalendar()))
                            Prefs.setPref(Prefs.BALANCEONDATE, eom.timeInMillis)
                            Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, true)
                            onDismissRequest()
                            onConfigChanged()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    FutureOptionRow(
                        icon = Icons.Default.DateRange,
                        title = stringResource(R.string.FUTURE_FORECAST_CUSTOM_DATE_TITLE),
                        subtitle = customDateSubtitle,
                        onClick = {
                            showCustomForecastDatePicker = true
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Ledger Only Section (No Repeating Projections)
            FutureSectionHeader(title = stringResource(R.string.FUTURE_SECTION_LEDGER))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    FutureOptionRow(
                        icon = Icons.Default.AllInclusive,
                        title = stringResource(R.string.FUTURE_LEDGER_ALL_TITLE),
                        subtitle = stringResource(R.string.FUTURE_LEDGER_ALL_SUBTITLE),
                        onClick = {
                            Prefs.setPref(Prefs.BALANCEONDATE, 0L)
                            Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, false)
                            onDismissRequest()
                            onConfigChanged()
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    FutureOptionRow(
                        icon = Icons.Default.CalendarToday,
                        title = stringResource(R.string.FUTURE_LEDGER_CUTOFF_TITLE),
                        subtitle = ledgerCutoffSubtitle,
                        onClick = {
                            showLedgerCutoffDatePicker = true
                        }
                    )
                }
            }
        }
    }

    if (showCustomForecastDatePicker) {
        val initialMillis = if (currentAsOf > 0) currentAsOf else System.currentTimeMillis()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showCustomForecastDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val sel = datePickerState.selectedDateMillis
                    if (sel != null) {
                        val cal = GregorianCalendar().apply { timeInMillis = sel }
                        val endOfDayCal = CalExt.endOfDay(cal)
                        Prefs.setPref(Prefs.BALANCEONDATE, endOfDayCal.timeInMillis)
                        Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, true)
                        showCustomForecastDatePicker = false
                        onDismissRequest()
                        onConfigChanged()
                    }
                }) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomForecastDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showLedgerCutoffDatePicker) {
        val initialMillis = if (currentAsOf > 0) currentAsOf else System.currentTimeMillis()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showLedgerCutoffDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val sel = datePickerState.selectedDateMillis
                    if (sel != null) {
                        val cal = GregorianCalendar().apply { timeInMillis = sel }
                        val endOfDayCal = CalExt.endOfDay(cal)
                        Prefs.setPref(Prefs.BALANCEONDATE, endOfDayCal.timeInMillis)
                        Prefs.setPref(Prefs.PREFS_FUTURE_INCLUDE_REPEATING, false)
                        showLedgerCutoffDatePicker = false
                        onDismissRequest()
                        onConfigChanged()
                    }
                }) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLedgerCutoffDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun FutureSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
}

@Composable
private fun FutureOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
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
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
