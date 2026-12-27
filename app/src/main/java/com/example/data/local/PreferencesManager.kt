package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AutoLockTimeout
import com.example.data.model.ClipboardClearTimeout
import com.example.data.model.ExportFormat
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.noteSunDataStore: DataStore<Preferences> by preferencesDataStore(name = "notesun_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val DEFAULT_LOCK_SENSITIVE = booleanPreferencesKey("default_lock_sensitive")
        val SCREENSHOTS_BLOCKED = booleanPreferencesKey("screenshots_blocked")
        val AUTO_LOCK_SECONDS = intPreferencesKey("auto_lock_seconds")
        val CLIPBOARD_CLEAR_SECONDS = intPreferencesKey("clipboard_clear_seconds")
        val DEFAULT_FONT_SIZE = intPreferencesKey("default_font_size")
        val DEFAULT_EXPORT_FORMAT = stringPreferencesKey("default_export_format")
        val SUNSPOT_ENABLED = booleanPreferencesKey("sunspot_enabled")
        val SUNSPOT_LAST_SHOWN = longPreferencesKey("sunspot_last_shown")
        val SUNSPOT_SHOWN_COUNT = intPreferencesKey("sunspot_shown_count")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val FAILED_PIN_ATTEMPTS = intPreferencesKey("failed_pin_attempts")
        val PIN_LOCKOUT_UNTIL = longPreferencesKey("pin_lockout_until")
    }

    val preferencesFlow: Flow<UserPreferences> = context.noteSunDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name),
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            defaultLockSensitive = prefs[Keys.DEFAULT_LOCK_SENSITIVE] ?: true,
            screenshotsBlocked = prefs[Keys.SCREENSHOTS_BLOCKED] ?: true,
            autoLockTimeout = AutoLockTimeout.fromSeconds(prefs[Keys.AUTO_LOCK_SECONDS] ?: AutoLockTimeout.ONE_MINUTE.seconds),
            clipboardClearTimeout = ClipboardClearTimeout.fromSeconds(
                prefs[Keys.CLIPBOARD_CLEAR_SECONDS] ?: ClipboardClearTimeout.THIRTY_SECONDS.seconds
            ),
            defaultEditorFontSizeSp = prefs[Keys.DEFAULT_FONT_SIZE] ?: 16,
            defaultExportFormat = ExportFormat.fromName(prefs[Keys.DEFAULT_EXPORT_FORMAT] ?: ExportFormat.PDF.name),
            sunSpotEnabled = prefs[Keys.SUNSPOT_ENABLED] ?: true,
            sunSpotLastShownMs = prefs[Keys.SUNSPOT_LAST_SHOWN] ?: 0L,
            sunSpotShownCount = prefs[Keys.SUNSPOT_SHOWN_COUNT] ?: 0
        )
    }

    suspend fun getPinCredentials(): Pair<String, String>? {
        val prefs = context.noteSunDataStore.data.first()
        val hash = prefs[Keys.PIN_HASH].orEmpty()
        val salt = prefs[Keys.PIN_SALT].orEmpty()
        return if (hash.isNotBlank() && salt.isNotBlank()) hash to salt else null
    }

    suspend fun savePinCredentials(hash: String, salt: String) {
        context.noteSunDataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun getFailedAttempts(): Int =
        context.noteSunDataStore.data.first()[Keys.FAILED_PIN_ATTEMPTS] ?: 0

    suspend fun getLockoutUntilMs(): Long =
        context.noteSunDataStore.data.first()[Keys.PIN_LOCKOUT_UNTIL] ?: 0L

    suspend fun recordFailedAttempt(attempts: Int, lockoutUntilMs: Long) {
        context.noteSunDataStore.edit { prefs ->
            prefs[Keys.FAILED_PIN_ATTEMPTS] = attempts
            prefs[Keys.PIN_LOCKOUT_UNTIL] = lockoutUntilMs
        }
    }

    suspend fun resetFailedAttempts() {
        context.noteSunDataStore.edit { prefs ->
            prefs[Keys.FAILED_PIN_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.noteSunDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.noteSunDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.noteSunDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setDefaultLockSensitive(enabled: Boolean) {
        context.noteSunDataStore.edit { it[Keys.DEFAULT_LOCK_SENSITIVE] = enabled }
    }

    suspend fun setScreenshotsBlocked(blocked: Boolean) {
        context.noteSunDataStore.edit { it[Keys.SCREENSHOTS_BLOCKED] = blocked }
    }

    suspend fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        context.noteSunDataStore.edit { it[Keys.AUTO_LOCK_SECONDS] = timeout.seconds }
    }

    suspend fun setClipboardClearTimeout(timeout: ClipboardClearTimeout) {
        context.noteSunDataStore.edit { it[Keys.CLIPBOARD_CLEAR_SECONDS] = timeout.seconds }
    }

    suspend fun setDefaultEditorFontSize(sizeSp: Int) {
        context.noteSunDataStore.edit { it[Keys.DEFAULT_FONT_SIZE] = sizeSp.coerceIn(12, 26) }
    }

    suspend fun setDefaultExportFormat(format: ExportFormat) {
        context.noteSunDataStore.edit { it[Keys.DEFAULT_EXPORT_FORMAT] = format.name }
    }

    suspend fun setSunSpotEnabled(enabled: Boolean) {
        context.noteSunDataStore.edit { it[Keys.SUNSPOT_ENABLED] = enabled }
    }

    suspend fun recordSunSpotShown(timestampMs: Long) {
        context.noteSunDataStore.edit { prefs ->
            prefs[Keys.SUNSPOT_LAST_SHOWN] = timestampMs
            prefs[Keys.SUNSPOT_SHOWN_COUNT] = (prefs[Keys.SUNSPOT_SHOWN_COUNT] ?: 0) + 1
        }
    }

    suspend fun clearAllPreferences() {
        context.noteSunDataStore.edit { it.clear() }
    }
}
