package com.example.ui.screens.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.VaultItem
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.SectionHeader
import com.example.ui.components.VaultItemCard
import com.example.ui.components.itemTypeIcon
import com.example.ui.theme.LocalNoteSunColors

@Composable
fun HomeScreen(
    allItems: List<VaultItem>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onItemClick: (VaultItem) -> Unit,
    onCreateFirstNote: () -> Unit,
    onOpenLibrary: () -> Unit,
    onLockVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val extras = LocalNoteSunColors.current

    val activeItems = remember(allItems) { allItems.filter { !it.isArchived } }
    val searchResults = remember(activeItems, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else activeItems.filter { item ->
            item.title.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.type.displayName.lowercase().contains(q) ||
                item.tags.any { it.lowercase().contains(q) } ||
                item.codeLanguage.lowercase().contains(q) ||
                (!item.isLocked && item.previewSnippet.lowercase().contains(q))
        }
    }

    val pinnedItems = remember(activeItems) { activeItems.filter { it.isPinned }.take(6) }
    val favoriteItems = remember(activeItems) { activeItems.filter { it.isFavorite }.take(6) }
    val recentSecure = remember(activeItems) {
        activeItems.filter { it.isLocked }
            .sortedByDescending { maxOf(it.lastAccessedAt, it.updatedAt) }
            .take(4)
    }
    val recentChronological = remember(activeItems) {
        activeItems.sortedByDescending { it.updatedAt }.take(20)
    }
    val encryptedCount = remember(activeItems) { activeItems.count { it.isLocked } }
    val codeCount = remember(activeItems) { activeItems.count { it.type.categoryKey == "code" } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "PRIVATE · OFFLINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "NoteSun",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = cs.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(cs.surface)
                        .border(1.dp, cs.outline, CircleShape)
                        .clickable { onLockVault() }
                        .testTag("home_lock_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Lock Vault Now",
                        tint = cs.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Security-aware Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        "Search titles, tags, notes...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.onSurfaceVariant)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = cs.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cs.surface,
                    unfocusedContainerColor = cs.surface,
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        // Search Results Mode
        if (searchQuery.isNotBlank()) {
            item {
                SectionHeader(title = "Search Results (${searchResults.size})")
            }
            if (searchResults.isEmpty()) {
                item {
                    EmptyVaultState(
                        icon = Icons.Rounded.Search,
                        title = "No matches found",
                        message = "Encrypted secret values are excluded from search for your privacy."
                    )
                }
            } else {
                items(searchResults, key = { it.id }) { item ->
                    VaultItemCard(item = item, onClick = { onItemClick(item) })
                }
            }
        } else {
            // Compact stats strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "ENTRIES",
                        value = activeItems.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "ENCRYPTED",
                        value = encryptedCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "SNIPPETS",
                        value = codeCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (activeItems.isEmpty()) {
                item {
                    EmptyVaultState(
                        icon = Icons.Rounded.NoteAdd,
                        title = "Your vault is empty",
                        message = "Create your first encrypted password, rich note, code snippet, or import private media. Everything stays strictly on this device.",
                        ctaLabel = "Create First Entry",
                        onCtaClick = onCreateFirstNote,
                        modifier = Modifier.testTag("home_empty_create_cta")
                    )
                }
            } else {
                // Pinned horizontal shelf
                if (pinnedItems.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Pinned")
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(pinnedItems, key = { "pin_${it.id}" }) { item ->
                                HighlightMiniCard(
                                    item = item,
                                    onClick = { onItemClick(item) }
                                )
                            }
                        }
                    }
                }

                // Recently Accessed Secure Items
                if (recentSecure.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Secure Vault")
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentSecure, key = { "sec_${it.id}" }) { item ->
                                Row(
                                    modifier = Modifier
                                        .width(195.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(cs.surface)
                                        .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
                                        .clickable { onItemClick(item) }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(cs.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = cs.primary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "AES-256 · Locked",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Favorites shelf
                if (favoriteItems.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Favorites")
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(favoriteItems, key = { "fav_${it.id}" }) { item ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(cs.surface)
                                        .border(1.dp, cs.outline, RoundedCornerShape(14.dp))
                                        .clickable { onItemClick(item) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = extras.warning,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cs.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Chronological Recent List
                item {
                    SectionHeader(
                        title = "Recent Entries",
                        actionLabel = "View Library",
                        onAction = onOpenLibrary
                    )
                }
                items(recentChronological, key = { it.id }) { item ->
                    VaultItemCard(item = item, onClick = { onItemClick(item) })
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = cs.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant
        )
    }
}

@Composable
private fun HighlightMiniCard(item: VaultItem, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(185.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(cs.surface)
            .border(1.dp, cs.outline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (item.isLocked) Icons.Rounded.Lock else itemTypeIcon(item.type),
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = item.type.shortLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = cs.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (item.isLocked) "Encrypted · PIN required"
            else item.previewSnippet.ifBlank { item.description.ifBlank { "Tap to open" } },
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
