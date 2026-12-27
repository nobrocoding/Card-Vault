package com.example.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportManager {

    const val CARDS_BACKUP_FILE_NAME = "cardvault_cards_backup.json"
    const val PASSES_BACKUP_FILE_NAME = "cardvault_passes_backup.json"

    fun generateBackupFileName(): String {
        val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return "cardvault_backup_$dateStr.json"
    }

    /**
     * Saves JSON backup directly into user's Downloads directory.
     * Uses MediaStore.Downloads on Android 10+ (API 29+) which requires zero runtime permissions
     * and immediately creates a visible file in the device's Downloads folder.
     */
    fun saveJsonToDownloads(
        context: Context,
        jsonString: String,
        fileName: String = generateBackupFileName()
    ): Result<String> {
        val safeName = fileName.trim().ifBlank { generateBackupFileName() }
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    ?: return saveToAppStorageFallback(context, jsonString, safeName)

                resolver.openOutputStream(uri)?.use { os ->
                    os.write(jsonString.toByteArray(Charsets.UTF_8))
                    os.flush()
                } ?: return saveToAppStorageFallback(context, jsonString, safeName)

                Result.success("Saved to Downloads/$safeName")
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val targetFile = File(downloadsDir, safeName)
                targetFile.writeText(jsonString, Charsets.UTF_8)
                Result.success("Saved to Downloads/$safeName")
            }
        } catch (e: Exception) {
            saveToAppStorageFallback(context, jsonString, safeName)
        }
    }

    private fun saveToAppStorageFallback(context: Context, jsonString: String, fileName: String): Result<String> {
        return try {
            val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: context.filesDir
            if (!docsDir.exists()) docsDir.mkdirs()
            val file = File(docsDir, fileName)
            file.writeText(jsonString, Charsets.UTF_8)
            Result.success("Saved to Documents/$fileName")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Shares backup JSON file securely via Android Share Sheet using FileProvider.
     */
    fun shareBackupFile(
        context: Context,
        jsonString: String,
        fileName: String = generateBackupFileName(),
        subject: String = "CardVault Encrypted Backup"
    ): Result<Unit> {
        return try {
            val safeName = fileName.trim().ifBlank { generateBackupFileName() }
            val cacheFile = File(context.cacheDir, safeName)
            cacheFile.writeText(jsonString, Charsets.UTF_8)

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, "CardVault backup export file for device migration.")
                clipData = ClipData.newRawUri("CardVault Backup", contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share CardVault Backup").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
