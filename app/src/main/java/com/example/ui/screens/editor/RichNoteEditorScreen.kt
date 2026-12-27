package com.example.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FormattingRun
import com.example.data.model.ItemType
import com.example.data.model.NoteLink
import com.example.data.model.RichNotePayload
import com.example.data.model.TextAlignOption
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.ui.theme.LocalNoteSunColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun RichNoteEditorScreen(
    existingItem: VaultItem?,
    defaultFontSizeSp: Int,
    onSave: (VaultItem, Boolean) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onExport: (VaultItem) -> Unit,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current
    val itemId = remember(existingItem?.id) { existingItem?.id ?: UUID.randomUUID().toString() }
    val createdAt = remember(existingItem?.id) { existingItem?.createdAt ?: System.currentTimeMillis() }

    val initialPayload = remember(existingItem?.id) {
        VaultItemSerializer.decodeRichNote(existingItem?.rawPayloadJson.orEmpty())
    }

    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.title.orEmpty()) }
    var description by remember(existingItem?.id) { mutableStateOf(existingItem?.description.orEmpty()) }
    var tagsText by remember(existingItem?.id) { mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty()) }
    var bodyField by remember(existingItem?.id) {
        mutableStateOf(TextFieldValue(initialPayload.body))
    }
    var fontSizeSp by remember(existingItem?.id) {
        mutableIntStateOf(if (existingItem != null) initialPayload.fontSizeSp else defaultFontSizeSp)
    }
    var alignment by remember(existingItem?.id) { mutableStateOf(initialPayload.alignment) }
    val formattingRuns = remember(existingItem?.id) {
        mutableStateListOf<FormattingRun>().apply { addAll(initialPayload.formattingRuns) }
    }
    val links = remember(existingItem?.id) {
        mutableStateListOf<NoteLink>().apply { addAll(initialPayload.links) }
    }

    var isPinned by remember(existingItem?.id) { mutableStateOf(existingItem?.isPinned ?: false) }
    var isFavorite by remember(existingItem?.id) { mutableStateOf(existingItem?.isFavorite ?: false) }
    var isArchived by remember(existingItem?.id) { mutableStateOf(existingItem?.isArchived ?: false) }
    var isLocked by remember(existingItem?.id) { mutableStateOf(existingItem?.isLocked ?: false) }
    var previewMode by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }
    var colorDialogIsHighlight by remember { mutableStateOf(false) }
    var savedIndicator by remember { mutableStateOf("Synced locally") }
    var hasChanges by remember { mutableStateOf(false) }

    fun buildCurrentItem(): VaultItem {
        val payload = RichNotePayload(
            body = bodyField.text,
            fontSizeSp = fontSizeSp,
            alignment = alignment,
            formattingRuns = formattingRuns.toList(),
            links = links.toList()
        )
        return VaultItem(
            id = itemId,
            title = title.ifBlank { "Untitled Note" },
            description = description,
            type = ItemType.TEXT_NOTE,
            tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            isPinned = isPinned,
            isFavorite = isFavorite,
            isArchived = isArchived,
            isLocked = isLocked,
            createdAt = createdAt,
            updatedAt = System.currentTimeMillis(),
            rawPayloadJson = VaultItemSerializer.encodeRichNote(payload)
        )
    }

    // Automatic local save with gentle debounce so unsaved changes are never lost
    LaunchedEffect(
        title, description, tagsText, bodyField.text, fontSizeSp, alignment,
        isPinned, isFavorite, isArchived, isLocked, formattingRuns.size, links.size
    ) {
        if (title.isBlank() && bodyField.text.isBlank()) return@LaunchedEffect
        hasChanges = true
        savedIndicator = "Saving..."
        delay(900)
        onSave(buildCurrentItem(), false)
        hasChanges = false
        savedIndicator = "Saved locally · ${SimpleDateFormat("HH:mm", Locale.US).format(Date())}"
    }

    BackHandler {
        if (hasChanges && (title.isNotBlank() || bodyField.text.isNotBlank())) {
            onSave(buildCurrentItem(), false)
        }
        onBack()
    }

    fun applySpanToSelection(transform: (FormattingRun) -> FormattingRun) {
        val sel = bodyField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)
        if (start == end) {
            savedIndicator = "Select text to apply style"
            return
        }
        formattingRuns.add(transform(FormattingRun(start = start, end = end)))
        hasChanges = true
        onSave(buildCurrentItem(), false)
    }

    fun insertPrefixAtCursor(prefix: String) {
        val text = bodyField.text
        val cursor = bodyField.selection.start.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
        val updated = text.substring(0, lineStart) + prefix + text.substring(lineStart)
        bodyField = TextFieldValue(
            text = updated,
            selection = TextRange((cursor + prefix.length).coerceAtMost(updated.length))
        )
    }

    val renderedAnnotated = remember(bodyField.text, formattingRuns.toList(), extras.isDark) {
        buildRichAnnotatedString(bodyField.text, formattingRuns.toList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (title.isNotBlank() || bodyField.text.isNotBlank()) {
                        onSave(buildCurrentItem(), false)
                    }
                    onBack()
                },
                modifier = Modifier.testTag("editor_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLocked) "Encrypted Note" else "Text Note",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface
                )
                Text(
                    text = savedIndicator,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { previewMode = !previewMode },
                modifier = Modifier.testTag("note_preview_toggle")
            ) {
                Icon(
                    imageVector = if (previewMode) Icons.Rounded.Edit else Icons.Rounded.Visibility,
                    contentDescription = if (previewMode) "Edit mode" else "Preview mode",
                    tint = cs.onSurface
                )
            }
            IconButton(
                onClick = {
                    onSave(buildCurrentItem(), true)
                    hasChanges = false
                    savedIndicator = "Saved locally"
                },
                modifier = Modifier.testTag("editor_save_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Save", tint = cs.primary)
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More actions", tint = cs.onSurface)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(if (isPinned) "Unpin" else "Pin to Home") },
                        leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                        onClick = { isPinned = !isPinned; menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isFavorite) "Remove Favorite" else "Add Favorite") },
                        leadingIcon = { Icon(Icons.Rounded.Star, null) },
                        onClick = { isFavorite = !isFavorite; menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isLocked) "Unlock (Store Standard)" else "Lock with PIN (AES-256)") },
                        leadingIcon = { Icon(if (isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock, null) },
                        onClick = { isLocked = !isLocked; menuExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Export Note") },
                        leadingIcon = { Icon(Icons.Rounded.IosShare, null) },
                        onClick = {
                            val item = buildCurrentItem()
                            onSave(item, false)
                            onExport(item)
                            menuExpanded = false
                        }
                    )
                    if (existingItem != null) {
                        DropdownMenuItem(
                            text = { Text("Duplicate") },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                            onClick = { onDuplicate(itemId); menuExpanded = false }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(if (isArchived) "Restore from Archive" else "Archive") },
                        leadingIcon = { Icon(Icons.Rounded.Archive, null) },
                        onClick = { isArchived = !isArchived; menuExpanded = false }
                    )
                    if (existingItem != null) {
                        DropdownMenuItem(
                            text = { Text("Delete Permanently", color = cs.error) },
                            leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = cs.error) },
                            onClick = { showDeleteConfirm = true; menuExpanded = false }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = cs.outline)

        // Editor / Formatted Preview Canvas
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                textStyle = MaterialTheme.typography.headlineLarge.copy(
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                ),
                cursorBrush = SolidColor(cs.primary),
                decorationBox = { inner ->
                    Box {
                        if (title.isEmpty()) {
                            Text(
                                "Note Title",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = cs.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            BasicTextField(
                value = description,
                onValueChange = { description = it },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurfaceVariant),
                cursorBrush = SolidColor(cs.primary),
                decorationBox = { inner ->
                    Box {
                        if (description.isEmpty()) {
                            Text(
                                "Short description or summary (optional)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            BasicTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                textStyle = MaterialTheme.typography.labelMedium.copy(color = cs.onSurfaceVariant),
                cursorBrush = SolidColor(cs.primary),
                decorationBox = { inner ->
                    Box {
                        if (tagsText.isEmpty()) {
                            Text(
                                "tags (comma-separated)",
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = cs.outline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(16.dp))

            val composeAlign = when (alignment) {
                TextAlignOption.START -> TextAlign.Start
                TextAlignOption.CENTER -> TextAlign.Center
                TextAlignOption.END -> TextAlign.End
            }

            if (previewMode) {
                Text(
                    text = renderedAnnotated.ifEmpty { AnnotatedString("Nothing to preview yet.") },
                    style = TextStyle(
                        fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 8).sp,
                        color = cs.onBackground,
                        textAlign = composeAlign
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                BasicTextField(
                    value = bodyField,
                    onValueChange = { bodyField = it },
                    textStyle = TextStyle(
                        fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 8).sp,
                        color = cs.onBackground,
                        textAlign = composeAlign
                    ),
                    cursorBrush = SolidColor(cs.primary),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                            if (bodyField.text.isEmpty()) {
                                Text(
                                    "Start writing... Select any text to apply bold, italic, headings, highlights, or colors.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = cs.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_body_input")
                )
            }

            if (links.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Text("HYPERLINKS", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                links.forEachIndexed { idx, link ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(cs.surface)
                            .border(1.dp, cs.outline, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(link.label.ifBlank { link.url }, style = MaterialTheme.typography.titleSmall, color = cs.primary)
                            Text(link.url, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        IconButton(onClick = { links.removeAt(idx) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove link", tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Rich-Text Formatting Toolbar
        if (!previewMode) {
            HorizontalDivider(color = cs.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                FormatIconBtn(Icons.Rounded.FormatBold, "Bold") {
                    applySpanToSelection { it.copy(bold = true) }
                }
                FormatIconBtn(Icons.Rounded.FormatItalic, "Italic") {
                    applySpanToSelection { it.copy(italic = true) }
                }
                FormatIconBtn(Icons.Rounded.FormatUnderlined, "Underline") {
                    applySpanToSelection { it.copy(underline = true) }
                }
                FormatIconBtn(Icons.Rounded.FormatStrikethrough, "Strikethrough") {
                    applySpanToSelection { it.copy(strikethrough = true) }
                }
                FormatTextBtn("H1") { applySpanToSelection { it.copy(headingLevel = 1, bold = true) } }
                FormatTextBtn("H2") { applySpanToSelection { it.copy(headingLevel = 2, bold = true) } }
                FormatTextBtn("A-") { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(12) }
                FormatTextBtn("${fontSizeSp}") {}
                FormatTextBtn("A+") { fontSizeSp = (fontSizeSp + 2).coerceAtMost(28) }
                FormatIconBtn(Icons.AutoMirrored.Rounded.FormatListBulleted, "Bullet List") {
                    insertPrefixAtCursor("• ")
                }
                FormatIconBtn(Icons.Rounded.FormatListNumbered, "Numbered List") {
                    insertPrefixAtCursor("1. ")
                }
                FormatIconBtn(Icons.Rounded.FormatQuote, "Quote") {
                    insertPrefixAtCursor("❝ ")
                }
                FormatIconBtn(Icons.AutoMirrored.Rounded.FormatAlignLeft, "Align Start") {
                    alignment = TextAlignOption.START
                }
                FormatIconBtn(Icons.Rounded.FormatAlignCenter, "Align Center") {
                    alignment = TextAlignOption.CENTER
                }
                FormatIconBtn(Icons.AutoMirrored.Rounded.FormatAlignRight, "Align End") {
                    alignment = TextAlignOption.END
                }
                FormatIconBtn(Icons.Rounded.Highlight, "Highlight") {
                    colorDialogIsHighlight = true
                    showColorDialog = true
                }
                FormatIconBtn(Icons.Rounded.FormatColorText, "Text Color") {
                    colorDialogIsHighlight = false
                    showColorDialog = true
                }
                FormatIconBtn(Icons.Rounded.Link, "Insert Link") {
                    showLinkDialog = true
                }
            }
        }
    }

    if (showLinkDialog) {
        var label by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Add Hyperlink") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label") }, singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (url.isNotBlank()) {
                        links.add(NoteLink(label.trim(), url.trim()))
                        bodyField = TextFieldValue(bodyField.text + "\n[${label.ifBlank { url }}]($url)")
                    }
                    showLinkDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showLinkDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showColorDialog) {
        val swatches = listOf("#F59E0B", "#4ADE80", "#60A5FA", "#F472B6", "#EF4444", "#E4E4E7")
        AlertDialog(
            onDismissRequest = { showColorDialog = false },
            title = { Text(if (colorDialogIsHighlight) "Highlight Color" else "Text Color") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                    swatches.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .border(1.dp, cs.outline, CircleShape)
                                .clickable {
                                    applySpanToSelection {
                                        if (colorDialogIsHighlight) it.copy(highlightHex = hex)
                                        else it.copy(textColorHex = hex)
                                    }
                                    showColorDialog = false
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showColorDialog = false }) { Text("Close") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Note?") },
            text = { Text("This permanently deletes this note from local storage.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete(itemId)
                }) { Text("Delete", color = cs.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FormatIconBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun FormatTextBtn(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun buildRichAnnotatedString(text: String, runs: List<FormattingRun>): AnnotatedString {
    return buildAnnotatedString {
        append(text)
        runs.forEach { run ->
            val s = run.start.coerceIn(0, text.length)
            val e = run.end.coerceIn(s, text.length)
            if (s < e) {
                val deco = when {
                    run.underline && run.strikethrough -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    run.underline -> TextDecoration.Underline
                    run.strikethrough -> TextDecoration.LineThrough
                    else -> null
                }
                val fg = run.textColorHex?.let { hex ->
                    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
                } ?: Color.Unspecified
                val bg = run.highlightHex?.let { hex ->
                    runCatching { Color(android.graphics.Color.parseColor(hex)).copy(alpha = 0.35f) }.getOrNull()
                } ?: Color.Unspecified
                val size = when (run.headingLevel) {
                    1 -> 24.sp
                    2 -> 20.sp
                    3 -> 18.sp
                    else -> androidx.compose.ui.unit.TextUnit.Unspecified
                }
                addStyle(
                    style = SpanStyle(
                        fontWeight = if (run.bold) FontWeight.Bold else null,
                        fontStyle = if (run.italic) FontStyle.Italic else null,
                        textDecoration = deco,
                        color = fg,
                        background = bg,
                        fontSize = size
                    ),
                    start = s,
                    end = e
                )
            }
        }
    }
}
