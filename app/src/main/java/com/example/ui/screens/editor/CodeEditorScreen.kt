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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CodeLanguage
import com.example.data.model.CodePayload
import com.example.data.model.ItemType
import com.example.data.model.VaultItem
import com.example.data.model.VaultItemSerializer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalNoteSunColors
import com.example.ui.theme.PoppinsFamily
import kotlinx.coroutines.delay
import java.util.UUID

@Composable
fun CodeEditorScreen(
    existingItem: VaultItem?,
    onSave: (VaultItem, Boolean) -> Unit,
    onCopyCode: (String) -> Unit,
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
        VaultItemSerializer.decodeCode(existingItem?.rawPayloadJson.orEmpty())
    }

    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.title.orEmpty()) }
    var description by remember(existingItem?.id) { mutableStateOf(existingItem?.description.orEmpty()) }
    var collection by remember(existingItem?.id) { mutableStateOf(initialPayload.collection) }
    var tagsText by remember(existingItem?.id) { mutableStateOf(existingItem?.tags?.joinToString(", ").orEmpty()) }
    var language by remember(existingItem?.id) { mutableStateOf(initialPayload.language) }
    var codeField by remember(existingItem?.id) { mutableStateOf(TextFieldValue(initialPayload.code)) }

    var isPinned by remember(existingItem?.id) { mutableStateOf(existingItem?.isPinned ?: false) }
    var isFavorite by remember(existingItem?.id) { mutableStateOf(existingItem?.isFavorite ?: false) }
    var isArchived by remember(existingItem?.id) { mutableStateOf(existingItem?.isArchived ?: false) }
    var isLocked by remember(existingItem?.id) { mutableStateOf(existingItem?.isLocked ?: false) }
    var previewMode by remember { mutableStateOf(false) }
    var langMenuOpen by remember { mutableStateOf(false) }
    var moreMenuOpen by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun buildItem(): VaultItem {
        val payload = CodePayload(language = language, code = codeField.text, collection = collection)
        return VaultItem(
            id = itemId,
            title = title.ifBlank { "Untitled ${language.label} Snippet" },
            description = description,
            type = ItemType.CODE_SNIPPET,
            tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            isPinned = isPinned,
            isFavorite = isFavorite,
            isArchived = isArchived,
            isLocked = isLocked,
            createdAt = createdAt,
            updatedAt = System.currentTimeMillis(),
            codeLanguage = language.name,
            rawPayloadJson = VaultItemSerializer.encodeCode(payload)
        )
    }

    LaunchedEffect(title, description, collection, tagsText, language, codeField.text, isPinned, isFavorite, isArchived, isLocked) {
        if (title.isBlank() && codeField.text.isBlank()) return@LaunchedEffect
        delay(900)
        onSave(buildItem(), false)
    }

    BackHandler {
        if (title.isNotBlank() || codeField.text.isNotBlank()) onSave(buildItem(), false)
        onBack()
    }

    fun insertSnippet(snippet: String) {
        val text = codeField.text
        val start = codeField.selection.start.coerceIn(0, text.length)
        val end = codeField.selection.end.coerceIn(start, text.length)
        val updated = text.substring(0, start) + snippet + text.substring(end)
        codeField = TextFieldValue(updated, TextRange(start + snippet.length))
    }

    val lineCount = remember(codeField.text) { maxOf(1, codeField.text.count { it == '\n' } + 1) }
    val highlighted = remember(codeField.text, language, extras.isDark) {
        highlightCode(
            code = codeField.text,
            keywordColor = extras.syntaxKeyword,
            stringColor = extras.syntaxString,
            numberColor = extras.syntaxNumber,
            commentColor = extras.syntaxComment,
            typeColor = extras.syntaxType
        )
    }
    val liveSyntaxTransformation = remember(extras.syntaxKeyword, extras.syntaxString, extras.syntaxNumber, extras.syntaxComment, extras.syntaxType) {
        VisualTransformation { text ->
            if (text.text.length > 20_000) {
                TransformedText(text, OffsetMapping.Identity)
            } else {
                TransformedText(
                    highlightCode(
                        code = text.text,
                        keywordColor = extras.syntaxKeyword,
                        stringColor = extras.syntaxString,
                        numberColor = extras.syntaxNumber,
                        commentColor = extras.syntaxComment,
                        typeColor = extras.syntaxType
                    ),
                    OffsetMapping.Identity
                )
            }
        }
    }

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
            IconButton(onClick = {
                if (title.isNotBlank() || codeField.text.isNotBlank()) onSave(buildItem(), false)
                onBack()
            }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    "Codebase",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface
                )
                Text("${language.label} · .${language.extension}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            IconButton(onClick = { onCopyCode(codeField.text) }) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy code", tint = cs.onSurface, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = { previewMode = !previewMode }) {
                Icon(
                    if (previewMode) Icons.Rounded.Edit else Icons.Rounded.Visibility,
                    contentDescription = "Toggle highlight preview",
                    tint = if (previewMode) cs.primary else cs.onSurface
                )
            }
            IconButton(
                onClick = { onSave(buildItem(), true) },
                modifier = Modifier.testTag("code_save_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Save snippet", tint = cs.primary)
            }
            Box {
                IconButton(onClick = { moreMenuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = cs.onSurface)
                }
                DropdownMenu(
                    expanded = moreMenuOpen,
                    onDismissRequest = { moreMenuOpen = false },
                    containerColor = cs.surface
                ) {
                    DropdownMenuItem(text = { Text(if (isPinned) "Unpin" else "Pin") }, leadingIcon = { Icon(Icons.Rounded.PushPin, null) }, onClick = { isPinned = !isPinned; moreMenuOpen = false })
                    DropdownMenuItem(text = { Text(if (isFavorite) "Unfavorite" else "Favorite") }, leadingIcon = { Icon(Icons.Rounded.Star, null) }, onClick = { isFavorite = !isFavorite; moreMenuOpen = false })
                    DropdownMenuItem(text = { Text(if (isLocked) "Unlock" else "Lock with PIN") }, leadingIcon = { Icon(if (isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock, null) }, onClick = { isLocked = !isLocked; moreMenuOpen = false })
                    DropdownMenuItem(text = { Text("Export (.${language.extension} / ZIP)") }, leadingIcon = { Icon(Icons.Rounded.IosShare, null) }, onClick = {
                        val item = buildItem()
                        onSave(item, false)
                        onExport(item)
                        moreMenuOpen = false
                    })
                    if (existingItem != null) {
                        DropdownMenuItem(text = { Text("Duplicate") }, leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) }, onClick = { onDuplicate(itemId); moreMenuOpen = false })
                    }
                    DropdownMenuItem(text = { Text(if (isArchived) "Restore" else "Archive") }, leadingIcon = { Icon(Icons.Rounded.Archive, null) }, onClick = { isArchived = !isArchived; moreMenuOpen = false })
                    if (existingItem != null) {
                        DropdownMenuItem(text = { Text("Delete", color = cs.error) }, leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = cs.error) }, onClick = { showDeleteConfirm = true; moreMenuOpen = false })
                    }
                }
            }
        }

        HorizontalDivider(color = cs.outline)

        // Metadata + Language Selector row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cs.surface)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = PoppinsFamily, color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (title.isEmpty()) Text("Snippet title", style = MaterialTheme.typography.titleLarge.copy(fontFamily = PoppinsFamily), color = cs.onSurfaceVariant.copy(alpha = 0.5f))
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("code_title_input")
                )
                Box {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceVariant)
                            .border(1.dp, cs.outline, RoundedCornerShape(12.dp))
                            .clickable { langMenuOpen = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Code, null, tint = cs.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(language.label, style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                    }
                    DropdownMenu(
                        expanded = langMenuOpen,
                        onDismissRequest = { langMenuOpen = false },
                        containerColor = cs.surface
                    ) {
                        CodeLanguage.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text("${lang.label} (.${lang.extension})") },
                                onClick = { language = lang; langMenuOpen = false }
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BasicTextField(
                    value = collection,
                    onValueChange = { collection = it },
                    textStyle = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant),
                    cursorBrush = SolidColor(cs.primary),
                    decorationBox = { inner ->
                        Box {
                            if (collection.isEmpty()) Text("Collection", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant.copy(alpha = 0.5f))
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                BasicTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    textStyle = MaterialTheme.typography.labelSmall.copy(color = cs.primary),
                    cursorBrush = SolidColor(cs.primary),
                    decorationBox = { inner ->
                        Box {
                            if (tagsText.isEmpty()) Text("tags, comma-separated", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant.copy(alpha = 0.5f))
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        HorizontalDivider(color = cs.outline)

        // Full-Height Code Canvas with line numbers
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(if (extras.isDark) cs.background else cs.surface)
        ) {
            val minCanvasHeight = (maxHeight - 24.dp).coerceAtLeast(240.dp)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 14.dp)
            ) {
                // Line numbers gutter
                Column(
                    modifier = Modifier
                        .width(48.dp)
                        .padding(end = 10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    for (i in 1..lineCount) {
                        Text(
                            text = i.toString(),
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = cs.onSurfaceVariant.copy(alpha = 0.45f)
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .padding(end = 20.dp)
                ) {
                    if (previewMode) {
                        Text(
                            text = highlighted.ifEmpty { AnnotatedString("// Empty snippet") },
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = cs.onSurface
                            ),
                            modifier = Modifier
                                .widthIn(min = 640.dp)
                                .heightIn(min = minCanvasHeight)
                        )
                    } else {
                        BasicTextField(
                            value = codeField,
                            onValueChange = { codeField = it },
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 20.sp,
                                color = cs.onSurface
                            ),
                            cursorBrush = SolidColor(cs.primary),
                            visualTransformation = liveSyntaxTransformation,
                            decorationBox = { inner ->
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 640.dp)
                                        .heightIn(min = minCanvasHeight)
                                ) {
                                    if (codeField.text.isEmpty()) {
                                        Text(
                                            "// Paste or write ${language.label} code here...",
                                            style = TextStyle(
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 12.5.sp,
                                                lineHeight = 20.sp,
                                                color = cs.onSurfaceVariant.copy(alpha = 0.45f)
                                            )
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .widthIn(min = 640.dp)
                                .heightIn(min = minCanvasHeight)
                                .testTag("code_body_input")
                        )
                    }
                }
            }
        }

        // Indentation & Symbol Helper Bar
        if (!previewMode) {
            HorizontalDivider(color = cs.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cs.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("TAB" to "    ", "{" to "{", "}" to "}", "(" to "(", ")" to ")", "=>" to " => ", "//" to "// ", "=" to " = ").forEach { (label, value) ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.surfaceVariant)
                            .border(1.dp, cs.outline, RoundedCornerShape(12.dp))
                            .clickable { insertSnippet(value) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = cs.onSurface)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = cs.surface,
            title = { Text("Delete Code Snippet?") },
            text = { Text("This snippet will be permanently removed from your device.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onDelete(itemId) }) {
                    Text("Delete", color = cs.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}

private fun highlightCode(
    code: String,
    keywordColor: Color,
    stringColor: Color,
    numberColor: Color,
    commentColor: Color,
    typeColor: Color
): AnnotatedString {
    val keywords = listOf(
        "fun", "val", "var", "class", "object", "interface", "return", "if", "else", "when", "for", "while",
        "import", "package", "private", "public", "suspend", "data", "override", "def", "function", "const",
        "let", "async", "await", "SELECT", "FROM", "WHERE", "INSERT", "UPDATE", "DELETE", "true", "false", "null", "try", "catch"
    )
    return buildAnnotatedString {
        append(code)
        Regex("(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')").findAll(code).forEach {
            addStyle(SpanStyle(color = stringColor), it.range.first, it.range.last + 1)
        }
        Regex("\\b\\d+(?:\\.\\d+)?\\b").findAll(code).forEach {
            addStyle(SpanStyle(color = numberColor), it.range.first, it.range.last + 1)
        }
        Regex("\\b(${keywords.joinToString("|")})\\b").findAll(code).forEach {
            addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.Bold), it.range.first, it.range.last + 1)
        }
        Regex("\\b[A-Z][A-Za-z0-9_]+\\b").findAll(code).forEach {
            addStyle(SpanStyle(color = typeColor), it.range.first, it.range.last + 1)
        }
        Regex("(//[^\\n]*|#[^\\n]*)").findAll(code).forEach {
            addStyle(SpanStyle(color = commentColor), it.range.first, it.range.last + 1)
        }
    }
}
