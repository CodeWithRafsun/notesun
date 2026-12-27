package com.example.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.CodeLanguage
import com.example.data.model.ExportFormat
import com.example.data.model.ItemType
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.data.security.CryptoEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Handles all local SAF-backed exports (PDF, HTML, TXT, PNG, CSV, JSON, .env, Source, ZIP)
 * and password-protected PBKDF2 + AES-256-GCM encrypted backup archives.
 */
class ExportImportManager(
    private val context: Context,
    private val cryptoEngine: CryptoEngine
) {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    fun suggestedFileName(items: List<VaultItem>, format: ExportFormat): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        if (items.size == 1) {
            val item = items.first()
            val slug = sanitizeFileName(item.title).ifBlank { "notesun_item" }
            val ext = if (format == ExportFormat.SOURCE && item.type == ItemType.CODE_SNIPPET) {
                CodeLanguage.fromName(item.codeLanguage).extension
            } else {
                format.extension
            }
            return "${slug}_$stamp.$ext"
        }
        return when (format) {
            ExportFormat.ENCRYPTED_ZIP -> "NoteSun_Encrypted_Backup_$stamp.zip"
            else -> "NoteSun_Export_${items.size}_items_$stamp.${format.extension}"
        }
    }

    suspend fun exportToUri(
        destinationUri: Uri,
        items: List<VaultItem>,
        format: ExportFormat,
        backupPassword: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val out = context.contentResolver.openOutputStream(destinationUri)
                ?: error("Could not open selected export location.")
            out.use { stream ->
                when (format) {
                    ExportFormat.TXT -> writeTxt(stream, items)
                    ExportFormat.HTML -> writeHtml(stream, items)
                    ExportFormat.JSON -> writeJson(stream, items)
                    ExportFormat.CSV -> writeCsv(stream, items)
                    ExportFormat.ENV -> writeEnv(stream, items)
                    ExportFormat.SOURCE -> writeSource(stream, items)
                    ExportFormat.PDF -> writePdf(stream, items)
                    ExportFormat.PNG -> writePng(stream, items)
                    ExportFormat.ZIP -> writeStandardZip(stream, items)
                    ExportFormat.ENCRYPTED_ZIP -> {
                        require(backupPassword.length >= 6) {
                            "Backup password must be at least 6 characters."
                        }
                        writeEncryptedBackupZip(stream, items, backupPassword.toCharArray())
                    }
                }
            }
            "Exported ${items.size} item${if (items.size == 1) "" else "s"} as ${format.label}."
        }
    }

    suspend fun importEncryptedBackup(
        sourceUri: Uri,
        backupPassword: String
    ): Result<List<VaultItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: error("Unable to open backup file.")
            var manifestJson: String? = null
            var encryptedBytes: ByteArray? = null

            input.use { stream ->
                ZipInputStream(stream).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val bytes = zip.readBytes()
                        when (entry.name) {
                            MANIFEST_FILE -> manifestJson = String(bytes, StandardCharsets.UTF_8)
                            ENCRYPTED_PAYLOAD_FILE -> encryptedBytes = bytes
                        }
                        zip.closeEntry()
                    }
                }
            }

            val manifest = JSONObject(manifestJson ?: error("Missing NoteSun backup manifest.json"))
            val encData = encryptedBytes ?: error("Missing encrypted vault payload.")
            val salt = manifest.getString("saltBase64")
            val iv = manifest.getString("ivBase64")
            val iterations = manifest.optInt("iterations", CryptoEngine.BACKUP_KDF_ITERATIONS)

            val decryptedJsonBytes = cryptoEngine.decryptWithPassword(
                ciphertext = encData,
                password = backupPassword.toCharArray(),
                saltBase64 = salt,
                ivBase64 = iv,
                iterations = iterations
            )
            val root = JSONObject(String(decryptedJsonBytes, StandardCharsets.UTF_8))
            val arr = root.getJSONArray("items")
            val restored = mutableListOf<VaultItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val tagsArr = obj.optJSONArray("tags")
                val tags = if (tagsArr != null) {
                    List(tagsArr.length()) { idx -> tagsArr.optString(idx) }
                } else emptyList()
                restored.add(
                    VaultItem(
                        id = obj.getString("id"),
                        title = obj.optString("title", "Restored Note"),
                        description = obj.optString("description", ""),
                        type = ItemType.fromName(obj.optString("type", ItemType.TEXT_NOTE.name)),
                        tags = tags,
                        isPinned = obj.optBoolean("isPinned", false),
                        isFavorite = obj.optBoolean("isFavorite", false),
                        isArchived = obj.optBoolean("isArchived", false),
                        isLocked = obj.optBoolean("isLocked", false),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                        lastAccessedAt = obj.optLong("lastAccessedAt", 0L),
                        previewSnippet = obj.optString("previewSnippet", ""),
                        codeLanguage = obj.optString("codeLanguage", ""),
                        mediaPath = obj.optString("mediaPath", ""),
                        mediaMimeType = obj.optString("mediaMimeType", ""),
                        mediaSizeBytes = obj.optLong("mediaSizeBytes", 0L),
                        originalFileName = obj.optString("originalFileName", ""),
                        rawPayloadJson = obj.optString("payload", ""),
                        isPayloadEncryptedInDb = false
                    )
                )
            }
            restored
        }
    }

    private fun renderReadableContent(item: VaultItem): String {
        return when (item.type) {
            ItemType.TEXT_NOTE -> VaultItemSerializer.decodeRichNote(item.rawPayloadJson).body
            ItemType.CODE_SNIPPET -> {
                val code = VaultItemSerializer.decodeCode(item.rawPayloadJson)
                "[${code.language.label}]\n${code.code}"
            }
            ItemType.ENV_VAR -> {
                val sec = VaultItemSerializer.decodeSecure(item.rawPayloadJson)
                if (sec.envPairs.isNotEmpty()) VaultItemSerializer.formatEnvPairs(sec.envPairs)
                else sec.notes
            }
            ItemType.PASSWORD, ItemType.API_KEY, ItemType.CREDENTIAL, ItemType.OTHER_SECURE -> {
                val sec = VaultItemSerializer.decodeSecure(item.rawPayloadJson)
                buildString {
                    if (sec.serviceName.isNotBlank()) appendLine("Service: ${sec.serviceName}")
                    if (sec.username.isNotBlank()) appendLine("Username: ${sec.username}")
                    if (sec.passwordOrSecret.isNotBlank()) appendLine("Secret: ${sec.passwordOrSecret}")
                    if (sec.pinValue.isNotBlank()) appendLine("PIN: ${sec.pinValue}")
                    if (sec.apiEndpoint.isNotBlank()) appendLine("Endpoint: ${sec.apiEndpoint}")
                    if (sec.websiteUrl.isNotBlank()) appendLine("URL: ${sec.websiteUrl}")
                    if (sec.notes.isNotBlank()) appendLine("Notes: ${sec.notes}")
                    sec.customFields.forEach { if (it.key.isNotBlank()) appendLine("${it.key}: ${it.value}") }
                }.trimEnd()
            }
            ItemType.IMAGE, ItemType.VIDEO, ItemType.DOCUMENT -> {
                buildString {
                    appendLine("File: ${item.originalFileName.ifBlank { item.title }}")
                    appendLine("Type: ${item.mediaMimeType}")
                    appendLine("Size: ${formatBytes(item.mediaSizeBytes)}")
                    if (item.description.isNotBlank()) appendLine("Description: ${item.description}")
                }.trimEnd()
            }
        }
    }

    private fun writeTxt(stream: OutputStream, items: List<VaultItem>) {
        val text = buildString {
            appendLine("NoteSun — Your Private Digital Vault")
            appendLine("Exported: ${dateFmt.format(Date())}")
            appendLine("=".repeat(48))
            appendLine()
            items.forEach { item ->
                appendLine("TITLE: ${item.title}")
                appendLine("CATEGORY: ${item.type.displayName}")
                if (item.description.isNotBlank()) appendLine("DESCRIPTION: ${item.description}")
                if (item.tags.isNotEmpty()) appendLine("TAGS: ${item.tags.joinToString(", ")}")
                appendLine("MODIFIED: ${dateFmt.format(Date(item.updatedAt))}")
                appendLine("-".repeat(32))
                appendLine(renderReadableContent(item))
                appendLine()
                appendLine("=".repeat(48))
                appendLine()
            }
        }
        stream.write(text.toByteArray(StandardCharsets.UTF_8))
    }

    private fun writeHtml(stream: OutputStream, items: List<VaultItem>) {
        val html = buildString {
            appendLine("<!DOCTYPE html><html><head><meta charset='utf-8'>")
            appendLine("<title>NoteSun Export</title>")
            appendLine("<style>body{background:#0a0a0a;color:#f5f5f5;font-family:-apple-system,Segoe UI,sans-serif;max-width:820px;margin:40px auto;padding:0 20px;}")
            appendLine(".card{background:#141414;border:1px solid #262626;border-radius:14px;padding:24px;margin-bottom:20px;}")
            appendLine(".meta{color:#8e8e93;font-size:12px;letter-spacing:0.04em;text-transform:uppercase;}")
            appendLine("pre{background:#0f0f10;border:1px solid #242426;padding:14px;border-radius:10px;overflow-x:auto;font-family:monospace;white-space:pre-wrap;}</style></head><body>")
            appendLine("<h1>NoteSun Export</h1><p class='meta'>Your Private Digital Vault · ${dateFmt.format(Date())}</p>")
            items.forEach { item ->
                appendLine("<div class='card'>")
                appendLine("<div class='meta'>${escapeHtml(item.type.displayName)} · ${dateFmt.format(Date(item.updatedAt))}</div>")
                appendLine("<h2>${escapeHtml(item.title)}</h2>")
                if (item.description.isNotBlank()) appendLine("<p>${escapeHtml(item.description)}</p>")
                appendLine("<pre>${escapeHtml(renderReadableContent(item))}</pre>")
                if (item.tags.isNotEmpty()) {
                    appendLine("<div class='meta'>Tags: ${escapeHtml(item.tags.joinToString(", "))}</div>")
                }
                appendLine("</div>")
            }
            appendLine("</body></html>")
        }
        stream.write(html.toByteArray(StandardCharsets.UTF_8))
    }

    private fun buildItemsJson(items: List<VaultItem>): JSONObject {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("description", item.description)
                put("type", item.type.name)
                put("tags", JSONArray(item.tags))
                put("isPinned", item.isPinned)
                put("isFavorite", item.isFavorite)
                put("isArchived", item.isArchived)
                put("isLocked", item.isLocked)
                put("createdAt", item.createdAt)
                put("updatedAt", item.updatedAt)
                put("lastAccessedAt", item.lastAccessedAt)
                put("previewSnippet", item.previewSnippet)
                put("codeLanguage", item.codeLanguage)
                put("mediaPath", item.mediaPath)
                put("mediaMimeType", item.mediaMimeType)
                put("mediaSizeBytes", item.mediaSizeBytes)
                put("originalFileName", item.originalFileName)
                put("payload", item.rawPayloadJson)
            })
        }
        return JSONObject().apply {
            put("app", "NoteSun")
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("itemCount", items.size)
            put("items", arr)
        }
    }

    private fun writeJson(stream: OutputStream, items: List<VaultItem>) {
        stream.write(buildItemsJson(items).toString(2).toByteArray(StandardCharsets.UTF_8))
    }

    private fun writeCsv(stream: OutputStream, items: List<VaultItem>) {
        val csv = buildString {
            appendLine("Title,Category,Description,Tags,Created,Modified,Content")
            items.forEach { item ->
                append(escapeCsv(item.title)).append(',')
                append(escapeCsv(item.type.displayName)).append(',')
                append(escapeCsv(item.description)).append(',')
                append(escapeCsv(item.tags.joinToString("; "))).append(',')
                append(escapeCsv(dateFmt.format(Date(item.createdAt)))).append(',')
                append(escapeCsv(dateFmt.format(Date(item.updatedAt)))).append(',')
                appendLine(escapeCsv(renderReadableContent(item)))
            }
        }
        stream.write(csv.toByteArray(StandardCharsets.UTF_8))
    }

    private fun writeEnv(stream: OutputStream, items: List<VaultItem>) {
        val envText = buildString {
            appendLine("# Exported from NoteSun — ${dateFmt.format(Date())}")
            items.forEach { item ->
                appendLine("\n# ${item.title}")
                if (item.type == ItemType.ENV_VAR) {
                    val sec = VaultItemSerializer.decodeSecure(item.rawPayloadJson)
                    if (sec.envPairs.isNotEmpty()) {
                        appendLine(VaultItemSerializer.formatEnvPairs(sec.envPairs))
                    } else {
                        appendLine(sec.notes)
                    }
                } else {
                    appendLine(renderReadableContent(item))
                }
            }
        }
        stream.write(envText.toByteArray(StandardCharsets.UTF_8))
    }

    private fun writeSource(stream: OutputStream, items: List<VaultItem>) {
        val content = if (items.size == 1 && items.first().type == ItemType.CODE_SNIPPET) {
            VaultItemSerializer.decodeCode(items.first().rawPayloadJson).code
        } else {
            items.joinToString("\n\n// --- NoteSun Item ---\n\n") { renderReadableContent(it) }
        }
        stream.write(content.toByteArray(StandardCharsets.UTF_8))
    }

    private fun writeStandardZip(stream: OutputStream, items: List<VaultItem>) {
        ZipOutputStream(stream).use { zip ->
            val usedNames = mutableSetOf<String>()
            items.forEachIndexed { idx, item ->
                val base = sanitizeFileName(item.title).ifBlank { "item_${idx + 1}" }
                val ext = if (item.type == ItemType.CODE_SNIPPET) {
                    CodeLanguage.fromName(item.codeLanguage).extension
                } else if (item.type == ItemType.ENV_VAR) {
                    "env"
                } else "txt"
                var fileName = "$base.$ext"
                var counter = 2
                while (!usedNames.add(fileName)) {
                    fileName = "${base}_$counter.$ext"
                    counter++
                }
                val content = if (item.type == ItemType.CODE_SNIPPET) {
                    VaultItemSerializer.decodeCode(item.rawPayloadJson).code
                } else renderReadableContent(item)
                zip.putNextEntry(ZipEntry(fileName))
                zip.write(content.toByteArray(StandardCharsets.UTF_8))
                zip.closeEntry()
            }
            zip.putNextEntry(ZipEntry("notesun_manifest.json"))
            zip.write(buildItemsJson(items).toString(2).toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()
        }
    }

    private fun writeEncryptedBackupZip(
        stream: OutputStream,
        items: List<VaultItem>,
        password: CharArray
    ) {
        val plainBytes = buildItemsJson(items).toString().toByteArray(StandardCharsets.UTF_8)
        val encrypted = cryptoEngine.encryptWithPassword(plainBytes, password)
        val manifest = JSONObject().apply {
            put("app", "NoteSun")
            put("format", "NoteSunEncryptedBackup")
            put("version", 1)
            put("cipher", "AES-256-GCM")
            put("kdf", "PBKDF2WithHmacSHA256")
            put("iterations", encrypted.iterations)
            put("saltBase64", encrypted.saltBase64)
            put("ivBase64", encrypted.ivBase64)
            put("itemCount", items.size)
            put("createdAt", System.currentTimeMillis())
        }
        val readme = """
            NoteSun Encrypted Vault Backup
            ==============================
            Cipher: AES-256-GCM authenticated encryption
            KDF: PBKDF2-HMAC-SHA256 (${encrypted.iterations} iterations)
            Contents:
              - $MANIFEST_FILE: cryptographic parameters (salt, IV, iterations)
              - $ENCRYPTED_PAYLOAD_FILE: encrypted JSON vault records
            Recovery:
              Open NoteSun -> Settings -> Backup & Restore -> Restore Encrypted Backup,
              select this .zip archive, and enter the exact backup password used during export.
        """.trimIndent()

        ZipOutputStream(stream).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST_FILE))
            zip.write(manifest.toString(2).toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(ENCRYPTED_PAYLOAD_FILE))
            zip.write(encrypted.ciphertext)
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("RECOVERY_README.txt"))
            zip.write(readme.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()
        }
    }

    private fun writePdf(stream: OutputStream, items: List<VaultItem>) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 44f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111111")
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#666666")
            textSize = 9.5f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#222222")
            textSize = 11f
        }

        items.forEachIndexed { idx, item ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, idx + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            var y = margin
            canvas.drawText("NOTESUN · ${item.type.displayName.uppercase(Locale.US)}", margin, y + 10f, metaPaint)
            y += 26f
            canvas.drawText(item.title.take(64), margin, y + 16f, titlePaint)
            y += 30f
            val stamp = "Modified ${dateFmt.format(Date(item.updatedAt))}" +
                if (item.tags.isNotEmpty()) "  ·  ${item.tags.joinToString(", ")}" else ""
            canvas.drawText(stamp.take(90), margin, y + 10f, metaPaint)
            y += 22f
            canvas.drawLine(margin, y, pageWidth - margin, y, Paint().apply {
                color = Color.parseColor("#E0E0E0")
                strokeWidth = 1f
            })
            y += 16f

            val body = renderReadableContent(item).ifBlank { "(Empty)" }
            val staticLayout = StaticLayout.Builder.obtain(body, 0, body.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.1f)
                .build()
            canvas.save()
            canvas.translate(margin, y)
            staticLayout.draw(canvas)
            canvas.restore()

            pdf.finishPage(page)
        }
        pdf.writeTo(stream)
        pdf.close()
    }

    private fun writePng(stream: OutputStream, items: List<VaultItem>) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#0A0A0A"))

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#141414") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2A2A2A")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val cardRect = RectF(64f, 80f, width - 64f, height - 80f)
        canvas.drawRoundRect(cardRect, 36f, 36f, cardPaint)
        canvas.drawRoundRect(cardRect, 36f, 36f, borderPaint)

        val item = items.firstOrNull()
        val eyebrowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E8E93")
            textSize = 26f
            letterSpacing = 0.08f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5F5F5")
            textSize = 52f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4D4D8")
            textSize = 32f
        }

        if (item != null) {
            canvas.drawText("NOTESUN · ${item.type.displayName.uppercase(Locale.US)}", 120f, 175f, eyebrowPaint)
            val titleLayout = StaticLayout.Builder.obtain(
                item.title, 0, item.title.length, titlePaint, width - 240
            ).build()
            canvas.save()
            canvas.translate(120f, 215f)
            titleLayout.draw(canvas)
            canvas.restore()

            val bodyText = renderReadableContent(item).take(900).ifBlank { item.description }
            val bodyLayout = StaticLayout.Builder.obtain(
                bodyText, 0, bodyText.length, bodyPaint, width - 240
            ).setLineSpacing(10f, 1.15f).build()
            canvas.save()
            canvas.translate(120f, 255f + titleLayout.height)
            bodyLayout.draw(canvas)
            canvas.restore()

            canvas.drawText(
                "Your Private Digital Vault · ${dateFmt.format(Date(item.updatedAt))}",
                120f,
                height - 135f,
                eyebrowPaint
            )
        }

        val bos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, bos)
        stream.write(bos.toByteArray())
        bitmap.recycle()
    }

    private fun escapeHtml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

    private fun escapeCsv(value: String): String =
        "\"${value.replace("\"", "\"\"")}\""

    private fun sanitizeFileName(name: String): String =
        name.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_").take(48)

    companion object {
        const val MANIFEST_FILE = "manifest.json"
        const val ENCRYPTED_PAYLOAD_FILE = "vault.enc"

        fun formatBytes(bytes: Long): String {
            if (bytes < 1024L) return "$bytes B"
            val kb = bytes / 1024.0
            if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
            val mb = kb / 1024.0
            if (mb < 1024.0) return String.format(Locale.US, "%.2f MB", mb)
            return String.format(Locale.US, "%.2f GB", mb / 1024.0)
        }
    }
}
