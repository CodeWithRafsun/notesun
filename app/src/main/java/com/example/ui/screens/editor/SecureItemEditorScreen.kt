package com.example.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.EnvPair
import com.example.data.model.ItemType
import com.example.data.model.SecurePayload
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.data.security.CryptoEngine
import com.example.ui.components.EditorialCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalNoteSunColors
import com.example.ui.theme.PoppinsFamily
import java.util.UUID

@Composable
fun SecureItemEditorScreen(
    itemType: ItemType,
    existingItem: VaultItem?,
    onSave: (VaultItem, Boolean) -> Unit,
    onCopyField: (label: String, value: String) -> Unit,
    onDelete: (String) -> Unit,
    onExport: (VaultItem) -> Unit,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current
    val itemId = remember(existingItem?.id) { existingItem?.id ?: UUID.randomUUID().toString() }
    val createdAt = remember(existingItem?.id) { existingItem?.createdAt ?: System.currentTimeMillis() }
    val initial = remember(existingItem?.id) {
        VaultItemSerializer.decodeSecure(existingItem?.rawPayloadJson.orEmpty())
    }

    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.title.orEmpty()) }
    var description by remember(existingItem?.id) { mutableStateOf(existingItem?.description.orEmpty()) }
    var tagsText by remember(existingItem?.id) { mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty()) }
    var serviceName by remember(existingItem?.id) { mutableStateOf(initial.serviceName) }
    var username by remember(existingItem?.id) { mutableStateOf(initial.username) }
    var secret by remember(existingItem?.id) { mutableStateOf(initial.passwordOrSecret) }
    var apiEndpoint by remember(existingItem?.id) { mutableStateOf(initial.apiEndpoint) }
    var pinValue by remember(existingItem?.id) { mutableStateOf(initial.pinValue) }
    var websiteUrl by remember(existingItem?.id) { mutableStateOf(initial.websiteUrl) }
    var notes by remember(existingItem?.id) { mutableStateOf(initial.notes) }
    var isFavorite by remember(existingItem?.id) { mutableStateOf(existingItem?.isFavorite ?: false) }

    val envPairs = remember(existingItem?.id) {
        mutableStateListOf<EnvPair>().apply {
            addAll(initial.envPairs.ifEmpty { if (itemType == ItemType.ENV_VAR) listOf(EnvPair(key = "", value = "")) else emptyList() })
        }
    }
    var rawEnvMode by remember { mutableStateOf(false) }
    var rawEnvText by remember(existingItem?.id) {
        mutableStateOf(VaultItemSerializer.formatEnvPairs(initial.envPairs))
    }

    var revealSecret by remember { mutableStateOf(existingItem == null) }
    var showGenerator by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun buildItem(): VaultItem {
        val pairs = if (itemType == ItemType.ENV_VAR && rawEnvMode) {
            VaultItemSerializer.parseEnvText(rawEnvText)
        } else {
            envPairs.filter { it.key.isNotBlank() || it.value.isNotBlank() }
        }
        val payload = SecurePayload(
            serviceName = serviceName.trim(),
            username = username.trim(),
            passwordOrSecret = secret,
            apiEndpoint = apiEndpoint.trim(),
            pinValue = pinValue.trim(),
            websiteUrl = websiteUrl.trim(),
            notes = notes,
            envPairs = pairs
        )
        return VaultItem(
            id = itemId,
            title = title.ifBlank { serviceName.ifBlank { "Untitled ${itemType.displayName}" } },
            description = description,
            type = itemType,
            tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            isFavorite = isFavorite,
            isLocked = true, // Sensitive entries always encrypted at rest
            createdAt = createdAt,
            updatedAt = System.currentTimeMillis(),
            rawPayloadJson = VaultItemSerializer.encodeSecure(payload)
        )
    }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    itemType.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                Text("AES-256-GCM · Screenshot Protected", style = MaterialTheme.typography.labelSmall, color = extras.success)
            }
            IconButton(onClick = { isFavorite = !isFavorite }) {
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) cs.primary else cs.onSurfaceVariant
                )
            }
            if (existingItem != null) {
                IconButton(onClick = {
                    val item = buildItem()
                    onSave(item, false)
                    onExport(item)
                }) {
                    Icon(Icons.Rounded.IosShare, contentDescription = "Export", tint = cs.onSurface)
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = cs.error)
                }
            }
            IconButton(
                onClick = {
                    onSave(buildItem(), true)
                    onBack()
                },
                modifier = Modifier.testTag("secure_save_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Save encrypted", tint = cs.primary)
            }
        }

        HorizontalDivider(color = cs.outline)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Security Assurance Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cs.surface)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Shield, null, tint = extras.success, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Encrypted on-device before saving. Copied secrets auto-clear from clipboard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Entry Title") },
                placeholder = { Text(if (itemType == ItemType.ENV_VAR) "e.g., Production Backend .env" else "e.g., Primary GitHub Account") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("secure_title_input")
            )

            if (itemType == ItemType.ENV_VAR) {
                // Mode switch: Structured key-value vs raw .env text
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(false to "Key-Value Pairs", true to "Raw .env").forEach { (isRaw, label) ->
                        val active = rawEnvMode == isRaw
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) cs.primary else cs.surface)
                                .border(1.dp, if (active) cs.primary else cs.outline, RoundedCornerShape(14.dp))
                                .clickable {
                                    if (isRaw && !rawEnvMode) {
                                        rawEnvText = VaultItemSerializer.formatEnvPairs(envPairs)
                                    } else if (!isRaw && rawEnvMode) {
                                        envPairs.clear()
                                        envPairs.addAll(VaultItemSerializer.parseEnvText(rawEnvText).ifEmpty { listOf(EnvPair()) })
                                    }
                                    rawEnvMode = isRaw
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (active) cs.onPrimary else cs.onSurface)
                        }
                    }
                }

                if (rawEnvMode) {
                    OutlinedTextField(
                        value = rawEnvText,
                        onValueChange = { rawEnvText = it },
                        label = { Text(".env Content") },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                        minLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { onCopyField(".env", rawEnvText) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy .env securely")
                    }
                } else {
                    envPairs.forEachIndexed { idx, pair ->
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("VARIABLE ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                                Row {
                                    IconButton(onClick = { onCopyField(pair.key.ifBlank { "value" }, pair.value) }) {
                                        Icon(Icons.Rounded.ContentCopy, "Copy value", modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(onClick = { envPairs.removeAt(idx) }) {
                                        Icon(Icons.Rounded.Delete, "Remove pair", tint = cs.onSurfaceVariant, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = pair.key,
                                onValueChange = { envPairs[idx] = pair.copy(key = it) },
                                label = { Text("KEY") },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = pair.value,
                                onValueChange = { envPairs[idx] = pair.copy(value = it) },
                                label = { Text("VALUE") },
                                visualTransformation = if (revealSecret) VisualTransformation.None else PasswordVisualTransformation(),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                trailingIcon = {
                                    IconButton(onClick = { revealSecret = !revealSecret }) {
                                        Icon(if (revealSecret) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle visibility")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { envPairs.add(EnvPair()) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Key-Value Pair")
                    }
                }
            } else {
                // Service Name
                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text(if (itemType == ItemType.API_KEY) "Provider / Service" else "Service / App Name") },
                    singleLine = true,
                    trailingIcon = {
                        if (serviceName.isNotBlank()) {
                            IconButton(onClick = { onCopyField("Service", serviceName) }) {
                                Icon(Icons.Rounded.ContentCopy, "Copy service", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Username / Email
                if (itemType == ItemType.PASSWORD || itemType == ItemType.CREDENTIAL || itemType == ItemType.OTHER_SECURE) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username / Email / ID") },
                        singleLine = true,
                        trailingIcon = {
                            if (username.isNotBlank()) {
                                IconButton(onClick = { onCopyField("Username", username) }) {
                                    Icon(Icons.Rounded.ContentCopy, "Copy username", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Secret Value / Password / API Key
                OutlinedTextField(
                    value = secret,
                    onValueChange = { secret = it },
                    label = {
                        Text(
                            when (itemType) {
                                ItemType.PASSWORD -> "Password"
                                ItemType.API_KEY -> "API Key / Secret Token"
                                ItemType.CREDENTIAL -> "Secret / Credential Value"
                                else -> "Secret Value"
                            }
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                    visualTransformation = if (revealSecret) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        Row {
                            IconButton(onClick = { revealSecret = !revealSecret }) {
                                Icon(
                                    if (revealSecret) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (revealSecret) "Hide secret" else "Reveal secret"
                                )
                            }
                            if (secret.isNotBlank()) {
                                IconButton(onClick = { onCopyField("Secret", secret) }) {
                                    Icon(Icons.Rounded.ContentCopy, "Copy secret", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("secure_secret_input")
                )

                // Password generator trigger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showGenerator = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("generate_password_button")
                    ) {
                        Icon(Icons.Rounded.Casino, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Strong")
                    }
                    OutlinedButton(
                        onClick = { revealSecret = !revealSecret },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (revealSecret) "Mask Value" else "Reveal Value")
                    }
                }

                // API Endpoint
                if (itemType == ItemType.API_KEY || itemType == ItemType.CREDENTIAL) {
                    OutlinedTextField(
                        value = apiEndpoint,
                        onValueChange = { apiEndpoint = it },
                        label = { Text("API Endpoint / Base URL") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                        trailingIcon = {
                            if (apiEndpoint.isNotBlank()) {
                                IconButton(onClick = { onCopyField("Endpoint", apiEndpoint) }) {
                                    Icon(Icons.Rounded.ContentCopy, "Copy endpoint", modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // PIN Field
                OutlinedTextField(
                    value = pinValue,
                    onValueChange = { pinValue = it },
                    label = { Text("PIN / Passcode (optional)") },
                    visualTransformation = if (revealSecret) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                    trailingIcon = {
                        if (pinValue.isNotBlank()) {
                            IconButton(onClick = { onCopyField("PIN", pinValue) }) {
                                Icon(Icons.Rounded.ContentCopy, "Copy PIN", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Website URL
                OutlinedTextField(
                    value = websiteUrl,
                    onValueChange = { websiteUrl = it },
                    label = { Text("Website URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (searchable)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text("Tags (comma-separated)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Private Notes (encrypted)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(buildItem(), true)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
            ) {
                Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Encrypt & Save to Vault", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showGenerator) {
        PasswordGeneratorDialog(
            onUsePassword = { generated ->
                secret = generated
                revealSecret = true
                showGenerator = false
            },
            onDismiss = { showGenerator = false }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = cs.surface,
            title = { Text("Delete Secure Entry?") },
            text = { Text("This encrypted record will be permanently erased from local storage.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onDelete(itemId) }) {
                    Text("Delete", color = cs.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PasswordGeneratorDialog(
    onUsePassword: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var length by remember { mutableFloatStateOf(20f) }
    var upper by remember { mutableStateOf(true) }
    var lower by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(true) }
    var preview by remember(length, upper, lower, digits, symbols) {
        mutableStateOf(
            CryptoEngine.generateStrongPassword(
                length = length.toInt(),
                includeUppercase = upper,
                includeLowercase = lower,
                includeDigits = digits,
                includeSymbols = symbols
            )
        )
    }
    val cs = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = { Text("Strong Password Generator") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.surfaceVariant)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Medium),
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        preview = CryptoEngine.generateStrongPassword(length.toInt(), upper, lower, digits, symbols)
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate")
                    }
                }
                Text("Length: ${length.toInt()} chars", style = MaterialTheme.typography.labelLarge)
                Slider(value = length, onValueChange = { length = it }, valueRange = 10f..48f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = upper, onCheckedChange = { upper = it }); Text("A–Z", modifier = Modifier.weight(1f))
                    Checkbox(checked = lower, onCheckedChange = { lower = it }); Text("a–z", modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = digits, onCheckedChange = { digits = it }); Text("0–9", modifier = Modifier.weight(1f))
                    Checkbox(checked = symbols, onCheckedChange = { symbols = it }); Text("!@#", modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onUsePassword(preview) }) { Text("Use Password") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
