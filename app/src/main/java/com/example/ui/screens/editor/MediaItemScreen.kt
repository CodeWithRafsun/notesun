package com.example.ui.screens.editor

import android.content.Intent
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.model.ItemType
import com.example.data.model.VaultItem
import com.example.data.storage.ExportImportManager
import com.example.data.storage.LocalMediaStorage
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalNoteSunColors
import com.example.ui.theme.PoppinsFamily

@Composable
fun MediaItemScreen(
    requestedType: ItemType,
    existingItem: VaultItem?,
    mediaStorage: LocalMediaStorage,
    onImportUri: (android.net.Uri, ItemType) -> Unit,
    onSave: (VaultItem, Boolean) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current

    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.title.orEmpty()) }
    var description by remember(existingItem?.id) { mutableStateOf(existingItem?.description.orEmpty()) }
    var tagsText by remember(existingItem?.id) { mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty()) }
    var isFavorite by remember(existingItem?.id) { mutableStateOf(existingItem?.isFavorite ?: false) }
    var isLocked by remember(existingItem?.id) { mutableStateOf(existingItem?.isLocked ?: false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportUri(uri, ItemType.IMAGE)
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportUri(uri, ItemType.VIDEO)
    }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportUri(uri, ItemType.DOCUMENT)
    }

    val resolvedFile = remember(existingItem?.mediaPath) {
        existingItem?.mediaPath?.let { mediaStorage.resolveFile(it) }
    }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
    ) {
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
                    existingItem?.type?.displayName ?: requestedType.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                Text("Private App Storage", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            if (existingItem != null) {
                IconButton(onClick = { isFavorite = !isFavorite }) {
                    Icon(Icons.Rounded.Star, "Favorite", tint = if (isFavorite) cs.primary else cs.onSurfaceVariant)
                }
                IconButton(onClick = { isLocked = !isLocked }) {
                    Icon(if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen, "Lock toggle", tint = cs.onSurface)
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Rounded.Delete, "Delete", tint = cs.error)
                }
                IconButton(onClick = {
                    onSave(
                        existingItem.copy(
                            title = title.ifBlank { existingItem.title },
                            description = description,
                            tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                            isFavorite = isFavorite,
                            isLocked = isLocked,
                            updatedAt = System.currentTimeMillis()
                        ),
                        true
                    )
                    onBack()
                }) {
                    Icon(Icons.Rounded.Check, "Save metadata", tint = cs.primary)
                }
            }
        }

        HorizontalDivider(color = cs.outline)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (existingItem == null || resolvedFile == null) {
                EditorialCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.UploadFile, null, tint = cs.primary, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Import ${requestedType.displayName} Privately",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Files are copied into NoteSun's private internal sandbox using Android's zero-permission Photo Picker or Storage Access Framework.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                when (requestedType) {
                                    ItemType.IMAGE -> imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                    ItemType.VIDEO -> videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                    else -> documentPicker.launch(arrayOf("*/*"))
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
                        ) {
                            Text("Choose ${requestedType.displayName}")
                        }
                    }
                }
            } else {
                // Live Media Preview
                when (existingItem.type) {
                    ItemType.IMAGE -> {
                        AsyncImage(
                            model = resolvedFile,
                            contentDescription = existingItem.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(cs.surface)
                                .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                        )
                    }
                    ItemType.VIDEO -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(androidx.compose.ui.graphics.Color.Black)
                                .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        val controller = MediaController(ctx)
                                        controller.setAnchorView(this)
                                        setMediaController(controller)
                                        setVideoPath(resolvedFile.absolutePath)
                                        setOnPreparedListener { mp -> mp.isLooping = false }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    else -> {
                        EditorialCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Description, null, tint = cs.primary, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(existingItem.originalFileName.ifBlank { existingItem.title }, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                                    Text("${existingItem.mediaMimeType} · ${ExportImportManager.formatBytes(existingItem.mediaSizeBytes)}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val contentUri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            resolvedFile
                                        )
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(contentUri, existingItem.mediaMimeType.ifBlank { "*/*" })
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Open document"))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Preview with Compatible App")
                            }
                        }
                    }
                }

                // Metadata panel
                EditorialCard {
                    Text("FILE METADATA", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Original: ${existingItem.originalFileName}", style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                    Text("Size: ${ExportImportManager.formatBytes(existingItem.mediaSizeBytes)}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    Text("MIME: ${existingItem.mediaMimeType}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text("Tags (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showDeleteConfirm && existingItem != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = cs.surface,
            title = { Text("Delete File Permanently?") },
            text = { Text("This removes the stored file from NoteSun's private device storage.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onDelete(existingItem.id) }) {
                    Text("Delete", color = cs.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
