package com.example.data.storage

import android.content.Context
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.MediaPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Stores imported images, videos, and documents inside app-private internal storage
 * so NoteSun never depends on temporary external content URI grants.
 */
class LocalMediaStorage(private val context: Context) {

    private val mediaDir: File
        get() = File(context.filesDir, MEDIA_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val exportCacheDir: File
        get() = File(context.cacheDir, EXPORT_CACHE_DIR_NAME).apply { if (!exists()) mkdirs() }

    suspend fun importFromUri(uri: Uri): Result<MediaPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val originalName = queryDisplayName(uri) ?: "vault_file_${System.currentTimeMillis()}"
            val mimeType = resolver.getType(uri) ?: guessMimeFromName(originalName)
            val ext = originalName.substringAfterLast('.', "").lowercase()
                .takeIf { it.isNotBlank() && it.length <= 10 }
                ?: extensionFromMime(mimeType)
            val storedName = "${UUID.randomUUID()}${if (ext.isNotBlank()) ".$ext" else ""}"
            val targetFile = File(mediaDir, storedName)

            var bytesCopied = 0L
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        bytesCopied += read
                    }
                    output.flush()
                }
            } ?: error("Unable to open selected file stream.")

            var durationMs = 0L
            var width = 0
            var height = 0
            if (mimeType.startsWith("video/")) {
                runCatching {
                    val retriever = MediaMetadataRetriever()
                    retriever.setDataSource(targetFile.absolutePath)
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0L
                    width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                        ?.toIntOrNull() ?: 0
                    height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                        ?.toIntOrNull() ?: 0
                    retriever.release()
                }
            }

            MediaPayload(
                localRelativePath = "$MEDIA_DIR_NAME/$storedName",
                originalFileName = originalName,
                mimeType = mimeType,
                sizeBytes = bytesCopied,
                width = width,
                height = height,
                durationMs = durationMs
            )
        }
    }

    fun resolveFile(relativePath: String): File? {
        if (relativePath.isBlank()) return null
        val file = File(context.filesDir, relativePath)
        val canonicalBase = context.filesDir.canonicalPath
        val canonicalTarget = runCatching { file.canonicalPath }.getOrNull() ?: return null
        // Guard against path traversal
        if (!canonicalTarget.startsWith(canonicalBase)) return null
        return file.takeIf { it.exists() }
    }

    suspend fun deleteFile(relativePath: String): Boolean = withContext(Dispatchers.IO) {
        resolveFile(relativePath)?.delete() ?: false
    }

    suspend fun calculateMediaBytes(): Long = withContext(Dispatchers.IO) {
        directorySize(mediaDir)
    }

    suspend fun countMediaFiles(): Int = withContext(Dispatchers.IO) {
        mediaDir.listFiles()?.count { it.isFile } ?: 0
    }

    suspend fun calculateCacheBytes(): Long = withContext(Dispatchers.IO) {
        directorySize(context.cacheDir)
    }

    suspend fun clearCache(): Long = withContext(Dispatchers.IO) {
        val before = directorySize(context.cacheDir)
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        exportCacheDir.mkdirs()
        before
    }

    suspend fun deleteAllMedia() = withContext(Dispatchers.IO) {
        mediaDir.listFiles()?.forEach { it.deleteRecursively() }
    }

    fun getExportCacheFile(fileName: String): File {
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(exportCacheDir, safeName)
    }

    private fun directorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { f ->
            if (f.isFile) total += f.length()
        }
        return total
    }

    private fun queryDisplayName(uri: Uri): String? {
        var cursor: Cursor? = null
        return try {
            cursor = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            if (cursor != null && cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else null
        } catch (_: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }

    private fun guessMimeFromName(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        "mp4" -> "video/mp4"
        "mkv" -> "video/x-matroska"
        "pdf" -> "application/pdf"
        "txt", "md", "log" -> "text/plain"
        "json" -> "application/json"
        "csv" -> "text/csv"
        "html", "htm" -> "text/html"
        "zip" -> "application/zip"
        else -> "application/octet-stream"
    }

    private fun extensionFromMime(mime: String): String = when {
        mime.contains("png") -> "png"
        mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
        mime.contains("webp") -> "webp"
        mime.contains("mp4") -> "mp4"
        mime.contains("pdf") -> "pdf"
        mime.contains("plain") -> "txt"
        mime.contains("json") -> "json"
        mime.contains("csv") -> "csv"
        mime.contains("html") -> "html"
        else -> "bin"
    }

    companion object {
        const val MEDIA_DIR_NAME = "vault_media"
        const val EXPORT_CACHE_DIR_NAME = "exports_cache"
    }
}
