package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentPasteOff
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AutoLockTimeout
import com.example.data.model.ClipboardClearTimeout
import com.example.data.model.ExportFormat
import com.example.data.model.StorageStats
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.storage.ExportImportManager
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalNoteSunColors

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    storageStats: StorageStats,
    biometricAvailable: Boolean,
    onThemeChange: (ThemeMode) -> Unit,
    onChangePin: (currentPin: String, newPin: String, onDone: (Boolean, String) -> Unit) -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onDefaultLockChange: (Boolean) -> Unit,
    onScreenshotBlockChange: (Boolean) -> Unit,
    onAutoLockChange: (AutoLockTimeout) -> Unit,
    onClipboardTimeoutChange: (ClipboardClearTimeout) -> Unit,
    onDefaultFontSizeChange: (Int) -> Unit,
    onDefaultExportFormatChange: (ExportFormat) -> Unit,
    onSunSpotChange: (Boolean) -> Unit,
    onBackupAllClick: () -> Unit,
    onRestoreBackupClick: (password: String) -> Unit,
    onClearCache: () -> Unit,
    onWipeAllData: () -> Unit,
    onUpdateUserName: (firstName: String, lastName: String) -> Unit = { _, _ -> },
    onOpenAbout: () -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current

    var showChangePinDialog by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var autoLockMenuOpen by remember { mutableStateOf(false) }
    var clipboardMenuOpen by remember { mutableStateOf(false) }
    var exportMenuOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 56.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.IconButton(onClick = onBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = cs.onBackground
                    )
                }
                Text(
                    "Settings",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = cs.onBackground
                )
            }
        }

        // Profile & Keown
        item {
            SectionHeader(title = "Profile & Keown")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                SettingsActionRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = if (preferences.fullName.isNotBlank()) preferences.fullName else "Set Your Name",
                    subtitle = if (preferences.greetingLastName.isNotBlank()) {
                        "Keown greets you as \"Welcome back again, ${preferences.greetingLastName}\" · ${preferences.preferredStyle}"
                    } else {
                        "Stored locally for Home greetings & Keown mascot"
                    },
                    onClick = { showNameDialog = true }
                )
            }
        }

        // Appearance
        item {
            SectionHeader(title = "Appearance")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, null, tint = cs.onSurface, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Theme Mode", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val active = preferences.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) cs.primary else cs.surfaceVariant)
                                .border(1.dp, if (active) cs.primary else cs.outline, RoundedCornerShape(12.dp))
                                .clickable { onThemeChange(mode) }
                                .testTag("theme_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (mode) {
                                    ThemeMode.DARK -> "Dark"
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.SYSTEM -> "System"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) cs.onPrimary else cs.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Security & Privacy
        item {
            SectionHeader(title = "Security & Privacy")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Lock,
                    title = "Change Vault PIN",
                    subtitle = "Requires current PIN verification",
                    onClick = { showChangePinDialog = true }
                )
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Rounded.Fingerprint,
                    title = "Biometric Unlock",
                    subtitle = if (biometricAvailable) "Use fingerprint or face to unlock" else "Not configured on this device",
                    checked = preferences.biometricEnabled && biometricAvailable,
                    enabled = biometricAvailable,
                    onCheckedChange = onBiometricChange
                )
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Rounded.Shield,
                    title = "Lock Sensitive Entries",
                    subtitle = "Encrypt passwords, keys & .env by default",
                    checked = preferences.defaultLockSensitive,
                    onCheckedChange = onDefaultLockChange
                )
                SettingsDivider()
                SettingsToggleRow(
                    icon = Icons.Rounded.Screenshot,
                    title = "Block Screenshots",
                    subtitle = "Enable FLAG_SECURE on sensitive screens",
                    checked = preferences.screenshotsBlocked,
                    onCheckedChange = onScreenshotBlockChange
                )
                SettingsDivider()
                Box {
                    SettingsActionRow(
                        icon = Icons.Rounded.Timer,
                        title = "Auto-Lock Timeout",
                        subtitle = preferences.autoLockTimeout.label,
                        onClick = { autoLockMenuOpen = true }
                    )
                    DropdownMenu(expanded = autoLockMenuOpen, onDismissRequest = { autoLockMenuOpen = false }) {
                        AutoLockTimeout.entries.forEach { t ->
                            DropdownMenuItem(text = { Text(t.label) }, onClick = {
                                onAutoLockChange(t)
                                autoLockMenuOpen = false
                            })
                        }
                    }
                }
                SettingsDivider()
                Box {
                    SettingsActionRow(
                        icon = Icons.Rounded.ContentPasteOff,
                        title = "Clipboard Auto-Clear",
                        subtitle = preferences.clipboardClearTimeout.label,
                        onClick = { clipboardMenuOpen = true }
                    )
                    DropdownMenu(expanded = clipboardMenuOpen, onDismissRequest = { clipboardMenuOpen = false }) {
                        ClipboardClearTimeout.entries.forEach { t ->
                            DropdownMenuItem(text = { Text(t.label) }, onClick = {
                                onClipboardTimeoutChange(t)
                                clipboardMenuOpen = false
                            })
                        }
                    }
                }
            }
        }

        // Editor & Export Preferences
        item {
            SectionHeader(title = "Editor & Export")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FormatSize, null, tint = cs.onSurface, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Default Note Font Size", style = MaterialTheme.typography.titleMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                    Text("${preferences.defaultEditorFontSizeSp} sp", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                }
                Slider(
                    value = preferences.defaultEditorFontSizeSp.toFloat(),
                    onValueChange = { onDefaultFontSizeChange(it.toInt()) },
                    valueRange = 12f..26f
                )
                SettingsDivider()
                Box {
                    SettingsActionRow(
                        icon = Icons.Rounded.IosShare,
                        title = "Default Export Format",
                        subtitle = "${preferences.defaultExportFormat.label} (.${preferences.defaultExportFormat.extension})",
                        onClick = { exportMenuOpen = true }
                    )
                    DropdownMenu(expanded = exportMenuOpen, onDismissRequest = { exportMenuOpen = false }) {
                        ExportFormat.entries.forEach { fmt ->
                            DropdownMenuItem(text = { Text("${fmt.label} (.${fmt.extension})") }, onClick = {
                                onDefaultExportFormatChange(fmt)
                                exportMenuOpen = false
                            })
                        }
                    }
                }
            }
        }

        // Backup & Restore
        item {
            SectionHeader(title = "Backup & Restore")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                SettingsActionRow(
                    icon = Icons.Rounded.CloudOff,
                    title = "Create Encrypted Backup ZIP",
                    subtitle = "PBKDF2 + AES-256-GCM archive saved via SAF",
                    onClick = onBackupAllClick
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.Restore,
                    title = "Restore Encrypted Backup",
                    subtitle = "Import from a NoteSun backup .zip archive",
                    onClick = { showRestoreDialog = true }
                )
            }
        }

        // Local Storage & Cache
        item {
            SectionHeader(title = "Local Storage")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Storage, null, tint = cs.onSurface, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("On-Device Usage", style = MaterialTheme.typography.titleMedium, color = cs.onSurface, modifier = Modifier.weight(1f))
                    Text(ExportImportManager.formatBytes(storageStats.totalBytes), style = MaterialTheme.typography.labelMedium, color = cs.primary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                StorageLine("Vault Database (${storageStats.totalItemCount} entries · ${storageStats.encryptedItemCount} encrypted)", ExportImportManager.formatBytes(storageStats.databaseBytes))
                StorageLine("Private Media (${storageStats.mediaFileCount} files)", ExportImportManager.formatBytes(storageStats.mediaBytes))
                StorageLine("Temporary Export Cache", ExportImportManager.formatBytes(storageStats.cacheBytes))
                Spacer(modifier = Modifier.height(8.dp))
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.CleaningServices,
                    title = "Clear Temporary Cache",
                    subtitle = "Does not remove notes or vault files",
                    onClick = onClearCache
                )
            }
        }

        // CodeSun & About
        item {
            SectionHeader(title = "CodeSun & About")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                SettingsToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Show CodeSun Updates",
                    subtitle = "Local CodeSun project cards & rare popups. Zero ad SDKs.",
                    checked = preferences.sunSpotEnabled,
                    onCheckedChange = onSunSpotChange
                )
                SettingsDivider()
                SettingsActionRow(
                    icon = Icons.Rounded.Shield,
                    title = "About NoteSun & Developer",
                    subtitle = "Philosophy, guide, privacy policy, links & licenses",
                    onClick = onOpenAbout
                )
            }
        }

        // Danger Zone
        item {
            SectionHeader(title = "Danger Zone")
            Spacer(modifier = Modifier.height(8.dp))
            EditorialCard {
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    title = "Delete All Local Data",
                    subtitle = "Permanently wipes database, media, and settings",
                    tint = cs.error,
                    onClick = { showWipeConfirm = true }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.WarningAmber, null, tint = extras.warning, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Uninstalling NoteSun also permanently removes all local data from this device.",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showNameDialog) {
        var first by remember { mutableStateOf(preferences.userFirstName) }
        var last by remember { mutableStateOf(preferences.userLastName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = cs.surface,
            title = { Text("Your Local Name") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Saved strictly on this device. NoteSun and Keown use your last name for greetings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = first,
                        onValueChange = { first = it },
                        label = { Text("First Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = last,
                        onValueChange = { last = it },
                        label = { Text("Last Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateUserName(first.trim(), last.trim())
                    showNameDialog = false
                }) { Text("Save", color = cs.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showChangePinDialog) {
        ChangePinDialog(
            onSubmit = { current, next, onResult -> onChangePin(current, next, onResult) },
            onDismiss = { showChangePinDialog = false }
        )
    }

    if (showRestoreDialog) {
        var pw by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Encrypted Backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the password used when the encrypted backup ZIP was created.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = pw,
                        onValueChange = { pw = it },
                        label = { Text("Backup Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pw.isNotBlank(),
                    onClick = {
                        val entered = pw
                        showRestoreDialog = false
                        onRestoreBackupClick(entered)
                    }
                ) { Text("Select Backup File") }
            },
            dismissButton = { TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") } }
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Erase All Vault Data?") },
            text = { Text("This action cannot be undone. All encrypted passwords, notes, code snippets, and imported media will be permanently destroyed.") },
            confirmButton = {
                TextButton(onClick = { showWipeConfirm = false; onWipeAllData() }) {
                    Text("Erase Everything", color = cs.error)
                }
            },
            dismissButton = { TextButton(onClick = { showWipeConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = tint)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = cs.onSurfaceVariant)
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = cs.onSurface, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = cs.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
private fun StorageLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun ChangePinDialog(
    onSubmit: (current: String, next: String, onDone: (Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Vault PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it.filter(Char::isDigit).take(8); error = null },
                    label = { Text("Current PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter(Char::isDigit).take(8); error = null },
                    label = { Text("New PIN (4–8 digits)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it.filter(Char::isDigit).take(8); error = null },
                    label = { Text("Confirm New PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (newPin.length < 4) {
                    error = "New PIN must be at least 4 digits."
                } else if (newPin != confirm) {
                    error = "New PINs do not match."
                } else {
                    onSubmit(current, newPin) { ok, msg ->
                        if (ok) onDismiss() else error = msg
                    }
                }
            }) { Text("Update PIN") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
