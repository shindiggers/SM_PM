package com.example.smmoney.views.transactions.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smmoney.R

data class SortOption(
    val id: String,
    val label: String
)

@Composable
fun RegisterSortDialog(
    currentSortField: String,
    isDescending: Boolean,
    onDismissRequest: () -> Unit,
    onApplySort: (sortField: String, isDescending: Boolean) -> Unit
) {
    val sortOptions = listOf(
        SortOption(stringResource(R.string.GENERAL_DATE), "Date"),
        SortOption(stringResource(R.string.TRANSACTION_SORTDATEAMOUNT), "Date, Amount"),
        SortOption(stringResource(R.string.GENERAL_PAYEE), "Payee"),
        SortOption(stringResource(R.string.GENERAL_AMOUNT), "Amount"),
        SortOption(stringResource(R.string.GENERAL_ID), "Check # / ID"),
        SortOption(stringResource(R.string.GENERAL_CATEGORY), "Category"),
        SortOption(stringResource(R.string.GENERAL_CLEARED), "Cleared Status")
    )

    var selectedField by remember { mutableStateOf(currentSortField.ifEmpty { sortOptions.first().id }) }
    var selectedDescending by remember { mutableStateOf(isDescending) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(R.string.TRANSACTIONS_OPTIONS_SORTON),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Direction Toggle (Newest First vs Oldest First / Ascending vs Descending)
                Text(
                    text = stringResource(R.string.TRANSACTIONS_OPTIONS_SORTORDER),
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { selectedDescending = true }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = selectedDescending, onClick = { selectedDescending = true })
                            Text(stringResource(R.string.TRANSACTIONS_OPTIONS_DESCENDING), fontSize = 13.sp)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { selectedDescending = false }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(selected = !selectedDescending, onClick = { selectedDescending = false })
                            Text(stringResource(R.string.TRANSACTIONS_OPTIONS_ASCENDING), fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(10.dp))

                // Sort Field Options
                Text(
                    text = "SORT CRITERIA",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column {
                    sortOptions.forEach { opt ->
                        val isSelected = selectedField.equals(opt.id, ignoreCase = true) || selectedField.equals(opt.label, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedField = opt.id }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedField = opt.id }
                            )
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApplySort(selectedField, selectedDescending)
                    onDismissRequest()
                }
            ) {
                Text(stringResource(R.string.GENERAL_DONE))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.GENERAL_CANCEL))
            }
        }
    )
}
