package com.example.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ItemType
import com.example.data.model.LibraryCategory
import com.example.data.model.VaultItem
import com.example.ui.components.DefaultDesignEasing
import com.example.ui.components.NotchedPinnedCard
import com.example.ui.components.OrangePillFab
import com.example.ui.components.PaperNoteGridCard
import com.example.ui.components.PinnedChecklistRow
import com.example.ui.components.SmallPeekingMascot
import com.example.ui.components.SparkleMark
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.InkBlack
import com.example.ui.theme.KalamFamily
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SearchBorder
import com.example.ui.theme.SurfaceChip
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceIcon
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Redesigned HomeScreen matching design.md:
 * - NO bottom navigation bar
 * - "Your notes" header with Settings gear & orange Sparkle quick menu
 * - Living scalloped orange mascot peeking behind the search bar
 * - Flat #191919 search bar with #FF6B00 focus border
 * - Category filter chips (#FFFFFF active / #222222 inactive)
 * - Signature notched Pinned Card
 * - "Recent note" + funnel icon (opens full Library screen)
 * - 2-column Paper Note Grid with protruding paperclips & Caveat text
 * - Centered floating orange pill FAB with squash + ripple ring
 */
@Composable
fun HomeScreen(
    allItems: List<VaultItem>,
    searchQuery: String,
    userLastName: String = "",
    onOpenKeown: () -> Unit = {},
    onSearchChange: (String) -> Unit,
    onItemClick: (VaultItem) -> Unit,
    onCreateClick: () -> Unit,
    onCreateTypeClick: (ItemType) -> Unit,
    onOpenLibrary: (LibraryCategory?) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onLockVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var selectedChip by remember { mutableStateOf(LibraryCategory.ALL) }
    var searchFocused by remember { mutableStateOf(false) }
    var sparkleMenuOpen by remember { mutableStateOf(false) }
    var squintCount by remember { mutableIntStateOf(0) }
    val sparkleRot = remember { Animatable(0f) }

    val activeItems = remember(allItems) { allItems.filter { !it.isArchived } }
    val chipFiltered = remember(activeItems, selectedChip) {
        when (selectedChip) {
            LibraryCategory.ALL -> activeItems
            LibraryCategory.TEXT -> activeItems.filter { it.type == ItemType.TEXT_NOTE }
            LibraryCategory.CODE -> activeItems.filter { it.type == ItemType.CODE_SNIPPET }
            LibraryCategory.PASSWORDS -> activeItems.filter { it.type == ItemType.PASSWORD }
            LibraryCategory.API_KEYS -> activeItems.filter { it.type == ItemType.API_KEY }
            LibraryCategory.ENV_VARS -> activeItems.filter { it.type == ItemType.ENV_VAR }
            LibraryCategory.DOCUMENTS -> activeItems.filter { it.type == ItemType.DOCUMENT }
            LibraryCategory.IMAGES -> activeItems.filter { it.type == ItemType.IMAGE }
            LibraryCategory.VIDEOS -> activeItems.filter { it.type == ItemType.VIDEO }
            LibraryCategory.CREDENTIALS -> activeItems.filter { it.type == ItemType.CREDENTIAL }
            LibraryCategory.FAVORITES -> activeItems.filter { it.isFavorite }
            LibraryCategory.ARCHIVED -> allItems.filter { it.isArchived }
        }
    }

    val queryTrimmed = searchQuery.trim().lowercase()
    val hasQuery = queryTrimmed.isNotEmpty()
    val matchesSearch: (VaultItem) -> Boolean = remember(queryTrimmed) {
        { item ->
            queryTrimmed.isEmpty() ||
                item.title.lowercase().contains(queryTrimmed) ||
                item.description.lowercase().contains(queryTrimmed) ||
                item.type.displayName.lowercase().contains(queryTrimmed) ||
                item.tags.any { it.lowercase().contains(queryTrimmed) } ||
                item.codeLanguage.lowercase().contains(queryTrimmed) ||
                (!item.isLocked && item.previewSnippet.lowercase().contains(queryTrimmed))
        }
    }

    val pinnedItems = remember(activeItems) { activeItems.filter { it.isPinned }.take(3) }
    val gridItems = remember(chipFiltered) { chipFiltered.sortedByDescending { it.updatedAt } }
    val nowLabel = remember {
        "Today • ${SimpleDateFormat("hh:mm a", Locale.US).format(Date())}"
    }

    val pinnedRows = remember(pinnedItems, allItems) {
        if (pinnedItems.isNotEmpty()) {
            pinnedItems.map { item ->
                PinnedChecklistRow(
                    id = item.id,
                    text = item.title,
                    accentWord = if (item.isLocked) "locked" else if (item.isFavorite) "★" else null,
                    checked = false,
                    isLocked = item.isLocked,
                    onClick = { onItemClick(item) }
                )
            }
        } else {
            listOf(
                PinnedChecklistRow(
                    id = "start_note",
                    text = "Write a private note",
                    accentWord = "now",
                    onClick = { onCreateTypeClick(ItemType.TEXT_NOTE) }
                ),
                PinnedChecklistRow(
                    id = "start_pw",
                    text = "Save an encrypted password",
                    isLocked = true,
                    onClick = { onCreateTypeClick(ItemType.PASSWORD) }
                ),
                PinnedChecklistRow(
                    id = "start_code",
                    text = "Store a code snippet",
                    onClick = { onCreateTypeClick(ItemType.CODE_SNIPPET) }
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header row: personalized greeting + "Your notes" + Settings Gear + Orange Sparkle Menu
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (userLastName.isNotBlank()) {
                                Text(
                                    text = "Welcome back again, $userLastName",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = KalamFamily,
                                        fontSize = 15.sp
                                    ),
                                    color = MascotOrange,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "Your notes",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = cs.onBackground
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Settings button (#0A0A0A, 46x46, 14dp radius)
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (cs.background == PureBlack) SurfaceIcon else cs.surface)
                                    .border(1.dp, if (cs.background == PureBlack) Color(0xFF1F1F1F) else cs.outline, RoundedCornerShape(14.dp))
                                    .clickable { onOpenSettings() }
                                    .testTag("home_settings_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings",
                                    tint = cs.onBackground,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Orange Sparkle button (spins 180°, mascot squints, opens quick vault menu)
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (cs.background == PureBlack) SurfaceIcon else cs.surface)
                                        .border(1.dp, if (cs.background == PureBlack) Color(0xFF1F1F1F) else cs.outline, RoundedCornerShape(14.dp))
                                        .clickable {
                                            squintCount++
                                            scope.launch {
                                                sparkleRot.snapTo(0f)
                                                sparkleRot.animateTo(180f, tween(380, easing = DefaultDesignEasing))
                                            }
                                            sparkleMenuOpen = true
                                        }
                                        .testTag("home_sparkle_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SparkleMark(
                                        color = MascotOrange,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer { rotationZ = sparkleRot.value }
                                    )
                                }
                                DropdownMenu(
                                    expanded = sparkleMenuOpen,
                                    onDismissRequest = { sparkleMenuOpen = false },
                                    containerColor = SurfaceDark
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Ask Keown Assistant", color = PureWhite) },
                                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, tint = MascotOrange) },
                                        onClick = { sparkleMenuOpen = false; onOpenKeown() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Full Library & Filters", color = PureWhite) },
                                        leadingIcon = { Icon(Icons.Rounded.FolderOpen, null, tint = MascotOrange) },
                                        onClick = { sparkleMenuOpen = false; onOpenLibrary(selectedChip) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("About & CodeSun", color = PureWhite) },
                                        leadingIcon = { Icon(Icons.Rounded.Info, null, tint = MascotOrange) },
                                        onClick = { sparkleMenuOpen = false; onOpenAbout() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Lock Vault Now", color = PureWhite) },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = MascotOrange) },
                                        onClick = { sparkleMenuOpen = false; onLockVault() }
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Keown assistant pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(cs.surface)
                            .border(1.dp, SearchBorder, RoundedCornerShape(24.dp))
                            .clickable {
                                squintCount++
                                onOpenKeown()
                            }
                            .padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp)
                            .testTag("home_keown_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MascotOrange.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_keown_mascot),
                                contentDescription = "Keown assistant",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = if (userLastName.isNotBlank()) "Ask Keown, $userLastName" else "Ask Keown for tips",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                            color = cs.onSurface
                        )
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MascotOrange,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Peeking Mascot directly behind Search Bar (tappable to open Keown!)
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Small orange mascot centered, peaking above search bar (everything below search top is covered)
                    SmallPeekingMascot(
                        squintTrigger = squintCount,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-6).dp)
                            .size(width = 99.dp, height = 63.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                squintCount++
                                onOpenKeown()
                            }
                    )

                    // Search bar layered above mascot bottom edge (57dp, #191919, 16dp radius)
                    Row(
                        modifier = Modifier
                            .padding(top = 42.dp)
                            .fillMaxWidth()
                            .height(57.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .border(
                                width = if (searchFocused) 1.5.dp else 1.dp,
                                color = if (searchFocused) MascotOrange else SearchBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = if (searchFocused) MascotOrange else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search your notes...",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                                    color = TextMuted
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    color = cs.onSurface
                                ),
                                cursorBrush = SolidColor(MascotOrange),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { searchFocused = it.isFocused }
                                    .testTag("home_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips (#FFFFFF active / #222222 inactive, 38dp height, 10dp radius)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val chips = listOf(
                        LibraryCategory.ALL to "All",
                        LibraryCategory.TEXT to "Notes",
                        LibraryCategory.CODE to "Code",
                        LibraryCategory.PASSWORDS to "Passwords",
                        LibraryCategory.API_KEYS to "API Keys",
                        LibraryCategory.ENV_VARS to ".env",
                        LibraryCategory.DOCUMENTS to "Docs",
                        LibraryCategory.IMAGES to "Images",
                        LibraryCategory.VIDEOS to "Videos",
                        LibraryCategory.FAVORITES to "Favorites",
                        LibraryCategory.ARCHIVED to "Archive"
                    )
                    items(chips) { (category, label) ->
                        val active = selectedChip == category
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) PureWhite else if (cs.background == PureBlack) SurfaceChip else cs.surfaceVariant)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { selectedChip = category }
                                .padding(horizontal = if (label == "All") 20.dp else 16.dp)
                                .testTag("home_chip_${category.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (active) InkBlack else TextMuted
                            )
                        }
                    }
                }
            }

            // Signature Notched Pinned Card
            item {
                NotchedPinnedCard(
                    title = if (pinnedItems.isNotEmpty()) "Pinned vault" else "Quick start",
                    timestampText = nowLabel,
                    rows = pinnedRows,
                    onEditClick = { onOpenLibrary(LibraryCategory.ALL) },
                    onSparkleClick = { squintCount++ }
                )
            }

            // Section label "Recent note" + outline funnel icon (opens Library with sorting/batch)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (hasQuery) "Search results" else "Recent note",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = TextDim
                    )
                    IconButton(
                        onClick = { onOpenLibrary(selectedChip) },
                        modifier = Modifier.testTag("home_filter_library_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterAlt,
                            contentDescription = "Open full library and filters",
                            tint = TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 2-Column Paper Note Grid
            if (gridItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.surface)
                            .clickable { onCreateClick() }
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No entries here yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the orange + button below to create your first note, secret, or snippet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            } else {
                val rows = gridItems.chunked(2)
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        pair.forEach { item ->
                            val matched = matchesSearch(item)
                            PaperNoteGridCard(
                                item = item,
                                isHighlighted = hasQuery && matched,
                                dimmed = hasQuery && !matched,
                                onClick = { onItemClick(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Bottom fade to black behind the FAB (design.md section 7b)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, cs.background.copy(alpha = 0.88f), cs.background)
                    )
                )
        )

        // Centered floating orange pill FAB (160x59 dp, 40dp from bottom)
        OrangePillFab(
            onClick = onCreateClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 26.dp)
        )
    }
}
