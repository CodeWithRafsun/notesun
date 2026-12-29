package com.example.data.model

import java.util.UUID

enum class ItemType(
    val displayName: String,
    val shortLabel: String,
    val isSensitiveByDefault: Boolean,
    val categoryKey: String
) {
    TEXT_NOTE("Text Note", "Text", false, "text"),
    CODE_SNIPPET("Code Snippet", "Code", false, "code"),
    DOCUMENT("Document", "Documents", false, "document"),
    IMAGE("Image", "Images", false, "image"),
    VIDEO("Video", "Videos", false, "video"),
    PASSWORD("Password", "Passwords", true, "password"),
    API_KEY("API Key", "API Keys", true, "api_key"),
    CREDENTIAL("Credential", "Credentials", true, "credential"),
    ENV_VAR("Environment Variable", "Env Vars", true, "env"),
    OTHER_SECURE("Other Secure Info", "Secure", true, "other_secure");

    companion object {
        fun fromName(name: String): ItemType =
            entries.firstOrNull { it.name == name } ?: TEXT_NOTE
    }
}

enum class LibraryCategory(val label: String) {
    ALL("All Notes"),
    TEXT("Text"),
    DOCUMENTS("Documents"),
    CODE("Code"),
    IMAGES("Images"),
    VIDEOS("Videos"),
    PASSWORDS("Passwords"),
    API_KEYS("API Keys"),
    CREDENTIALS("Credentials"),
    ENV_VARS("Env Vars"),
    FAVORITES("Favorites"),
    ARCHIVED("Archived")
}

enum class SortOption(val label: String) {
    MODIFIED_DESC("Recently Modified"),
    CREATED_DESC("Newest First"),
    CREATED_ASC("Oldest First"),
    TITLE_ASC("Title A–Z"),
    TITLE_DESC("Title Z–A")
}

enum class ThemeMode(val label: String) {
    DARK("Dark Mode"),
    LIGHT("Light Mode"),
    SYSTEM("System Default");

    companion object {
        fun fromName(value: String): ThemeMode =
            entries.firstOrNull { it.name == value } ?: DARK
    }
}

enum class AutoLockTimeout(val label: String, val seconds: Int) {
    IMMEDIATE("Immediately", 0),
    THIRTY_SECONDS("30 seconds", 30),
    ONE_MINUTE("1 minute", 60),
    FIVE_MINUTES("5 minutes", 300),
    FIFTEEN_MINUTES("15 minutes", 900),
    NEVER("Manual only", -1);

    companion object {
        fun fromSeconds(seconds: Int): AutoLockTimeout =
            entries.firstOrNull { it.seconds == seconds } ?: ONE_MINUTE
    }
}

enum class ClipboardClearTimeout(val label: String, val seconds: Int) {
    FIFTEEN_SECONDS("15 seconds", 15),
    THIRTY_SECONDS("30 seconds", 30),
    ONE_MINUTE("1 minute", 60),
    TWO_MINUTES("2 minutes", 120),
    OFF("Do not auto-clear", 0);

    companion object {
        fun fromSeconds(seconds: Int): ClipboardClearTimeout =
            entries.firstOrNull { it.seconds == seconds } ?: THIRTY_SECONDS
    }
}

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    PDF("PDF Document", "pdf", "application/pdf"),
    HTML("HTML Page", "html", "text/html"),
    TXT("Plain Text", "txt", "text/plain"),
    PNG("Image Snapshot", "png", "image/png"),
    CSV("Spreadsheet CSV", "csv", "text/csv"),
    JSON("Structured JSON", "json", "application/json"),
    ENV("Environment (.env)", "env", "text/plain"),
    SOURCE("Original Source File", "txt", "text/plain"),
    ZIP("ZIP Archive", "zip", "application/zip"),
    ENCRYPTED_ZIP("Encrypted Backup ZIP", "zip", "application/zip");

    companion object {
        fun fromName(value: String): ExportFormat =
            entries.firstOrNull { it.name == value } ?: PDF
    }
}

enum class CodeLanguage(val label: String, val extension: String) {
    KOTLIN("Kotlin", "kt"),
    JAVA("Java", "java"),
    PYTHON("Python", "py"),
    JAVASCRIPT("JavaScript", "js"),
    TYPESCRIPT("TypeScript", "ts"),
    HTML("HTML", "html"),
    CSS("CSS", "css"),
    JSON("JSON", "json"),
    BASH("Bash / Shell", "sh"),
    SQL("SQL", "sql"),
    XML("XML", "xml"),
    YAML("YAML", "yaml"),
    C("C", "c"),
    CPP("C++", "cpp"),
    RUST("Rust", "rs"),
    GO("Go", "go"),
    MARKDOWN("Markdown", "md"),
    PLAIN("Plain Text", "txt");

    companion object {
        fun fromName(value: String): CodeLanguage =
            entries.firstOrNull { it.name == value || it.label.equals(value, true) } ?: KOTLIN
    }
}

enum class TextAlignOption { START, CENTER, END }

data class RichNotePayload(
    val body: String = "",
    val fontSizeSp: Int = 16,
    val alignment: TextAlignOption = TextAlignOption.START,
    val formattingRuns: List<FormattingRun> = emptyList(),
    val links: List<NoteLink> = emptyList()
)

data class FormattingRun(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val highlightHex: String? = null,
    val textColorHex: String? = null,
    val headingLevel: Int = 0 // 0=body, 1=H1, 2=H2, 3=H3
)

data class NoteLink(
    val label: String,
    val url: String
)

data class EnvPair(
    val id: String = UUID.randomUUID().toString(),
    val key: String = "",
    val value: String = "",
    val comment: String = ""
)

data class SecurePayload(
    val serviceName: String = "",
    val username: String = "",
    val passwordOrSecret: String = "",
    val apiEndpoint: String = "",
    val pinValue: String = "",
    val websiteUrl: String = "",
    val notes: String = "",
    val customFields: List<EnvPair> = emptyList(),
    val envPairs: List<EnvPair> = emptyList()
)

data class CodePayload(
    val language: CodeLanguage = CodeLanguage.KOTLIN,
    val code: String = "",
    val collection: String = "General"
)

data class MediaPayload(
    val localRelativePath: String = "",
    val originalFileName: String = "",
    val mimeType: String = "",
    val sizeBytes: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val durationMs: Long = 0L
)

data class VaultItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val type: ItemType,
    val tags: List<String> = emptyList(),
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val isLocked: Boolean = type.isSensitiveByDefault,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastAccessedAt: Long = 0L,
    val previewSnippet: String = "",
    val codeLanguage: String = "",
    val mediaPath: String = "",
    val mediaMimeType: String = "",
    val mediaSizeBytes: Long = 0L,
    val originalFileName: String = "",
    /** Encrypted blob in DB; decrypted in-memory only after PIN check when isLocked == true. */
    val rawPayloadJson: String = "",
    val isPayloadEncryptedInDb: Boolean = false
)

data class StorageStats(
    val databaseBytes: Long = 0L,
    val mediaBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val totalItemCount: Int = 0,
    val encryptedItemCount: Int = 0,
    val mediaFileCount: Int = 0
) {
    val totalBytes: Long get() = databaseBytes + mediaBytes + cacheBytes
}

data class SunSpotPromo(
    val id: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val ctaLabel: String,
    val url: String,
    val imageResKey: String // "codesun", "youtube", "github", "facebook"
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val biometricEnabled: Boolean = false,
    val defaultLockSensitive: Boolean = true,
    val screenshotsBlocked: Boolean = true,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.ONE_MINUTE,
    val clipboardClearTimeout: ClipboardClearTimeout = ClipboardClearTimeout.THIRTY_SECONDS,
    val defaultEditorFontSizeSp: Int = 16,
    val defaultExportFormat: ExportFormat = ExportFormat.PDF,
    val sunSpotEnabled: Boolean = true,
    val sunSpotLastShownMs: Long = 0L,
    val sunSpotShownCount: Int = 0,
    val userFirstName: String = "",
    val userLastName: String = "",
    val usageGoals: Set<String> = emptySet(),
    val preferredStyle: String = "Rich Notes",
    val customColorsHex: List<String> = emptyList()
) {
    val fullName: String
        get() = listOf(userFirstName.trim(), userLastName.trim())
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val greetingLastName: String
        get() = userLastName.trim().ifBlank { userFirstName.trim() }
}
