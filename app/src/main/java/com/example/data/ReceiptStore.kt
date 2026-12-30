package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Copies picked receipt photos into app-private internal storage so entries remain durable offline
 * without requiring broad storage permissions (uses Android Photo Picker URI).
 */
object ReceiptStore {
    suspend fun saveReceiptImage(context: Context, sourceUri: Uri): String =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "receipts")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "receipt_${UUID.randomUUID()}.jpg")
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: throw IllegalStateException("Could not read selected image")
            input.use { src ->
                file.outputStream().use { dst ->
                    src.copyTo(dst)
                }
            }
            file.absolutePath
        }

    suspend fun deleteReceiptIfExists(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }
}
