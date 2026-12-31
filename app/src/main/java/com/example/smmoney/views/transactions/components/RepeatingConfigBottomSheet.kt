package com.example.smmoney.views.transactions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.Enums
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

data class RepeatingConfig(
    val isRepeating: Boolean = false,
    val type: Int = Enums.repeatMonthly, // Daily=1, Weekly=2, Monthly=3, Yearly=4, Once=5
    val frequency: Int = 1,
    val repeatOn: Int = 0, // bitmask for weekly (1 << dow), or Enums.monthlyDayOfMonth etc. for monthly
    val endType: Int = 0, // 0 = Never, 1 = After N occurrences, 2 = On Date
    val endCount: Int = 10,
    val endDate: GregorianCalendar? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepeatingConfigBottomSheet(
    sheetState: SheetState,
    initialConfig: RepeatingConfig,
    baseDate: GregorianCalendar,
    onDismissRequest: () -> Unit,
    onSaveConfig: (RepeatingConfig) -> Unit,
    onRemoveRepeat: () -> Unit
) {
    var type by remember { mutableIntStateOf(initialConfig.type) }
    var frequency by remember { mutableIntStateOf(maxOf(1, initialConfig.frequency)) }
    var repeatOn by remember {
        val initialRepeat = if (initialConfig.repeatOn == 0 && initialConfig.type == Enums.repeatWeekly) {
            1 shl (baseDate.get(Calendar.DAY_OF_WEEK) - 1)
        } else {
            initialConfig.repeatOn
        }
        mutableIntStateOf(initialRepeat)
    }
    var endType by remember { mutableIntStateOf(initialConfig.endType) }
    var endCount by remember { mutableIntStateOf(initialConfig.endCount) }
    var endDate by remember { mutableStateOf(initialConfig.endDate) }

    var showEndDatePicker by remember { mutableStateOf(false) }

    val daysOfWeekLabels = listOf("S", "M", "T", "W", "T", "F", "S") // Sun(0) to Sat(6)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.REPEATING_TRANSACTIONS),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Frequency Type Selector (Daily, Weekly, Monthly, Yearly)
            Text(
                text = stringResource(R.string.EDIT_REPEATING_FREQUENCY),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Enums.repeatDaily to stringResource(R.string.REPEATING_FREQUENCY_DAILY),
                    Enums.repeatWeekly to stringResource(R.string.REPEATING_FREQUENCY_WEEKLY),
                    Enums.repeatMonthly to stringResource(R.string.REPEATING_FREQUENCY_MONTHLY),
                    Enums.repeatYearly to stringResource(R.string.REPEATING_FREQUENCY_YEARLY)
                ).forEach { (freqType, label) ->
                    FilterChip(
                        selected = type == freqType,
                        onClick = {
                            type = freqType
                            if (freqType == Enums.repeatWeekly && repeatOn == 0) {
                                repeatOn = 1 shl (baseDate.get(Calendar.DAY_OF_WEEK) - 1)
                            }
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // "Every N [days/weeks/months/years]"
            val intervalUnit = when (type) {
                Enums.repeatDaily -> stringResource(R.string.REPEATING_FREQUENCY_DAYS)
                Enums.repeatWeekly -> stringResource(R.string.REPEATING_FREQUENCY_WEEKS)
                Enums.repeatMonthly -> stringResource(R.string.REPEATING_FREQUENCY_MONTHS)
                Enums.repeatYearly -> stringResource(R.string.REPEATING_FREQUENCY_YEARS)
                else -> ""
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.EDIT_REPEATING_EVERY),
                    style = MaterialTheme.typography.bodyLarge
                )
                OutlinedTextField(
                    value = frequency.toString(),
                    onValueChange = { str ->
                        val parsed = str.filter { it.isDigit() }.toIntOrNull()
                        if (parsed != null && parsed in 1..99) {
                            frequency = parsed
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(80.dp),
                    singleLine = true
                )
                Text(
                    text = intervalUnit,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Weekly Granular 7-day selector
            if (type == Enums.repeatWeekly) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.EDIT_REPEATING_WEEKLYREPEATON),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    daysOfWeekLabels.forEachIndexed { index, dayLetter ->
                        val isDaySelected = (repeatOn and (1 shl index)) != 0
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDaySelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isDaySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                                .clickable {
                                    repeatOn = if (isDaySelected) {
                                        repeatOn and (1 shl index).inv()
                                    } else {
                                        repeatOn or (1 shl index)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayLetter,
                                fontWeight = FontWeight.Bold,
                                color = if (isDaySelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Monthly Pattern (Day of month vs Last day vs Ordinal weekday)
            if (type == Enums.repeatMonthly) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.EDIT_REPEATING_MONTHLYREPEATON),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                val dom = baseDate.get(Calendar.DAY_OF_MONTH)
                val monthlyOptions = listOf(
                    Enums.monthlyDayOfMonth to "Day $dom of the month",
                    Enums.monthlyLastDayOfMonth to stringResource(R.string.REPEATING_LASTDAY_MONTH),
                    Enums.monthlyLastWeekDayOfMonth to stringResource(R.string.REPEATING_LASTWEEKDAY_MONTH)
                )

                monthlyOptions.forEach { (optionVal, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { repeatOn = optionVal }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = repeatOn == optionVal,
                            onClick = { repeatOn = optionVal }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // End Conditions (Never, After N times, On Date)
            Text(
                text = stringResource(R.string.EDIT_REPEATING_ENDON),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { endType = 0 }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = endType == 0, onClick = { endType = 0 })
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.EDIT_REPEATING_ENDONNONE), style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { endType = 1 }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = endType == 1, onClick = { endType = 1 })
                Spacer(modifier = Modifier.width(8.dp))
                Text("End after occurrences", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = endCount.toString(),
                    onValueChange = { str ->
                        val count = str.filter { it.isDigit() }.toIntOrNull()
                        if (count != null && count in 1..999) {
                            endCount = count
                        }
                    },
                    enabled = endType == 1,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(80.dp),
                    singleLine = true
                )
            }

            val dateFormatter = remember { SimpleDateFormat("dd/MM/yy", Locale.getDefault()) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        endType = 2
                        showEndDatePicker = true
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = endType == 2,
                    onClick = {
                        endType = 2
                        showEndDatePicker = true
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.END_DATE_LABEL), style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(12.dp))
                val formattedEndDate = endDate?.let { dateFormatter.format(it.time) } ?: "--/--/--"
                TextButton(
                    onClick = {
                        endType = 2
                        showEndDatePicker = true
                    },
                    enabled = endType == 2
                ) {
                    Text(formattedEndDate)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (initialConfig.isRepeating) {
                    Button(
                        onClick = {
                            onRemoveRepeat()
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.GENERAL_DELETE))
                    }
                }

                Button(
                    onClick = {
                        onSaveConfig(
                            RepeatingConfig(
                                isRepeating = true,
                                type = type,
                                frequency = frequency,
                                repeatOn = repeatOn,
                                endType = endType,
                                endCount = endCount,
                                endDate = endDate
                            )
                        )
                        onDismissRequest()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.GENERAL_APPLY))
                }
            }
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = endDate?.timeInMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = GregorianCalendar().apply { timeInMillis = millis }
                            endDate = cal
                        }
                        showEndDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
