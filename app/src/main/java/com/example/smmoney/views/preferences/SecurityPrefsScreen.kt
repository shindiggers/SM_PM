package com.example.smmoney.views.preferences

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.misc.Prefs
import com.example.smmoney.views.preferences.components.PreferenceCard
import com.example.smmoney.views.preferences.components.PreferenceClickRow
import com.example.smmoney.views.preferences.components.PreferenceDivider
import com.example.smmoney.views.preferences.components.PreferenceGroupHeader
import com.example.smmoney.views.preferences.components.PreferenceListRow
import com.example.smmoney.views.preferences.components.PreferenceScaffold

@Composable
fun SecurityPrefsScreen(
    onBack: () -> Unit
) {
    val noneLabel = stringResource(R.string.GENERAL_NONE)
    var password by remember { mutableStateOf(Prefs.getStringPref(Prefs.PASSWORD)) }
    var passwordDelay by remember {
        val delay = Prefs.getStringPref(Prefs.PASSWORD_DELAY)
        mutableStateOf(delay.ifBlank { noneLabel })
    }
    var showPasswordDialog by remember { mutableStateOf(false) }

    val delayEntries = listOf(
        stringResource(R.string.GENERAL_NONE),
        stringResource(R.string.PASSWORDDELAY1MIN),
        stringResource(R.string.PASSWORDDELAY5MINS),
        stringResource(R.string.PASSWORDDELAY10MINS),
        stringResource(R.string.PASSWORDDELAY15MINS),
        stringResource(R.string.PASSWORDDELAY30MINS),
        stringResource(R.string.PASSWORDDELAY1HOUR),
        stringResource(R.string.PASSWORDDELAY2HOURS),
        stringResource(R.string.PASSWORDDELAY4HOURS),
        stringResource(R.string.PASSWORDDELAY8HOURS),
        stringResource(R.string.PASSWORDDELAY24HOURS)
    )

    PreferenceScaffold(
        title = stringResource(R.string.PREFS_SECURITY),
        onBack = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            PreferenceGroupHeader(title = stringResource(R.string.PREFS_SECURITY))

            PreferenceCard {
                val hasPass = password.isNotEmpty()
                PreferenceClickRow(
                    icon = if (hasPass) Icons.Default.Lock else Icons.Default.LockOpen,
                    title = stringResource(R.string.PREFERENCES_PASSWORD_TITLE),
                    subtitle = if (hasPass) "Password protected (Tap to change or remove)" else "No password set (Tap to protect app)",
                    showChevron = true,
                    onClick = { showPasswordDialog = true }
                )

                PreferenceDivider()

                PreferenceListRow(
                    icon = Icons.Default.Schedule,
                    title = stringResource(R.string.PASSWORDDELAY),
                    enabled = hasPass,
                    entries = delayEntries,
                    entryValues = delayEntries,
                    selectedValue = passwordDelay,
                    onValueSelected = { selected ->
                        passwordDelay = selected
                        Prefs.setPref(Prefs.PASSWORD_DELAY, selected)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showPasswordDialog) {
        PasswordSetupDialog(
            currentPassword = password,
            onDismiss = { showPasswordDialog = false },
            onPasswordSaved = { newPassword ->
                password = newPassword
                Prefs.setPref(Prefs.PASSWORD, newPassword)
                showPasswordDialog = false
            }
        )
    }
}

// PasswordVisualTransformation is deprecated in Compose Foundation in favor of BasicSecureTextField,
// but Material 3 OutlinedTextField still requires VisualTransformation until OutlinedSecureTextField is stabilized.
@Suppress("DEPRECATION")
@Composable
private fun PasswordSetupDialog(
    currentPassword: String,
    onDismiss: () -> Unit,
    onPasswordSaved: (String) -> Unit
) {
    var pass by remember { mutableStateOf(currentPassword) }
    var confirm by remember { mutableStateOf(currentPassword) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val mismatchText = stringResource(R.string.PREFERENCES_PASSWORD_NOTMATCH)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = { Text(stringResource(R.string.PREFERENCES_PASSWORD_TITLE)) },
        text = {
            Column {
                OutlinedTextField(
                    value = pass,
                    onValueChange = {
                        pass = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.PREFERENCES_PASSWORD_TITLE)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        confirm = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.PREFERENCES_PASSWORD_CONFIRM)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = errorMessage != null,
                    supportingText = {
                        if (errorMessage != null) {
                            Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
                        } else if (pass.isEmpty()) {
                            Text("Leave empty to remove password protection")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (pass != confirm) {
                        errorMessage = mismatchText
                        return@TextButton
                    }
                    onPasswordSaved(pass)
                }
            ) {
                Text(stringResource(R.string.GENERAL_OK))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.GENERAL_CANCEL))
            }
        }
    )
}
