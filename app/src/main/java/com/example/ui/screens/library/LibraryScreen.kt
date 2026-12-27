package com.example.ui.screens.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LibraryCategory
import com.example.data.model.SortOption
import com.example.data.model.VaultItem
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.VaultItemCard
import com.example.ui.viewmodel.LibraryUiState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onCategorySelected: (LibraryCategory) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onSearchChange: (String) -> Unit,
    onItemClick: (VaultItem) -> Unit,
    onToggleSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onBatchExport: (List<String>) -> Unit,
    onBatchArchive: () -> Unit,
    onBatchDelete: () -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val selectionMode = state.selectedIds.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header or Multi-Select Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (selectionMode) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClearSelection) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancel selection", tint = cs.onBackground)
                    }
                    Text(
                        text = "${state.selectedIds.size} selected",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onBackground
                    )
                }
                Row {
                    IconButton(onClick = { onBatchExport(state.selectedIds.toList()) }) {
                        Icon(Icons.Rounded.IosShare, contentDescription = "Export selected", tint = cs.onSurface)
                    }
                    IconButton(onClick = onBatchArchive) {
                        Icon(Icons.Rounded.Archive, contentDescription = "Archive selected", tint = cs.onSurface)
                    }
                    IconButton(onClick = onBatchDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete selected", tint = cs.error)
                    }
                }
            } else {
                Column {
                    Text(
                        text = "KNOWLEDGE BASE",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = cs.onBackground
                    )
                }
                Box {
                    IconButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.testTag("library_sort_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sort options",
                            tint = cs.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        fontWeight = if (option == state.sortOption) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSortSelected(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text("Filter ${state.selectedCategory.label.lowercase()}...", color = cs.onSurfaceVariant)
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.onSurfaceVariant) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = cs.onSurfaceVariant)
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
                .padding(horizontal = 18.dp)
                .testTag("library_search_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LibraryCategory.entries) { category ->
                val selected = state.selectedCategory == category
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) cs.primary else cs.surface)
                        .border(1.dp, if (selected) cs.primary else cs.outline, RoundedCornerShape(20.dp))
                        .clickable { onCategorySelected(category) }
                        .padding(horizontal = 14.dp)
                        .testTag("category_chip_${category.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) cs.onPrimary else cs.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Result count hint
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${state.filteredItems.size} item${if (state.filteredItems.size == 1) "" else "s"} · ${state.sortOption.label}",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant
            )
            if (!selectionMode && state.filteredItems.isNotEmpty()) {
                Text(
                    text = "Long-press to select",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        // Content List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.filteredItems.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    EmptyVaultState(
                        icon = Icons.Rounded.FolderOpen,
                        title = "No ${state.selectedCategory.label.lowercase()}",
                        message = "Items saved in this category stay organized locally on your device.",
                        ctaLabel = if (state.selectedCategory == LibraryCategory.ARCHIVED) null else "Add New Entry",
                        onCtaClick = if (state.selectedCategory == LibraryCategory.ARCHIVED) null else onCreateClick
                    )
                }
            } else {
                items(state.filteredItems, key = { it.id }) { item ->
                    val isSelected = state.selectedIds.contains(item.id)
                    Box(
                        modifier = Modifier.combinedClickable(
                            onClick = {
                                if (selectionMode) onToggleSelect(item.id)
                                else onItemClick(item)
                            },
                            onLongClick = { onToggleSelect(item.id) }
                        )
                    ) {
                        VaultItemCard(
                            item = item,
                            isSelected = isSelected,
                            selectionMode = selectionMode,
                            onClick = {
                                if (selectionMode) onToggleSelect(item.id)
                                else onItemClick(item)
                            }
                        )
                    }
                }
            }
        }
    }
}
