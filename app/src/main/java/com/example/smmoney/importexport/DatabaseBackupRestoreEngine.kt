package com.example.smmoney.importexport

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.util.Log
import com.example.smmoney.database.Database
import com.example.smmoney.misc.CalExt
import com.example.smmoney.misc.Prefs
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.Date
import java.util.GregorianCalendar

sealed class DatabaseTriageResult {
    data class Valid(
        val tempFilePath: String,
        val databaseVersion: Int,
        val accountsCount: Int,
        val transactionsCount: Int,
        val latestTransactionDate: String?,
        val willMigrate: Boolean
    ) : DatabaseTriageResult()

    data class Invalid(val reason: String) : DatabaseTriageResult()
}

object DatabaseBackupRestoreEngine {
    private const val TAG = "DbBackupRestore"
    private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

    fun getDatabaseFile(context: Context): File {
        return context.getDatabasePath("SMMoneyDB.sql")
    }

    fun backupToStream(context: Context, destinationUri: Uri): Result<Unit> {
        return runCatching {
            val dbFile = getDatabaseFile(context)
            if (!dbFile.exists()) {
                throw IOException("Database file does not exist.")
            }
            context.contentResolver.openOutputStream(destinationUri)?.use { outStream ->
                FileInputStream(dbFile).use { inStream ->
                    inStream.copyTo(outStream)
                }
                outStream.flush()
            } ?: throw IOException("Could not open destination stream.")
        }
    }

    fun generateBackupFileName(): String {
        val now = java.text.SimpleDateFormat("yyyy-MM-dd_HHmm", java.util.Locale.getDefault()).format(
            Date()
        )
        return "SMMoney_Database_Backup_$now.sql"
    }

    fun generateBackupShareSummary(): Pair<String, String> {
        val nowFormatted = java.text.SimpleDateFormat("d MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(
            Date()
        )
        val subject = "SMMoney Database Backup — $nowFormatted"
        val body = buildString {
            appendLine("SMMoney Database Backup")
            appendLine("----------------------------------------")
            appendLine("• Content: Full raw SQLite database file")
            appendLine("• Scope: All accounts, transactions, and preferences")
            appendLine("• Generated: $nowFormatted")
            appendLine("----------------------------------------")
            appendLine()
            appendLine("The database backup file is attached.")
        }
        return Pair(subject, body)
    }

    fun createBackupShareFile(context: Context): Result<File> {
        return runCatching {
            val dbFile = getDatabaseFile(context)
            if (!dbFile.exists()) {
                throw IOException("Database file does not exist.")
            }
            val backupsDir = File(context.cacheDir, "backups").apply { if (!exists()) mkdirs() }
            val fileName = generateBackupFileName()
            val shareFile = File(backupsDir, fileName)
            FileInputStream(dbFile).use { inStream ->
                FileOutputStream(shareFile).use { outStream ->
                    inStream.copyTo(outStream)
                    outStream.flush()
                }
            }
            shareFile
        }
    }

    fun triageDatabaseUri(context: Context, sourceUri: Uri): DatabaseTriageResult {
        val tempFile = File(context.cacheDir, "temp_restore_inspect.db")
        try {
            if (tempFile.exists()) tempFile.delete()

            // Copy selected URI to sandbox cache
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            } ?: return DatabaseTriageResult.Invalid("Unable to open the selected file.")

            if (tempFile.length() < 100) {
                tempFile.delete()
                return DatabaseTriageResult.Invalid("The selected file is empty or too small to be a database.")
            }

            // Verify SQLite 3 header magic
            val headerBytes = ByteArray(16)
            FileInputStream(tempFile).use { it.read(headerBytes) }
            if (!headerBytes.contentEquals(SQLITE_HEADER)) {
                tempFile.delete()
                return DatabaseTriageResult.Invalid("The selected file is not a valid SQLite database.")
            }

            // Open read-only and inspect schema
            val inspectedDb = SQLiteDatabase.openDatabase(
                tempFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            inspectedDb.use { db ->
                // Check for core tables
                val requiredTables = setOf("preferences", "accounts", "transactions")
                val foundTables = mutableSetOf<String>()
                db.rawQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name IN ('preferences', 'accounts', 'transactions')",
                    null
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        foundTables.add(cursor.getString(0).lowercase())
                    }
                }

                if (!foundTables.containsAll(requiredTables)) {
                    tempFile.delete()
                    return DatabaseTriageResult.Invalid("The file is a valid SQLite file, but does not contain PocketMoney tables.")
                }

                // Read databaseVersion from preferences
                var version = 1
                db.rawQuery("SELECT databaseVersion FROM preferences WHERE rowid=1", null).use { cursor ->
                    if (cursor.moveToFirst()) {
                        version = cursor.getInt(0)
                    }
                }

                if (version > Database.DATABASE_VERSION_CURRENT) {
                    tempFile.delete()
                    return DatabaseTriageResult.Invalid("This backup was created by a newer version of the app (schema v$version vs current v${Database.DATABASE_VERSION_CURRENT}). Please update the app to restore it.")
                }

                // Count active accounts
                var accountsCount = 0
                db.rawQuery("SELECT count(*) FROM accounts WHERE deleted=0", null).use { cursor ->
                    if (cursor.moveToFirst()) {
                        accountsCount = cursor.getInt(0)
                    }
                }

                // Count active transactions and find newest date
                var transactionsCount = 0
                var newestDateStr: String? = null
                db.rawQuery("SELECT count(*), max(date) FROM transactions WHERE deleted=0", null).use { cursor ->
                    if (cursor.moveToFirst()) {
                        transactionsCount = cursor.getInt(0)
                        if (!cursor.isNull(1)) {
                            val maxSeconds = cursor.getLong(1)
                            if (maxSeconds > 0) {
                                val cal = GregorianCalendar().apply { time = Date(maxSeconds * 1000) }
                                newestDateStr = CalExt.descriptionWithMediumDate(cal)
                            }
                        }
                    }
                }

                return DatabaseTriageResult.Valid(
                    tempFilePath = tempFile.absolutePath,
                    databaseVersion = version,
                    accountsCount = accountsCount,
                    transactionsCount = transactionsCount,
                    latestTransactionDate = newestDateStr,
                    willMigrate = (version < Database.DATABASE_VERSION_CURRENT)
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error inspecting database", e)
            tempFile.delete()
            return DatabaseTriageResult.Invalid("Failed to inspect database: ${e.localizedMessage ?: e.message}")
        }
    }

    fun executeRestore(context: Context, tempFilePath: String): Result<Unit> {
        return runCatching {
            val tempFile = File(tempFilePath)
            if (!tempFile.exists()) {
                throw IOException("Temporary restore file not found.")
            }

            val targetDbFile = getDatabaseFile(context)

            // Close existing connections
            Database.closeDBAndNullify()

            // Ensure directory exists
            targetDbFile.parentFile?.let { parent ->
                if (!parent.exists()) parent.mkdirs()
            }

            // Copy tempFile over target database
            FileInputStream(tempFile).use { input ->
                FileOutputStream(targetDbFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            }

            // Clean up temp file
            tempFile.delete()

            // Re-initialize database & run migrations
            Database.loadDatabasePreferences()
            Prefs.initialize()
            Log.i(TAG, "Database successfully restored from $tempFilePath")
        }
    }
}
