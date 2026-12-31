package com.example.smmoney.views.transactions.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.smmoney.R
import com.example.smmoney.database.TransactionDB
import com.example.smmoney.importexport.ImportExportCSV
import com.example.smmoney.importexport.ImportExportQIF
import com.example.smmoney.records.FilterClass
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RegisterExportDialog(
    accountName: String?,
    onDismissRequest: () -> Unit
) {
    var exportFormat by remember { mutableStateOf("CSV") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Export Transactions",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Export visible transactions for ${accountName ?: "All Accounts"}:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        listOf(
                            "CSV" to "CSV (Spreadsheet / Excel format)",
                            "QIF" to "QIF (Quicken Interchange Format)"
                        ).forEach { (format, description) ->
                            val isSelected = exportFormat == format
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { exportFormat = format }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { exportFormat = format }
                                )
                                Column(modifier = Modifier.padding(start = 8.dp)) {
                                    Text(format, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                    executeExport(context, accountName, exportFormat)
                }
            ) {
                Text("Export & Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.GENERAL_CANCEL))
            }
        }
    )
}

private fun executeExport(context: Context, accountName: String?, format: String) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val filter = FilterClass()
            if (!accountName.isNullOrBlank()) {
                filter.account = accountName
            }
            val rawList = TransactionDB.queryWithFilter(filter) ?: arrayListOf()
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val baseName = (accountName?.filter { it.isLetterOrDigit() } ?: "All_Transactions") + "_$timeStamp"
            val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

            val exportFile: File
            if (format == "QIF") {
                exportFile = File(exportDir, "$baseName.qif")
                val exporter = ImportExportQIF(exportFile.absolutePath, context)
                FileOutputStream(exportFile).use { fos ->
                    exporter.exportToStream(fos, rawList)
                }
            } else {
                exportFile = File(exportDir, "$baseName.csv")
                val exporter = ImportExportCSV(exportFile.absolutePath, context)
                FileOutputStream(exportFile).use { fos ->
                    exporter.exportToStream(fos, rawList)
                }
            }

            if (exportFile.exists()) {
                val uri = FileProvider.getUriForFile(context, "com.example.fileprovider", exportFile)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = if (format == "QIF") "application/qif" else "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "PocketMoney Export - ${accountName ?: "All"}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Export File").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        } catch (_: Exception) {
        }
    }
}
