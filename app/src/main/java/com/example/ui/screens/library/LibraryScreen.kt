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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LibraryCategory
import com.example.data.model.SortOption
import com.example.data.model.VaultItem
import com.example.ui.components.EmptyVaultState
import com.example.ui.components.OrangePillFab
import com.example.ui.components.VaultItemCard
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MascotOrange
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SearchBorder
import com.example.ui.theme.SurfaceChip
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val selectionMode = state.selectedIds.isNotEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (selectionMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClearSelection) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel selection", tint = cs.onBackground)
                        }
                        Text("${state.selectedIds.size} selected", style = MaterialTheme.typography.titleLarge, color = cs.onBackground)
                    }
                    Row {
                        IconButton(onClick = { onBatchExport(state.selectedIds.toList()) }) {
                            Icon(Icons.Rounded.IosShare, contentDescription = "Export selected", tint = MascotOrange)
                        }
                        IconButton(onClick = onBatchArchive) {
                            Icon(Icons.Rounded.Archive, contentDescription = "Archive selected", tint = cs.onSurface)
                        }
                        IconButton(onClick = onBatchDelete) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete selected", tint = cs.error)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = cs.onBackground)
                        }
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                            color = cs.onBackground
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier.testTag("library_sort_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort options", tint = MascotOrange)
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                            containerColor = SurfaceDark
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            color = if (option == state.sortOption) MascotOrange else PureWhite,
                                            fontWeight = if (option == state.sortOption) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = { onSortSelected(option); sortMenuExpanded = false }
                                )
                            }
                        }
                    }
                }
            }

            // Flat #191919 search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cs.surface)
                    .border(1.dp, SearchBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.searchQuery.isEmpty()) {
                        Text("Filter ${state.selectedCategory.label.lowercase()}...", color = TextMuted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(MascotOrange),
                        modifier = Modifier.fillMaxWidth().testTag("library_search_input")
                    )
                }
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Flat category chips (#FFFFFF active, #222222 inactive, 10dp radius)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(LibraryCategory.entries) { category ->
                    val selected = state.selectedCategory == category
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) PureWhite else if (cs.background == PureBlack) SurfaceChip else cs.surfaceVariant)
                            .clickable { onCategorySelected(category) }
                            .padding(horizontal = 14.dp)
                            .testTag("category_chip_${category.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) InkBlack else TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.filteredItems.size} item${if (state.filteredItems.size == 1) "" else "s"} · ${state.sortOption.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim
                )
                if (!selectionMode && state.filteredItems.isNotEmpty()) {
                    Text("Long-press to select", style = MaterialTheme.typography.labelSmall, color = TextDim)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 126.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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

        if (!selectionMode) {
            OrangePillFab(
                onClick = onCreateClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 26.dp)
            )
        }
    }
}
