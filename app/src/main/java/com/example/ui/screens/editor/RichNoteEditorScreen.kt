package com.example.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatClear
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FormattingRun
import com.example.data.model.ItemType
import com.example.data.model.NoteLink
import com.example.data.model.RichNotePayload
import com.example.data.model.TextAlignOption
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.ui.components.CustomColorPickerDialog
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.PoppinsFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun RichNoteEditorScreen(
    existingItem: VaultItem?,
    defaultFontSizeSp: Int,
    recentCustomColors: List<String> = emptyList(),
    onSaveCustomColor: (String) -> Unit = {},
    onSave: (VaultItem, Boolean) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onExport: (VaultItem) -> Unit,
    onBack: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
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
    var formattingRuns by remember(existingItem?.id) {
        mutableStateOf(initialPayload.formattingRuns)
    }
    val links = remember(existingItem?.id) {
        mutableStateListOf<NoteLink>().apply { addAll(initialPayload.links) }
    }

    // Active inline typing styles for live WYSIWYG editing
    var activeBold by remember(existingItem?.id) { mutableStateOf(false) }
    var activeItalic by remember(existingItem?.id) { mutableStateOf(false) }
    var activeUnderline by remember(existingItem?.id) { mutableStateOf(false) }
    var activeStrikethrough by remember(existingItem?.id) { mutableStateOf(false) }
    var activeHeadingLevel by remember(existingItem?.id) { mutableIntStateOf(0) }
    var activeTextColorHex by remember(existingItem?.id) { mutableStateOf<String?>(null) }
    var activeHighlightHex by remember(existingItem?.id) { mutableStateOf<String?>(null) }
    var explicitTypingOverride by remember(existingItem?.id) { mutableStateOf(false) }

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
    var savedIndicator by remember { mutableStateOf("Saved locally") }
    var hasChanges by remember { mutableStateOf(false) }

    fun hasAnyActiveStyle(): Boolean =
        activeBold || activeItalic || activeUnderline || activeStrikethrough ||
            activeHeadingLevel > 0 || activeTextColorHex != null || activeHighlightHex != null

    fun syncActiveStylesAtCursor(cursor: Int, runs: List<FormattingRun>) {
        if (runs.isEmpty() || cursor <= 0) {
            activeBold = false
            activeItalic = false
            activeUnderline = false
            activeStrikethrough = false
            activeHeadingLevel = 0
            activeTextColorHex = null
            activeHighlightHex = null
            return
        }
        val probe = (cursor - 1).coerceAtLeast(0)
        val covering = runs.filter { probe >= it.start && probe < it.end }
        activeBold = covering.any { it.bold }
        activeItalic = covering.any { it.italic }
        activeUnderline = covering.any { it.underline }
        activeStrikethrough = covering.any { it.strikethrough }
        activeHeadingLevel = covering.lastOrNull { it.headingLevel > 0 }?.headingLevel ?: 0
        activeTextColorHex = covering.lastOrNull { it.textColorHex != null }?.textColorHex
        activeHighlightHex = covering.lastOrNull { it.highlightHex != null }?.highlightHex
    }

    fun buildCurrentItem(currentRuns: List<FormattingRun> = formattingRuns): VaultItem {
        val payload = RichNotePayload(
            body = bodyField.text,
            fontSizeSp = fontSizeSp,
            alignment = alignment,
            formattingRuns = currentRuns,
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
        isPinned, isFavorite, isArchived, isLocked, formattingRuns, links.size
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

    fun applyStyleUpdate(
        targetProperty: String,
        toggleValue: (Boolean) -> Boolean = { !it },
        headingTarget: Int? = null,
        colorHexTarget: String? = null
    ) {
        val sel = bodyField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)

        if (start == end) {
            // No selection: toggle active style for upcoming typed characters
            when (targetProperty) {
                "bold" -> activeBold = toggleValue(activeBold)
                "italic" -> activeItalic = toggleValue(activeItalic)
                "underline" -> activeUnderline = toggleValue(activeUnderline)
                "strikethrough" -> activeStrikethrough = toggleValue(activeStrikethrough)
                "heading" -> activeHeadingLevel = if (activeHeadingLevel == headingTarget) 0 else (headingTarget ?: 0)
                "textColor" -> activeTextColorHex = colorHexTarget
                "highlight" -> activeHighlightHex = colorHexTarget
            }
            explicitTypingOverride = true
            savedIndicator = if (hasAnyActiveStyle()) "Formatting active" else "Normal text"
            return
        }

        // Selection is non-empty: apply or toggle style directly on the selected range immediately
        val covering = formattingRuns.filter { it.start < end && it.end > start }
        val updated = formattingRuns.toMutableList()
        when (targetProperty) {
            "bold" -> {
                val allBold = covering.isNotEmpty() && isRangeFullyStyled(start, end, formattingRuns) { it.bold }
                val enable = !allBold
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(bold = enable) })
                if (enable) updated.add(FormattingRun(start = start, end = end, bold = true))
                activeBold = enable
            }
            "italic" -> {
                val allItalic = covering.isNotEmpty() && isRangeFullyStyled(start, end, formattingRuns) { it.italic }
                val enable = !allItalic
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(italic = enable) })
                if (enable) updated.add(FormattingRun(start = start, end = end, italic = true))
                activeItalic = enable
            }
            "underline" -> {
                val allUnder = covering.isNotEmpty() && isRangeFullyStyled(start, end, formattingRuns) { it.underline }
                val enable = !allUnder
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(underline = enable) })
                if (enable) updated.add(FormattingRun(start = start, end = end, underline = true))
                activeUnderline = enable
            }
            "strikethrough" -> {
                val allStrike = covering.isNotEmpty() && isRangeFullyStyled(start, end, formattingRuns) { it.strikethrough }
                val enable = !allStrike
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(strikethrough = enable) })
                if (enable) updated.add(FormattingRun(start = start, end = end, strikethrough = true))
                activeStrikethrough = enable
            }
            "heading" -> {
                val target = headingTarget ?: 0
                val alreadySame = isRangeFullyStyled(start, end, formattingRuns) { it.headingLevel == target }
                val finalLevel = if (alreadySame) 0 else target
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(headingLevel = 0) })
                if (finalLevel > 0) {
                    updated.add(FormattingRun(start = start, end = end, headingLevel = finalLevel, bold = true))
                }
                activeHeadingLevel = finalLevel
                if (finalLevel > 0) activeBold = true
            }
            "textColor" -> {
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(textColorHex = null) })
                if (colorHexTarget != null) {
                    updated.add(FormattingRun(start = start, end = end, textColorHex = colorHexTarget))
                }
                activeTextColorHex = colorHexTarget
            }
            "highlight" -> {
                updated.clear()
                updated.addAll(updateRangeProperty(formattingRuns, start, end) { it.copy(highlightHex = null) })
                if (colorHexTarget != null) {
                    updated.add(FormattingRun(start = start, end = end, highlightHex = colorHexTarget))
                }
                activeHighlightHex = colorHexTarget
            }
        }
        val cleaned = normalizeRuns(updated, bodyField.text.length)
        formattingRuns = cleaned
        hasChanges = true
        onSave(buildCurrentItem(cleaned), false)
    }

    fun clearFormatting() {
        val sel = bodyField.selection
        val start = minOf(sel.start, sel.end)
        val end = maxOf(sel.start, sel.end)
        if (start < end) {
            val remaining = removeRangeFromRuns(formattingRuns, start, end)
            formattingRuns = remaining
            hasChanges = true
            onSave(buildCurrentItem(remaining), false)
        }
        activeBold = false
        activeItalic = false
        activeUnderline = false
        activeStrikethrough = false
        activeHeadingLevel = 0
        activeTextColorHex = null
        activeHighlightHex = null
        explicitTypingOverride = true
        savedIndicator = "Formatting cleared"
    }

    fun handleBodyValueChange(newValue: TextFieldValue) {
        val oldText = bodyField.text
        val newText = newValue.text

        if (newText == oldText) {
            val selectionChanged = newValue.selection != bodyField.selection
            bodyField = newValue
            if (selectionChanged && newValue.selection.collapsed) {
                explicitTypingOverride = false
                syncActiveStylesAtCursor(newValue.selection.start, formattingRuns)
            }
            return
        }

        val minLen = minOf(oldText.length, newText.length)
        var prefixLen = 0
        while (prefixLen < minLen && oldText[prefixLen] == newText[prefixLen]) {
            prefixLen++
        }
        var suffixLen = 0
        while (
            suffixLen < (minLen - prefixLen) &&
            oldText[oldText.length - 1 - suffixLen] == newText[newText.length - 1 - suffixLen]
        ) {
            suffixLen++
        }
        val oldChangeEnd = oldText.length - suffixLen
        val newChangeEnd = newText.length - suffixLen
        val delta = newText.length - oldText.length

        val updatedRuns = if (explicitTypingOverride && newChangeEnd > prefixLen) {
            // Split existing runs at insertion boundary so newly typed text strictly reflects active toggles
            splitAndShiftRuns(
                runs = formattingRuns,
                prefixLen = prefixLen,
                oldChangeEnd = oldChangeEnd,
                delta = delta,
                newLen = newText.length
            ).toMutableList()
        } else {
            shiftFormattingRuns(
                runs = formattingRuns,
                prefixLen = prefixLen,
                oldChangeEnd = oldChangeEnd,
                newChangeEnd = newChangeEnd,
                delta = delta,
                newLen = newText.length
            ).toMutableList()
        }

        if (newChangeEnd > prefixLen && hasAnyActiveStyle()) {
            updatedRuns.add(
                FormattingRun(
                    start = prefixLen,
                    end = newChangeEnd,
                    bold = activeBold,
                    italic = activeItalic,
                    underline = activeUnderline,
                    strikethrough = activeStrikethrough,
                    headingLevel = activeHeadingLevel,
                    textColorHex = activeTextColorHex,
                    highlightHex = activeHighlightHex
                )
            )
        }

        formattingRuns = normalizeRuns(updatedRuns, newText.length)
        bodyField = newValue
    }

    fun insertPrefixAtCursor(prefix: String) {
        val text = bodyField.text
        val cursor = bodyField.selection.start.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)).let { if (it == -1) 0 else it + 1 }
        val updated = text.substring(0, lineStart) + prefix + text.substring(lineStart)
        handleBodyValueChange(
            TextFieldValue(
                text = updated,
                selection = TextRange((cursor + prefix.length).coerceAtMost(updated.length))
            )
        )
    }

    val renderedAnnotated = remember(bodyField.text, formattingRuns) {
        buildRichAnnotatedString(bodyField.text, formattingRuns)
    }

    val liveRichTransformation = remember(formattingRuns) {
        VisualTransformation { text ->
            TransformedText(
                text = buildRichAnnotatedString(text.text, formattingRuns),
                offsetMapping = OffsetMapping.Identity
            )
        }
    }

    val bodyTextColor = cs.onBackground
    val bodyBaseStyle = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp + 9).sp,
        color = bodyTextColor,
        textAlign = when (alignment) {
            TextAlignOption.START -> TextAlign.Start
            TextAlignOption.CENTER -> TextAlign.Center
            TextAlignOption.END -> TextAlign.End
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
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
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text = if (isLocked) "Encrypted Note" else "Text Note",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                Text(
                    text = savedIndicator,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasAnyActiveStyle() && !previewMode) cs.primary else cs.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { previewMode = !previewMode },
                modifier = Modifier.testTag("note_preview_toggle")
            ) {
                Icon(
                    imageVector = if (previewMode) Icons.Rounded.Edit else Icons.Rounded.Visibility,
                    contentDescription = if (previewMode) "Edit mode" else "Preview mode",
                    tint = if (previewMode) cs.primary else cs.onSurface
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
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = cs.surface
                ) {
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

        // Full-Height Editor / Formatted Preview Canvas
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val minBodyHeight = (maxHeight - 170.dp).coerceAtLeast(240.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = PoppinsFamily,
                        color = cs.onBackground,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(cs.primary),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (title.isEmpty()) {
                                Text(
                                    "Note Title",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = PoppinsFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = cs.onSurfaceVariant.copy(alpha = 0.55f)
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
                        Box(modifier = Modifier.fillMaxWidth()) {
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
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = cs.primary),
                    cursorBrush = SolidColor(cs.primary),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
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
                HorizontalDivider(color = cs.outline)
                Spacer(modifier = Modifier.height(16.dp))

                if (previewMode) {
                    Text(
                        text = renderedAnnotated.ifEmpty { AnnotatedString("Nothing to preview yet.") },
                        style = bodyBaseStyle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minBodyHeight)
                    )
                } else {
                    BasicTextField(
                        value = bodyField,
                        onValueChange = { handleBodyValueChange(it) },
                        textStyle = bodyBaseStyle,
                        cursorBrush = SolidColor(cs.primary),
                        visualTransformation = liveRichTransformation,
                        decorationBox = { inner ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = minBodyHeight)
                            ) {
                                if (bodyField.text.isEmpty()) {
                                    Text(
                                        "Start writing... Format with bold, italic, underline, headings, highlights, or colors — visible live as you type.",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = PlusJakartaSansFamily,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp + 9).sp
                                        ),
                                        color = cs.onSurfaceVariant.copy(alpha = 0.45f)
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minBodyHeight)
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.surface)
                                .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(link.label.ifBlank { link.url }, style = MaterialTheme.typography.titleSmall, color = cs.primary)
                                Text(link.url, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                            }
                            IconButton(onClick = { links.removeAt(idx) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove link", tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Rich-Text Formatting Toolbar (flat dark surface, active toggles lit in #FF6B00)
        if (!previewMode) {
            if (hasAnyActiveStyle()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cs.surface.copy(alpha = 0.9f))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "LIVE:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MascotOrange
                    )
                    if (activeBold) ActiveStyleChip("Bold")
                    if (activeItalic) ActiveStyleChip("Italic")
                    if (activeUnderline) ActiveStyleChip("Underline")
                    if (activeStrikethrough) ActiveStyleChip("Strike")
                    if (activeHeadingLevel > 0) ActiveStyleChip("H$activeHeadingLevel")
                    activeTextColorHex?.let { hex ->
                        ActiveColorChip(label = "Text", hex = hex)
                    }
                    activeHighlightHex?.let { hex ->
                        ActiveColorChip(label = "Highlight", hex = hex)
                    }
                }
            }
            HorizontalDivider(color = cs.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FormatIconBtn(
                    icon = Icons.Rounded.FormatBold,
                    label = "Bold",
                    active = activeBold,
                    testTag = "format_bold_button"
                ) { applyStyleUpdate("bold") }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatItalic,
                    label = "Italic",
                    active = activeItalic,
                    testTag = "format_italic_button"
                ) { applyStyleUpdate("italic") }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatUnderlined,
                    label = "Underline",
                    active = activeUnderline,
                    testTag = "format_underline_button"
                ) { applyStyleUpdate("underline") }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatStrikethrough,
                    label = "Strikethrough",
                    active = activeStrikethrough,
                    testTag = "format_strike_button"
                ) { applyStyleUpdate("strikethrough") }

                FormatTextBtn(
                    label = "H1",
                    active = activeHeadingLevel == 1,
                    testTag = "format_h1_button"
                ) { applyStyleUpdate("heading", headingTarget = 1) }

                FormatTextBtn(
                    label = "H2",
                    active = activeHeadingLevel == 2,
                    testTag = "format_h2_button"
                ) { applyStyleUpdate("heading", headingTarget = 2) }

                FormatTextBtn(
                    label = "H3",
                    active = activeHeadingLevel == 3,
                    testTag = "format_h3_button"
                ) { applyStyleUpdate("heading", headingTarget = 3) }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatClear,
                    label = "Clear Formatting",
                    active = false,
                    testTag = "format_clear_button"
                ) { clearFormatting() }

                FormatTextBtn(label = "A-", active = false) { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(12) }
                FormatTextBtn(label = "$fontSizeSp", active = false) {}
                FormatTextBtn(label = "A+", active = false) { fontSizeSp = (fontSizeSp + 2).coerceAtMost(28) }

                FormatIconBtn(
                    icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                    label = "Bullet List",
                    active = false
                ) { insertPrefixAtCursor("• ") }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatListNumbered,
                    label = "Numbered List",
                    active = false
                ) { insertPrefixAtCursor("1. ") }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatQuote,
                    label = "Quote",
                    active = false
                ) { insertPrefixAtCursor("❝ ") }

                FormatIconBtn(
                    icon = Icons.AutoMirrored.Rounded.FormatAlignLeft,
                    label = "Align Start",
                    active = alignment == TextAlignOption.START
                ) { alignment = TextAlignOption.START }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatAlignCenter,
                    label = "Align Center",
                    active = alignment == TextAlignOption.CENTER
                ) { alignment = TextAlignOption.CENTER }

                FormatIconBtn(
                    icon = Icons.AutoMirrored.Rounded.FormatAlignRight,
                    label = "Align End",
                    active = alignment == TextAlignOption.END
                ) { alignment = TextAlignOption.END }

                FormatIconBtn(
                    icon = Icons.Rounded.Highlight,
                    label = "Highlight",
                    active = activeHighlightHex != null
                ) {
                    colorDialogIsHighlight = true
                    showColorDialog = true
                }

                FormatIconBtn(
                    icon = Icons.Rounded.FormatColorText,
                    label = "Text Color",
                    active = activeTextColorHex != null
                ) {
                    colorDialogIsHighlight = false
                    showColorDialog = true
                }

                FormatIconBtn(
                    icon = Icons.Rounded.Link,
                    label = "Insert Link",
                    active = false
                ) { showLinkDialog = true }
            }
        }
    }

    if (showLinkDialog) {
        var label by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            containerColor = cs.surface,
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
                        val insertion = "\n[${label.ifBlank { url }}]($url)"
                        handleBodyValueChange(
                            TextFieldValue(
                                text = bodyField.text + insertion,
                                selection = TextRange(bodyField.text.length + insertion.length)
                            )
                        )
                    }
                    showLinkDialog = false
                }) { Text("Add", color = cs.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showLinkDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showColorDialog) {
        CustomColorPickerDialog(
            isHighlight = colorDialogIsHighlight,
            initialHex = if (colorDialogIsHighlight) activeHighlightHex else activeTextColorHex,
            recentCustomColors = recentCustomColors,
            onApply = { hex ->
                onSaveCustomColor(hex)
                applyStyleUpdate(
                    targetProperty = if (colorDialogIsHighlight) "highlight" else "textColor",
                    colorHexTarget = hex
                )
                showColorDialog = false
            },
            onClear = {
                applyStyleUpdate(
                    targetProperty = if (colorDialogIsHighlight) "highlight" else "textColor",
                    colorHexTarget = null
                )
                showColorDialog = false
            },
            onDismiss = { showColorDialog = false }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = cs.surface,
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
private fun FormatIconBtn(
    icon: ImageVector,
    label: String,
    active: Boolean,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        modifier = (if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) cs.primary else Color.Transparent)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) cs.onPrimary else cs.onSurface,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun ActiveStyleChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MascotOrange.copy(alpha = 0.16f))
            .border(1.dp, MascotOrange.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = MascotOrange
        )
    }
}

@Composable
private fun ActiveColorChip(label: String, hex: String) {
    val swatch = remember(hex) {
        runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(MascotOrange)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, swatch.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(swatch)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FormatTextBtn(
    label: String,
    active: Boolean,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = (if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) cs.primary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (active) cs.onPrimary else cs.onSurface
        )
    }
}

internal fun buildRichAnnotatedString(text: String, runs: List<FormattingRun>): AnnotatedString {
    return buildAnnotatedString {
        append(text)
        runs.forEach { run ->
            val s = run.start.coerceIn(0, text.length)
            val e = run.end.coerceIn(s, text.length)
            if (s < e) {
                val deco = when {
                    run.underline && run.strikethrough ->
                        TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    run.underline -> TextDecoration.Underline
                    run.strikethrough -> TextDecoration.LineThrough
                    else -> null
                }
                val fg = run.textColorHex?.let { hex ->
                    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
                } ?: Color.Unspecified
                val bg = run.highlightHex?.let { hex ->
                    runCatching { Color(android.graphics.Color.parseColor(hex)).copy(alpha = 0.48f) }.getOrNull()
                } ?: Color.Unspecified
                val size = when (run.headingLevel) {
                    1 -> 24.sp
                    2 -> 20.sp
                    3 -> 18.sp
                    else -> TextUnit.Unspecified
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

private fun isRangeFullyStyled(
    start: Int,
    end: Int,
    runs: List<FormattingRun>,
    predicate: (FormattingRun) -> Boolean
): Boolean {
    if (start >= end) return false
    val covered = BooleanArray(end - start)
    runs.filter(predicate).forEach { run ->
        val rs = maxOf(start, run.start)
        val re = minOf(end, run.end)
        for (i in rs until re) covered[i - start] = true
    }
    return covered.all { it }
}

private fun updateRangeProperty(
    runs: List<FormattingRun>,
    start: Int,
    end: Int,
    clearProperty: (FormattingRun) -> FormattingRun
): List<FormattingRun> {
    val result = mutableListOf<FormattingRun>()
    runs.forEach { run ->
        if (run.end <= start || run.start >= end) {
            result.add(run)
        } else {
            if (run.start < start) result.add(run.copy(end = start))
            val middle = clearProperty(run.copy(start = maxOf(run.start, start), end = minOf(run.end, end)))
            if (!middle.isEmpty()) result.add(middle)
            if (run.end > end) result.add(run.copy(start = end))
        }
    }
    return result
}

private fun removeRangeFromRuns(runs: List<FormattingRun>, start: Int, end: Int): List<FormattingRun> {
    val result = mutableListOf<FormattingRun>()
    runs.forEach { run ->
        if (run.end <= start || run.start >= end) {
            result.add(run)
        } else {
            if (run.start < start) result.add(run.copy(end = start))
            if (run.end > end) result.add(run.copy(start = end))
        }
    }
    return result
}

private fun shiftFormattingRuns(
    runs: List<FormattingRun>,
    prefixLen: Int,
    oldChangeEnd: Int,
    newChangeEnd: Int,
    delta: Int,
    newLen: Int
): List<FormattingRun> {
    return runs.mapNotNull { run ->
        when {
            run.end <= prefixLen -> run
            run.start >= oldChangeEnd -> run.copy(
                start = (run.start + delta).coerceIn(0, newLen),
                end = (run.end + delta).coerceIn(0, newLen)
            )
            else -> {
                val ns = if (run.start < prefixLen) run.start else prefixLen
                val ne = if (run.end > oldChangeEnd) run.end + delta else newChangeEnd
                run.copy(start = ns.coerceIn(0, newLen), end = ne.coerceIn(0, newLen))
            }
        }.takeIf { it.start < it.end && !it.isEmpty() }
    }
}

private fun splitAndShiftRuns(
    runs: List<FormattingRun>,
    prefixLen: Int,
    oldChangeEnd: Int,
    delta: Int,
    newLen: Int
): List<FormattingRun> {
    val result = mutableListOf<FormattingRun>()
    runs.forEach { run ->
        when {
            run.end <= prefixLen -> result.add(run)
            run.start >= oldChangeEnd -> result.add(
                run.copy(
                    start = (run.start + delta).coerceIn(0, newLen),
                    end = (run.end + delta).coerceIn(0, newLen)
                )
            )
            else -> {
                if (run.start < prefixLen) {
                    result.add(run.copy(end = prefixLen.coerceIn(0, newLen)))
                }
                if (run.end > oldChangeEnd) {
                    result.add(
                        run.copy(
                            start = (oldChangeEnd + delta).coerceIn(0, newLen),
                            end = (run.end + delta).coerceIn(0, newLen)
                        )
                    )
                }
            }
        }
    }
    return result.filter { it.start < it.end && !it.isEmpty() }
}

private fun FormattingRun.isEmpty(): Boolean =
    !bold && !italic && !underline && !strikethrough &&
        headingLevel == 0 && textColorHex == null && highlightHex == null

private fun normalizeRuns(runs: List<FormattingRun>, maxLen: Int): List<FormattingRun> {
    return runs.mapNotNull { run ->
        val s = run.start.coerceIn(0, maxLen)
        val e = run.end.coerceIn(0, maxLen)
        if (s < e && !run.isEmpty()) run.copy(start = s, end = e) else null
    }
}
