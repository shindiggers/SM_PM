package com.example.smmoney.views.transactions.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

@Composable
fun AdjustBalanceDialog(
    accountName: String,
    currencyCode: String,
    onDismissRequest: () -> Unit,
    onConfirmAdjustment: (statementBalance: Double, onlyCleared: Boolean) -> Unit
) {
    var statementInput by remember { mutableStateOf("") }
    var isNegative by remember { mutableStateOf(false) }
    var onlyCleared by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(R.string.TOOLS_RECONCILE),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Enter the ending balance from your bank statement for $accountName:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = statementInput,
                    onValueChange = { input ->
                        // If user types a minus sign directly, toggle negative
                        if (input.startsWith("-")) {
                            isNegative = true
                            statementInput = input.removePrefix("-")
                        } else {
                            statementInput = input
                        }
                    },
                    label = { Text("Statement Balance") },
                    placeholder = { Text("0.00") },
                    prefix = {
                        val sym = try { java.util.Currency.getInstance(currencyCode)?.symbol ?: currencyCode } catch (_: Exception) { currencyCode }
                        Text(
                            text = if (isNegative) "-$sym " else "$sym ",
                            fontWeight = FontWeight.Bold,
                            color = if (isNegative) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingIcon = {
                        // Quick +/- sign toggle button right inside the text box!
                        Surface(
                            onClick = { isNegative = !isNegative },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isNegative) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = if (isNegative) "- Negative" else "+ Positive",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isNegative) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Reconcile against:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onlyCleared = true }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = onlyCleared, onClick = { onlyCleared = true })
                            Column(modifier = Modifier.padding(start = 6.dp)) {
                                Text("Cleared Balance (Standard)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Compares against cleared transactions only", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onlyCleared = false }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = !onlyCleared, onClick = { onlyCleared = false })
                            Column(modifier = Modifier.padding(start = 6.dp)) {
                                Text("Overall Current Balance", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Compares against all entered transactions", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val rawAmount = statementInput.toDoubleOrNull()
                    if (rawAmount != null) {
                        val finalAmount = if (isNegative) -kotlin.math.abs(rawAmount) else kotlin.math.abs(rawAmount)
                        onConfirmAdjustment(finalAmount, onlyCleared)
                        onDismissRequest()
                    }
                },
                enabled = statementInput.toDoubleOrNull() != null
            ) {
                Text(stringResource(R.string.GENERAL_OK))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.GENERAL_CANCEL))
            }
        }
    )
}
