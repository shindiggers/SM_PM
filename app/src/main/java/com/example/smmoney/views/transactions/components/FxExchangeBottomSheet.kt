package com.example.smmoney.views.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R
import com.example.smmoney.misc.ExchangeRateClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FxExchangeBottomSheet(
    sheetState: SheetState,
    initialForeignAmount: Double,
    initialExchangeRate: Double,
    foreignCurrency: String,
    accountCurrency: String,
    onDismissRequest: () -> Unit,
    onApplyFx: (rate: Double, accountAmount: Double) -> Unit
) {
    var exchangeRate by remember { mutableDoubleStateOf(if (initialExchangeRate > 0) initialExchangeRate else 1.0) }
    var accountAmount by remember { mutableDoubleStateOf(initialForeignAmount * if (initialExchangeRate > 0) initialExchangeRate else 1.0) }

    var rateText by remember { mutableStateOf(String.format(Locale.US, "%.6f", exchangeRate)) }
    var accountAmountText by remember { mutableStateOf(String.format(Locale.US, "%.2f", accountAmount)) }

    var isFetchingLiveRate by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.GENERAL_EXCHANGERATE),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fixed Foreign Amount Reference Card
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transaction Amount ($foreignCurrency)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f", initialForeignAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Row 1: Exchange Rate with live Globe fetcher
            OutlinedTextField(
                value = rateText,
                onValueChange = { str ->
                    rateText = str
                    val r = str.toDoubleOrNull()
                    if (r != null && r > 0) {
                        exchangeRate = r
                        accountAmount = abs(initialForeignAmount * r)
                        accountAmountText = String.format(Locale.US, "%.2f", accountAmount)
                    }
                },
                label = { Text("Exchange Rate ($foreignCurrency → $accountCurrency)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                trailingIcon = {
                    if (isFetchingLiveRate) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = {
                            scope.launch {
                                isFetchingLiveRate = true
                                withContext(Dispatchers.IO) {
                                    ExchangeRateClass(false) { rate ->
                                        if (rate > 0) {
                                            exchangeRate = rate
                                            rateText = String.format(Locale.US, "%.6f", rate)
                                            accountAmount = abs(initialForeignAmount * rate)
                                            accountAmountText = String.format(Locale.US, "%.2f", accountAmount)
                                        }
                                        isFetchingLiveRate = false
                                    }.lookupExchangeRate("latest", foreignCurrency, accountCurrency, null)
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Fetch live online rate",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Row 2: Converted Account Currency Amount
            OutlinedTextField(
                value = accountAmountText,
                onValueChange = { str ->
                    accountAmountText = str
                    val a = str.toDoubleOrNull()
                    if (a != null && a >= 0 && initialForeignAmount > 0) {
                        accountAmount = a
                        exchangeRate = abs(a / initialForeignAmount)
                        rateText = String.format(Locale.US, "%.6f", exchangeRate)
                    }
                },
                label = { Text("Converted Amount ($accountCurrency)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onApplyFx(exchangeRate, accountAmount)
                    onDismissRequest()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(stringResource(R.string.GENERAL_DONE), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
