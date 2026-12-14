package com.example.smmoney.importexport

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.smmoney.importexport.ofx.ImportExportOFX
import com.example.smmoney.misc.Prefs
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader

enum class DetectedFileType(val displayName: String) {
    QIF("Quicken Interchange Format (QIF)"),
    CSV("Comma-Separated Values (CSV)"),
    OFX("Open Financial Exchange (OFX / QFX)"),
    TDF("Tab Delimited File (TDF)"),
    UNKNOWN("Unknown Format")
}

sealed class ImportTriageResult {
    data class Success(
        val tempFilePath: String,
        val fileType: DetectedFileType,
        val suggestedAccountName: String?,
        val sampleHeadersOrLines: List<String>,
        val estimatedRecordsCount: Int
    ) : ImportTriageResult()

    data class Error(val message: String) : ImportTriageResult()
}

object ImportEngine {
    private const val TAG = "ImportEngine"

    fun triageImportFile(context: Context, sourceUri: Uri): ImportTriageResult {
        val tempDir = File(context.cacheDir, "imports").apply { if (!exists()) mkdirs() }
        val tempFile = File(tempDir, "temp_import_${System.currentTimeMillis()}.dat")

        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            } ?: return ImportTriageResult.Error("Could not read the selected file.")

            if (tempFile.length() == 0L) {
                tempFile.delete()
                return ImportTriageResult.Error("The selected file is empty.")
            }

            var encodingStr = Prefs.getStringPref(Prefs.ENCODING)
            if (encodingStr.isEmpty()) encodingStr = "UTF-8"

            val headerLines = mutableListOf<String>()
            var totalLines = 0
            var detectedType = DetectedFileType.UNKNOWN
            var detectedAccount: String? = null

            BufferedReader(InputStreamReader(FileInputStream(tempFile), encodingStr)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line!!.trim()
                    totalLines++
                    if (headerLines.size < 10 && trimmed.isNotEmpty()) {
                        headerLines.add(trimmed)
                    }

                    // Triage format from content patterns
                    if (detectedType == DetectedFileType.UNKNOWN) {
                        if (trimmed.startsWith("!Type:") || trimmed.startsWith("!Account")) {
                            detectedType = DetectedFileType.QIF
                        } else if (trimmed.contains("<OFX>") || trimmed.contains("OFXHEADER:") || trimmed.contains("<STMTRS>")) {
                            detectedType = DetectedFileType.OFX
                        } else if (trimmed.contains("\t") && trimmed.split("\t").size >= 5) {
                            detectedType = DetectedFileType.TDF
                        } else if (trimmed.contains(",") && (trimmed.startsWith("\"Account\"") || trimmed.startsWith("Account,"))) {
                            detectedType = DetectedFileType.CSV
                        }
                    }

                    // Search for account hints
                    if (detectedAccount == null) {
                        if (trimmed.startsWith("N") && detectedType == DetectedFileType.QIF && headerLines.any { it.startsWith("!Account") }) {
                            detectedAccount = trimmed.substring(1).trim()
                        } else if (trimmed.contains("<ACCTID>")) {
                            val start = trimmed.indexOf("<ACCTID>") + 8
                            val end = trimmed.indexOf("</ACCTID>", start).let { if (it == -1) trimmed.length else it }
                            if (start < end) detectedAccount = trimmed.substring(start, end).trim()
                        }
                    }
                }
            }

            // Fallback triage if headers didn't strictly match markers
            if (detectedType == DetectedFileType.UNKNOWN) {
                if (headerLines.any { it.contains(",") && it.split(",").size >= 4 }) {
                    detectedType = DetectedFileType.CSV
                } else if (headerLines.any { it.startsWith("D") || it.startsWith("T") || it.startsWith("^") }) {
                    detectedType = DetectedFileType.QIF
                }
            }

            val estimatedRecords = when (detectedType) {
                DetectedFileType.QIF -> headerLines.count { it == "^" }.let { if (it > 0) it else totalLines / 6 }
                DetectedFileType.OFX -> totalLines / 8
                DetectedFileType.CSV, DetectedFileType.TDF -> if (totalLines > 1) totalLines - 1 else 0
                DetectedFileType.UNKNOWN -> totalLines
            }

            return ImportTriageResult.Success(
                tempFilePath = tempFile.absolutePath,
                fileType = detectedType,
                suggestedAccountName = detectedAccount,
                sampleHeadersOrLines = headerLines.take(5),
                estimatedRecordsCount = estimatedRecords.coerceAtLeast(1)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error triaging import file", e)
            tempFile.delete()
            return ImportTriageResult.Error("Failed to inspect file: ${e.localizedMessage ?: e.message}")
        }
    }

    fun executeImport(
        context: Context,
        tempFilePath: String,
        fileType: DetectedFileType,
        targetAccountName: String?
    ): Result<String> {
        return runCatching {
            val file = File(tempFilePath)
            if (!file.exists()) throw IllegalStateException("Import file no longer exists.")

            when (fileType) {
                DetectedFileType.QIF -> {
                    val qif = ImportExportQIF(tempFilePath, context)
                    if (!targetAccountName.isNullOrEmpty()) {
                        qif.accountNameBeingImported = targetAccountName
                    }
                    qif.importIntoDatabase()
                    "QIF import processed."
                }
                DetectedFileType.CSV -> {
                    val csv = ImportExportCSV(tempFilePath, context)
                    csv.importIntoDatabase()
                    "CSV import processed."
                }
                DetectedFileType.OFX -> {
                    val ofx = ImportExportOFX(context, tempFilePath)
                    ofx.importIntoDatabase()
                    "OFX import processed."
                }
                DetectedFileType.TDF -> {
                    val tdf = ImportExportTDF(tempFilePath, context)
                    tdf.importIntoDatabase()
                    "TDF import processed."
                }
                DetectedFileType.UNKNOWN -> {
                    throw IllegalArgumentException("Unsupported file type.")
                }
            }
        }.also {
            // Clean up cache file
            try {
                File(tempFilePath).delete()
            } catch (_: Exception) {
            }
        }
    }
}
