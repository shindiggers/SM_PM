package com.example.smmoney.views.preferences

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.Prefs
import com.example.smmoney.views.preferences.components.PreferenceCard
import com.example.smmoney.views.preferences.components.PreferenceClickRow
import com.example.smmoney.views.preferences.components.PreferenceDivider
import com.example.smmoney.views.preferences.components.PreferenceGroupHeader
import com.example.smmoney.views.preferences.components.PreferenceListRow
import com.example.smmoney.views.preferences.components.PreferenceScaffold
import com.example.smmoney.views.preferences.components.PreferenceSwitchRow
import java.util.Calendar
import java.util.Locale


@Composable
fun NotificationPrefsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)

    fun formatTimeString(timeStr: String): String {
        return try {
            val parts = timeStr.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            DateFormat.getTimeFormat(context).format(cal.time)
        } catch (_: Exception) {
            timeStr
        }
    }

    // 1. Repeating Transactions
    var repeatingEnabled by remember {
        mutableStateOf(Prefs.getBooleanPref("notif_repeating_enabled", true))
    }
    var alertTime by remember {
        val t = Prefs.getStringPref("notif_preferred_alert_time")
        mutableStateOf(t.ifBlank { "09:00" })
    }
    var snoozeHours by remember {
        val s = Prefs.getStringPref("notif_default_snooze_hours")
        mutableStateOf(s.ifBlank { "24" })
    }

    // 2. Overdue Digest
    var overdueEnabled by remember {
        mutableStateOf(Prefs.getBooleanPref("notif_overdue_digest_enabled", true))
    }
    var overdueFreqDays by remember {
        val f = Prefs.getStringPref("notif_overdue_digest_freq_days")
        mutableStateOf(f.ifBlank { "1" })
    }

    // 3. Balance Limit Warnings
    var limitEnabled by remember {
        mutableStateOf(Prefs.getBooleanPref("notif_limit_warnings_enabled", true))
    }
    var lookaheadDays by remember {
        val l = Prefs.getStringPref("notif_limit_lookahead_days")
        mutableStateOf(l.ifBlank { "7" })
    }

    // 4. Daily Entry Prompt
    var dailyPromptEnabled by remember {
        mutableStateOf(Prefs.getBooleanPref("notif_daily_prompt_enabled", false))
    }
    var dailyPromptTime by remember {
        val dt = Prefs.getStringPref("notif_daily_prompt_time")
        mutableStateOf(dt.ifBlank { "20:00" })
    }

    // Dialog state for M3 TimePickers
    var showReminderTimePicker by remember { mutableStateOf(false) }
    var showDailyPromptTimePicker by remember { mutableStateOf(false) }

    // Resources for lists
    val snoozeEntries = stringArrayResource(R.array.snooze_duration_entries).toList()
    val snoozeValues = stringArrayResource(R.array.snooze_duration_values).toList()

    val overdueEntries = stringArrayResource(R.array.overdue_freq_entries).toList()
    val overdueValues = stringArrayResource(R.array.overdue_freq_values).toList()

    val lookaheadEntries = stringArrayResource(R.array.lookahead_window_entries).toList()
    val lookaheadValues = stringArrayResource(R.array.lookahead_window_values).toList()

    PreferenceScaffold(
        title = stringResource(R.string.PREFERENCES_NOTIFICATIONS_TITLE),
        onBack = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Group 1: Repeating Transaction Notifications
            PreferenceGroupHeader(title = stringResource(R.string.PREF_NOTIF_REPEATING_CATEGORY))
            PreferenceCard {
                PreferenceSwitchRow(
                    icon = Icons.Default.NotificationsActive,
                    title = stringResource(R.string.PREF_NOTIF_REPEATING_ENABLED_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_REPEATING_ENABLED_SUMMARY),
                    checked = repeatingEnabled,
                    onCheckedChange = { checked ->
                        repeatingEnabled = checked
                        Prefs.setPref("notif_repeating_enabled", checked)
                    }
                )

                PreferenceDivider()

                val formattedAlertTime = formatTimeString(alertTime)
                PreferenceClickRow(
                    icon = Icons.Default.Alarm,
                    title = stringResource(R.string.PREF_NOTIF_REMINDER_TIME_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_REMINDER_TIME_SUMMARY, formattedAlertTime),
                    enabled = repeatingEnabled,
                    showChevron = true,
                    onClick = { showReminderTimePicker = true }
                )

                PreferenceDivider()

                val snoozeDisplay = snoozeEntries.getOrNull(snoozeValues.indexOf(snoozeHours)) ?: snoozeHours
                PreferenceListRow(
                    icon = Icons.Default.Snooze,
                    title = stringResource(R.string.PREF_NOTIF_DEFAULT_SNOOZE_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_DEFAULT_SNOOZE_SUMMARY, snoozeDisplay),
                    enabled = repeatingEnabled,
                    entries = snoozeEntries,
                    entryValues = snoozeValues,
                    selectedValue = snoozeHours,
                    onValueSelected = { selected ->
                        snoozeHours = selected
                        Prefs.setPref("notif_default_snooze_hours", selected)
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Group 2: Overdue Digest
            PreferenceGroupHeader(title = stringResource(R.string.PREF_NOTIF_OVERDUE_CATEGORY))
            PreferenceCard {
                PreferenceSwitchRow(
                    icon = Icons.Default.PendingActions,
                    title = stringResource(R.string.PREF_NOTIF_OVERDUE_ENABLED_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_OVERDUE_ENABLED_SUMMARY),
                    checked = overdueEnabled,
                    onCheckedChange = { checked ->
                        overdueEnabled = checked
                        Prefs.setPref("notif_overdue_digest_enabled", checked)
                    }
                )

                PreferenceDivider()

                val overdueDisplay = overdueEntries.getOrNull(overdueValues.indexOf(overdueFreqDays)) ?: overdueFreqDays
                PreferenceListRow(
                    icon = Icons.Default.CalendarMonth,
                    title = stringResource(R.string.PREF_NOTIF_OVERDUE_FREQ_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_OVERDUE_FREQ_SUMMARY, overdueDisplay),
                    enabled = overdueEnabled,
                    entries = overdueEntries,
                    entryValues = overdueValues,
                    selectedValue = overdueFreqDays,
                    onValueSelected = { selected ->
                        overdueFreqDays = selected
                        Prefs.setPref("notif_overdue_digest_freq_days", selected)
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Group 3: Balance Limit Warnings
            PreferenceGroupHeader(title = stringResource(R.string.PREF_NOTIF_LIMIT_CATEGORY))
            PreferenceCard {
                PreferenceSwitchRow(
                    icon = Icons.Default.WarningAmber,
                    title = stringResource(R.string.PREF_NOTIF_LIMIT_ENABLED_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_LIMIT_ENABLED_SUMMARY),
                    checked = limitEnabled,
                    onCheckedChange = { checked ->
                        limitEnabled = checked
                        Prefs.setPref("notif_limit_warnings_enabled", checked)
                    }
                )

                PreferenceDivider()

                val lookaheadDisplay = lookaheadEntries.getOrNull(lookaheadValues.indexOf(lookaheadDays)) ?: lookaheadDays
                PreferenceListRow(
                    icon = Icons.Default.CalendarMonth,
                    title = stringResource(R.string.PREF_NOTIF_LIMIT_LOOKAHEAD_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_LIMIT_LOOKAHEAD_SUMMARY, lookaheadDisplay),
                    enabled = limitEnabled,
                    entries = lookaheadEntries,
                    entryValues = lookaheadValues,
                    selectedValue = lookaheadDays,
                    onValueSelected = { selected ->
                        lookaheadDays = selected
                        Prefs.setPref("notif_limit_lookahead_days", selected)
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Group 4: Daily Entry Prompt
            PreferenceGroupHeader(title = stringResource(R.string.PREF_NOTIF_DAILY_CATEGORY))
            PreferenceCard {
                PreferenceSwitchRow(
                    icon = Icons.Default.AccessTime,
                    title = stringResource(R.string.PREF_NOTIF_DAILY_ENABLED_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_DAILY_ENABLED_SUMMARY),
                    checked = dailyPromptEnabled,
                    onCheckedChange = { checked ->
                        dailyPromptEnabled = checked
                        Prefs.setPref("notif_daily_prompt_enabled", checked)
                    }
                )

                PreferenceDivider()

                val formattedDailyTime = formatTimeString(dailyPromptTime)
                PreferenceClickRow(
                    icon = Icons.Default.Alarm,
                    title = stringResource(R.string.PREF_NOTIF_DAILY_TIME_TITLE),
                    subtitle = stringResource(R.string.PREF_NOTIF_DAILY_TIME_SUMMARY, formattedDailyTime),
                    enabled = dailyPromptEnabled,
                    showChevron = true,
                    onClick = { showDailyPromptTimePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showReminderTimePicker) {
        val parts = alertTime.split(":")
        val curH = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val curM = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = curH,
            initialMinute = curM,
            is24Hour = is24Hour
        )

        AlertDialog(
            onDismissRequest = { showReminderTimePicker = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = stringResource(R.string.PREF_NOTIF_REMINDER_TIME_TITLE),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        alertTime = formatted
                        Prefs.setPref("notif_preferred_alert_time", formatted)
                        showReminderTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReminderTimePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }

    if (showDailyPromptTimePicker) {
        val parts = dailyPromptTime.split(":")
        val curH = parts.getOrNull(0)?.toIntOrNull() ?: 20
        val curM = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = curH,
            initialMinute = curM,
            is24Hour = is24Hour
        )

        AlertDialog(
            onDismissRequest = { showDailyPromptTimePicker = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = stringResource(R.string.PREF_NOTIF_DAILY_TIME_TITLE),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        dailyPromptTime = formatted
                        Prefs.setPref("notif_daily_prompt_time", formatted)
                        showDailyPromptTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.GENERAL_DONE))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDailyPromptTimePicker = false }) {
                    Text(stringResource(R.string.GENERAL_CANCEL))
                }
            }
        )
    }
}
