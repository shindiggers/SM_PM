package com.example.smmoney.views.transactions.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.misc.CurrencyExt
import kotlin.math.max
import kotlin.math.round

enum class FeeStructureType {
    FIXED_ONLY,
    PERCENT_ONLY,
    FIXED_PLUS_PERCENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFeeBottomSheet(
    sheetState: SheetState,
    accountCurrency: String,
    baseTransactionAmount: Double,
    defaultFeeAmount: Double,
    isAccountDefaultPercent: Boolean,
    onDismissRequest: () -> Unit,
    onApplyFee: (feeAmount: Double, memo: String) -> Unit
) {
    val initialType = remember {
        if (isAccountDefaultPercent && defaultFeeAmount > 0.0) {
            FeeStructureType.PERCENT_ONLY
        } else if (defaultFeeAmount > 0.0) {
            FeeStructureType.FIXED_ONLY
        } else {
            FeeStructureType.FIXED_ONLY
        }
    }

    var selectedType by remember { mutableStateOf(initialType) }

    var fixedFeeInput by remember {
        mutableStateOf(
            if (!isAccountDefaultPercent && defaultFeeAmount > 0.0) {
                String.format(java.util.Locale.US, "%.2f", defaultFeeAmount)
            } else ""
        )
    }

    var percentFeeInput by remember {
        mutableStateOf(
            if (isAccountDefaultPercent && defaultFeeAmount > 0.0) {
                String.format(java.util.Locale.US, "%.2f", defaultFeeAmount)
            } else ""
        )
    }

    var minFeeInput by remember { mutableStateOf("") }

    val fixedAmount = fixedFeeInput.toDoubleOrNull() ?: 0.0
    val percentValue = percentFeeInput.toDoubleOrNull() ?: 0.0
    val minFeeValue = minFeeInput.toDoubleOrNull() ?: 0.0

    // Calculate total resulting fee
    val computedFee = remember(selectedType, fixedAmount, percentValue, minFeeValue, baseTransactionAmount) {
        val absBase = kotlin.math.abs(baseTransactionAmount)
        when (selectedType) {
            FeeStructureType.FIXED_ONLY -> fixedAmount
            FeeStructureType.PERCENT_ONLY -> {
                val calculated = (absBase * (percentValue / 100.0))
                val withMin = if (minFeeValue > 0.0) max(calculated, minFeeValue) else calculated
                round(withMin * 100.0) / 100.0
            }
            FeeStructureType.FIXED_PLUS_PERCENT -> {
                val pctPart = (absBase * (percentValue / 100.0))
                val pctWithMin = if (minFeeValue > 0.0) max(pctPart, minFeeValue) else pctPart
                val total = fixedAmount + pctWithMin
                round(total * 100.0) / 100.0
            }
        }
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
                .imePadding()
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
                        text = "Transaction Fee",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Calculate fee charged by bank / card",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismissRequest) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fee Type Segmented Control
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        FeeStructureType.FIXED_ONLY to "Fixed",
                        FeeStructureType.PERCENT_ONLY to "Percentage",
                        FeeStructureType.FIXED_PLUS_PERCENT to "Fixed + %"
                    ).forEach { (type, label) ->
                        val isSelected = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedType = type }
                                .padding(vertical = 8.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Inputs based on selected fee structure
            when (selectedType) {
                FeeStructureType.FIXED_ONLY -> {
                    OutlinedTextField(
                        value = fixedFeeInput,
                        onValueChange = { fixedFeeInput = it },
                        label = { Text("Fixed Fee Amount") },
                        placeholder = { Text("0.00") },
                        prefix = {
                            Text(
                                text = java.util.Currency.getInstance(accountCurrency)?.symbol ?: accountCurrency,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                FeeStructureType.PERCENT_ONLY -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = percentFeeInput,
                            onValueChange = { percentFeeInput = it },
                            label = { Text("Rate (%)", maxLines = 1) },
                            placeholder = { Text("e.g. 2.75") },
                            suffix = { Text("%", fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = minFeeInput,
                            onValueChange = { minFeeInput = it },
                            label = { Text("Min Fee", maxLines = 1) },
                            placeholder = { Text("0.00") },
                            prefix = {
                                Text(
                                    text = try { java.util.Currency.getInstance(accountCurrency)?.symbol ?: accountCurrency } catch (_: Exception) { accountCurrency },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                FeeStructureType.FIXED_PLUS_PERCENT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = fixedFeeInput,
                            onValueChange = { fixedFeeInput = it },
                            label = { Text("Fixed Fee", maxLines = 1) },
                            placeholder = { Text("0.00") },
                            prefix = {
                                Text(
                                    text = try { java.util.Currency.getInstance(accountCurrency)?.symbol ?: accountCurrency } catch (_: Exception) { accountCurrency },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = percentFeeInput,
                            onValueChange = { percentFeeInput = it },
                            label = { Text("Rate (%)", maxLines = 1) },
                            placeholder = { Text("2.5") },
                            suffix = { Text("%", fontWeight = FontWeight.Bold) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = minFeeInput,
                        onValueChange = { minFeeInput = it },
                        label = { Text("Minimum Fee Threshold (Optional)") },
                        placeholder = { Text("0.00") },
                        prefix = {
                            Text(
                                text = try { java.util.Currency.getInstance(accountCurrency)?.symbol ?: accountCurrency } catch (_: Exception) { accountCurrency },
                                fontWeight = FontWeight.Bold
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Calculation Summary Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Base Transaction:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyExt.amountAsCurrency(baseTransactionAmount, accountCurrency),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Calculated Fee:",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = CurrencyExt.amountAsCurrency(computedFee, accountCurrency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val memoDescription = when (selectedType) {
                            FeeStructureType.FIXED_ONLY -> "Fee: ${CurrencyExt.amountAsCurrency(fixedAmount, accountCurrency)}"
                            FeeStructureType.PERCENT_ONLY -> "Fee: $percentValue%"
                            FeeStructureType.FIXED_PLUS_PERCENT -> "Fee: ${CurrencyExt.amountAsCurrency(fixedAmount, accountCurrency)} + $percentValue%"
                        }
                        onApplyFee(computedFee, memoDescription)
                        onDismissRequest()
                    },
                    enabled = computedFee > 0.0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Apply Fee Split (${CurrencyExt.amountAsCurrency(computedFee, accountCurrency)})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
