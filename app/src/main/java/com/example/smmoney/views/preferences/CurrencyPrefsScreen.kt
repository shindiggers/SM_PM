package com.example.smmoney.views.preferences

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.smmoney.R
import com.example.smmoney.database.Database
import com.example.smmoney.misc.Prefs
import com.example.smmoney.views.preferences.components.PreferenceCard
import com.example.smmoney.views.preferences.components.PreferenceClickRow
import com.example.smmoney.views.preferences.components.PreferenceDivider
import com.example.smmoney.views.preferences.components.PreferenceGroupHeader
import com.example.smmoney.views.preferences.components.PreferenceScaffold
import com.example.smmoney.views.preferences.components.PreferenceSwitchRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyPrefsScreen(
    onBack: () -> Unit
) {
    var homeCurrency by remember {
        val curr = Prefs.getStringPref(Prefs.HOMECURRENCYCODE)
        mutableStateOf(curr.ifBlank { "USD" })
    }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var multipleCurrencies by remember {
        mutableStateOf(Prefs.getBooleanPref(Prefs.MULTIPLECURRENCIES))
    }
    var updateExchangeRates by remember {
        mutableStateOf(Prefs.getBooleanPref(Prefs.UPDATEEXCHANGERATES))
    }

    PreferenceScaffold(
        title = stringResource(R.string.ACCOUNT_CURRENCY_LABEL),
        onBack = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            PreferenceGroupHeader(title = stringResource(R.string.ACCOUNT_CURRENCY_LABEL))

            PreferenceCard {
                PreferenceClickRow(
                    icon = Icons.Default.MonetizationOn,
                    title = stringResource(R.string.PREFERENCES_HOME_CURRENCY_TITLE),
                    subtitle = homeCurrency,
                    showChevron = true,
                    onClick = {
                        showCurrencyDialog = true
                    }
                )

                PreferenceDivider()

                PreferenceSwitchRow(
                    icon = Icons.Default.CurrencyExchange,
                    title = stringResource(R.string.PREFERENCES_MULTIPLE_CURRENCIES_TITLE),
                    subtitle = "Track accounts and transactions in foreign currencies",
                    checked = multipleCurrencies,
                    onCheckedChange = { isChecked ->
                        multipleCurrencies = isChecked
                        Prefs.setPref(Prefs.MULTIPLECURRENCIES, isChecked)
                        Database.setMultipleCurrencies(isChecked)
                    }
                )

                PreferenceDivider()

                PreferenceSwitchRow(
                    icon = Icons.Default.Sync,
                    title = stringResource(R.string.PREFS_UPDATEEXCHANGERATES),
                    subtitle = "Automatically update online exchange rates",
                    checked = updateExchangeRates,
                    enabled = multipleCurrencies,
                    onCheckedChange = { isChecked ->
                        updateExchangeRates = isChecked
                        Prefs.setPref(Prefs.UPDATEEXCHANGERATES, isChecked)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        if (showCurrencyDialog) {
            CurrencyPickerBottomSheet(
                selectedCurrencyCode = homeCurrency,
                onDismissRequest = { showCurrencyDialog = false },
                onCurrencySelected = { code, _ ->
                    homeCurrency = code
                    Prefs.setPref(Prefs.HOMECURRENCYCODE, code)
                    Database.setHomeCurrency(code)
                    showCurrencyDialog = false
                }
            )
        }
    }
}
