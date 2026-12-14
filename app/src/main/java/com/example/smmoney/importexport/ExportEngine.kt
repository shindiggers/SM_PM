package com.example.smmoney.importexport

import android.content.Context
import android.net.Uri
import com.example.smmoney.database.TransactionDB
import com.example.smmoney.importexport.ofx.ImportExportOFX
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Enums
import com.example.smmoney.records.FilterClass
import com.example.smmoney.records.TransactionClass
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.ArrayList
import java.util.GregorianCalendar

enum class ExportFormat(val extension: String, val mimeType: String, val displayName: String) {
    CSV("csv", "text/csv", "CSV"),
    QIF("qif", "text/plain", "QIF"),
    OFX("ofx", "application/x-ofx", "OFX / QFX"),
    TDF("txt", "text/plain", "TDF (Tab Delimited)")
}

enum class ExportDateRange(val title: String) {
    ALL("All Dates"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    THIS_YEAR("This Year"),
    CUSTOM("Custom Date Range")
}

enum class ExportStatus(val title: String) {
    ALL("All Transactions"),
    CLEARED_ONLY("Cleared Only"),
    UNCLEARED_ONLY("Uncleared Only")
}

data class ExportConfig(
    val format: ExportFormat = ExportFormat.CSV,
    val allAccounts: Boolean = true,
    val selectedAccounts: Set<String> = emptySet(),
    val dateRange: ExportDateRange = ExportDateRange.ALL,
    val customStartDate: GregorianCalendar? = null,
    val customEndDate: GregorianCalendar? = null,
    val status: ExportStatus = ExportStatus.ALL
)

object ExportEngine {

    fun buildFilter(config: ExportConfig): FilterClass {
        val filter = FilterClass()
        filter.type = Enums.kTransactionTypeAll

        if (config.allAccounts || config.selectedAccounts.isEmpty()) {
            filter.account = ""
        } else {
            filter.account = config.selectedAccounts.joinToString(";")
        }

        val context = com.example.smmoney.SMMoney.getAppContext()
        when (config.dateRange) {
            ExportDateRange.ALL -> {
                filter.date = ""
            }
            ExportDateRange.THIS_MONTH -> {
                filter.date = context.getString(com.example.smmoney.R.string.FILTER_DATES_THISMONTH)
            }
            ExportDateRange.LAST_MONTH -> {
                filter.date = context.getString(com.example.smmoney.R.string.FILTER_DATES_LASTMONTH)
            }
            ExportDateRange.THIS_YEAR -> {
                filter.date = context.getString(com.example.smmoney.R.string.FILTER_DATES_THISYEAR)
            }
            ExportDateRange.CUSTOM -> {
                filter.date = context.getString(com.example.smmoney.R.string.FILTER_DATES_CUSTOM)
                filter.dateFrom = config.customStartDate
                filter.dateTo = config.customEndDate
            }
        }

        when (config.status) {
            ExportStatus.ALL -> filter.cleared = Enums.kClearedDoesntMatter
            ExportStatus.CLEARED_ONLY -> filter.cleared = Enums.kClearedCleared
            ExportStatus.UNCLEARED_ONLY -> filter.cleared = Enums.kClearedUncleared
        }

        return filter
    }

    fun queryTransactions(filter: FilterClass): ArrayList<TransactionClass> {
        return TransactionDB.queryWithFilterOrderByAccount(filter)
    }

    fun exportToStream(
        context: Context,
        format: ExportFormat,
        transactions: ArrayList<TransactionClass>,
        filter: FilterClass,
        outputStream: OutputStream
    ): Result<Unit> {
        return runCatching {
            when (format) {
                ExportFormat.CSV -> {
                    val csv = ImportExportCSV(context)
                    csv.setFilter(filter)
                    csv.exportToStream(outputStream, transactions)
                }
                ExportFormat.QIF -> {
                    val qif = ImportExportQIF(context)
                    qif.setFilter(filter)
                    qif.exportToStream(outputStream, transactions)
                }
                ExportFormat.OFX -> {
                    val ofx = ImportExportOFX(context, "")
                    ofx.exportToStream(outputStream, transactions)
                }
                ExportFormat.TDF -> {
                    val tdf = ImportExportTDF(context)
                    tdf.setFilter(filter)
                    tdf.exportToStream(outputStream, transactions)
                }
            }
        }
    }

    fun generateFileName(config: ExportConfig): String {
        val accountPart = if (config.allAccounts || config.selectedAccounts.isEmpty()) {
            "All_Accounts"
        } else if (config.selectedAccounts.size == 1) {
            config.selectedAccounts.first().replace(Regex("[^a-zA-Z0-9_-]"), "_").take(25)
        } else if (config.selectedAccounts.size == 2) {
            config.selectedAccounts.joinToString("_") { it.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(12) }
        } else {
            "${config.selectedAccounts.size}_Accounts"
        }

        val datePart = when (config.dateRange) {
            ExportDateRange.ALL -> "All_Dates"
            ExportDateRange.THIS_MONTH -> "This_Month"
            ExportDateRange.LAST_MONTH -> "Last_Month"
            ExportDateRange.THIS_YEAR -> "This_Year"
            ExportDateRange.CUSTOM -> {
                val start = config.customStartDate?.let { CalExt.descriptionWithShortDate(it).replace("/", "-") } ?: "Start"
                val end = config.customEndDate?.let { CalExt.descriptionWithShortDate(it).replace("/", "-") } ?: "End"
                "${start}_to_${end}"
            }
        }

        val now = java.text.SimpleDateFormat("yyyy-MM-dd_HHmm", java.util.Locale.getDefault()).format(java.util.Date())
        return "SMMoney_${accountPart}_${datePart}_$now.${config.format.extension}"
    }

    fun generateShareSummary(
        config: ExportConfig,
        transactionsCount: Int
    ): Pair<String, String> {
        val nowFormatted = java.text.SimpleDateFormat("d MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        val subject = "SMMoney Export (${config.format.displayName}) — $nowFormatted"

        val accountsDesc = if (config.allAccounts || config.selectedAccounts.isEmpty()) {
            "All Accounts"
        } else if (config.selectedAccounts.size <= 3) {
            config.selectedAccounts.joinToString(", ")
        } else {
            "${config.selectedAccounts.size} accounts selected"
        }

        val dateRangeDesc = when (config.dateRange) {
            ExportDateRange.ALL -> "All Dates"
            ExportDateRange.THIS_MONTH -> "This Month"
            ExportDateRange.LAST_MONTH -> "Last Month"
            ExportDateRange.THIS_YEAR -> "This Year"
            ExportDateRange.CUSTOM -> {
                val start = config.customStartDate?.let { CalExt.descriptionWithMediumDate(it) } ?: "Beginning"
                val end = config.customEndDate?.let { CalExt.descriptionWithMediumDate(it) } ?: "Latest"
                "$start – $end"
            }
        }

        val statusDesc = when (config.status) {
            ExportStatus.ALL -> "All Transactions"
            ExportStatus.CLEARED_ONLY -> "Cleared Only"
            ExportStatus.UNCLEARED_ONLY -> "Uncleared Only"
        }

        val body = buildString {
            appendLine("SMMoney Transaction Export")
            appendLine("----------------------------------------")
            appendLine("• Format: ${config.format.displayName}")
            appendLine("• Accounts: $accountsDesc")
            appendLine("• Date Range: $dateRangeDesc")
            appendLine("• Status: $statusDesc")
            appendLine("• Exported: $transactionsCount transaction(s)")
            appendLine("• Generated: $nowFormatted")
            appendLine("----------------------------------------")
            appendLine()
            appendLine("The exported file is attached.")
        }

        return Pair(subject, body)
    }

    fun exportToUri(
        context: Context,
        uri: Uri,
        format: ExportFormat,
        transactions: ArrayList<TransactionClass>,
        filter: FilterClass
    ): Result<Unit> {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                exportToStream(context, format, transactions, filter, output).getOrThrow()
            } ?: throw IOException("Could not open destination stream for $uri")
        }
    }

    fun createShareFile(
        context: Context,
        config: ExportConfig,
        transactions: ArrayList<TransactionClass>,
        filter: FilterClass
    ): Result<File> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
            val fileName = generateFileName(config)
            val shareFile = File(exportDir, fileName)
            FileOutputStream(shareFile).use { output ->
                exportToStream(context, config.format, transactions, filter, output).getOrThrow()
            }
            shareFile
        }
    }
}
