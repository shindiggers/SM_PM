package com.example.smmoney.views.datatransfers

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.example.smmoney.importexport.DatabaseBackupRestoreEngine
import com.example.smmoney.importexport.DatabaseTriageResult
import com.example.smmoney.importexport.ExportConfig
import com.example.smmoney.importexport.ExportEngine
import com.example.smmoney.importexport.ImportEngine
import com.example.smmoney.importexport.ImportTriageResult
import com.example.smmoney.misc.PocketMoneyThemes
import com.example.smmoney.theme.SMMoneyTheme
import com.example.smmoney.views.PocketMoneyActivity
import java.io.File

class DataTransfersActivity : PocketMoneyActivity() {

    private var currentScreen by mutableStateOf("TRANSFERS_HUB")

    // Database triage state
    private var pendingDatabaseTriage by mutableStateOf<DatabaseTriageResult?>(null)

    // Import triage state
    private var pendingImportTriage by mutableStateOf<ImportTriageResult?>(null)

    // Transient export config when user picks "Save to File"
    private var pendingExportConfig: ExportConfig? = null

    // SAF Activity Result Launchers
    private val saveBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/x-sqlite3")
    ) { destinationUri ->
        if (destinationUri != null) {
            val result = DatabaseBackupRestoreEngine.backupToStream(this, destinationUri)
            if (result.isSuccess) {
                Toast.makeText(this, "Database backup saved successfully.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Backup failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private val restoreDatabasePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { sourceUri ->
        if (sourceUri != null) {
            val triage = DatabaseBackupRestoreEngine.triageDatabaseUri(this, sourceUri)
            pendingDatabaseTriage = triage
        }
    }

    private val importFilePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { sourceUri ->
        if (sourceUri != null) {
            val triage = ImportEngine.triageImportFile(this, sourceUri)
            pendingImportTriage = triage
        }
    }

    private val exportSaveLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { destinationUri ->
        val config = pendingExportConfig
        if (destinationUri != null && config != null) {
            val filter = ExportEngine.buildFilter(config)
            val transactions = ExportEngine.queryTransactions(filter)
            val result = ExportEngine.exportToUri(this, destinationUri, config.format, transactions, filter)
            if (result.isSuccess) {
                Toast.makeText(this, "Exported ${transactions.size} transaction(s) successfully.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Export failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
        pendingExportConfig = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(PocketMoneyThemes.preferenceScreenTheme())
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        setContent {
            SMMoneyTheme {
                if (currentScreen == "QIF_OPTIONS") {
                    QifOptionsScreen(
                        onNavigateBack = { currentScreen = "TRANSFERS_HUB" }
                    )
                } else {
                    DataTransfersScreen(
                        onNavigateBack = { finish() },
                        onNavigateToQifOptions = { currentScreen = "QIF_OPTIONS" },
                        onBackupDatabaseSave = {
                            val suggestedName = DatabaseBackupRestoreEngine.generateBackupFileName()
                            saveBackupLauncher.launch(suggestedName)
                        },
                        onBackupDatabaseShare = {
                            val (subject, body) = DatabaseBackupRestoreEngine.generateBackupShareSummary()
                            val shareResult = DatabaseBackupRestoreEngine.createBackupShareFile(this)
                            shareResult.onSuccess { file ->
                                Toast.makeText(this, "Prepared database backup. Opening share...", Toast.LENGTH_SHORT).show()
                                shareFile(file, "application/octet-stream", subject, body)
                            }.onFailure { err ->
                                Toast.makeText(this, "Failed to prepare backup: ${err.message}", Toast.LENGTH_LONG).show()
                            }
                        },
                        onRestoreDatabasePick = {
                            restoreDatabasePicker.launch(arrayOf("*/*"))
                        },
                        onExecuteRestoreDatabase = { tempPath ->
                            val restoreResult = DatabaseBackupRestoreEngine.executeRestore(this, tempPath)
                            if (restoreResult.isSuccess) {
                                Toast.makeText(this, "Database restored successfully!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Restore failed: ${restoreResult.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        },
                        pendingDatabaseTriage = pendingDatabaseTriage,
                        onDismissDatabaseTriage = { pendingDatabaseTriage = null },
                        onImportFilePick = {
                            importFilePicker.launch(arrayOf("*/*"))
                        },
                        pendingImportTriage = pendingImportTriage,
                        onDismissImportTriage = { pendingImportTriage = null },
                        onExecuteImport = { tempPath, fileType, targetAccount ->
                            val result = ImportEngine.executeImport(this, tempPath, fileType, targetAccount)
                            if (result.isSuccess) {
                                Toast.makeText(this, "Import complete!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Import failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        },
                        onExportSaveToDevice = { config ->
                            pendingExportConfig = config
                            val suggestedName = ExportEngine.generateFileName(config)
                            exportSaveLauncher.launch(suggestedName)
                        },
                        onExportShare = { config ->
                            val filter = ExportEngine.buildFilter(config)
                            val transactions = ExportEngine.queryTransactions(filter)
                            val (subject, body) = ExportEngine.generateShareSummary(config, transactions.size)
                            val shareResult = ExportEngine.createShareFile(this, config, transactions, filter)
                            shareResult.onSuccess { file ->
                                Toast.makeText(this, "Prepared ${transactions.size} transaction(s). Opening share...", Toast.LENGTH_SHORT).show()
                                shareFile(file, config.format.mimeType, subject, body)
                            }.onFailure { err ->
                                Toast.makeText(this, "Failed to prepare export: ${err.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun shareFile(file: File, mimeType: String, subject: String, body: String = "$subject\n\nGenerated by SMMoney.") {
        val uri: Uri = FileProvider.getUriForFile(this, "com.example.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            clipData = android.content.ClipData.newRawUri(subject, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "Share file via").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(chooser)
    }
}
