package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.InboxItem
import com.example.data.database.ItemType
import com.example.share.ClipboardHelper
import com.example.share.ShareHelper
import com.example.ui.InboxViewModel
import com.example.ui.components.InboxCard
import com.example.ui.components.MoveToFolderDialog
import com.example.ui.viewers.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    viewModel: InboxViewModel,
    onOpenWebAccess: () -> Unit,
    onBackToFolders: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()

    val folderNameMap = remember(folders) { folders.associate { it.id to it.name } }
    val activeFolder = remember(uiState.selectedFolderId, folders) {
        uiState.selectedFolderId?.let { id -> folders.firstOrNull { it.id == id } }
    }
    val isInCollection = activeFolder != null || uiState.isFavoritesTab || uiState.isArchiveTab
    val hasActiveFilter = uiState.searchQuery.isNotBlank() || uiState.selectedTypeFilter != null

    var activeDialogItemId by remember { mutableStateOf<Long?>(null) }
    val activeDialogItem = remember(activeDialogItemId, items) {
        activeDialogItemId?.let { id -> items.firstOrNull { it.id == id } }
    }
    // Keep dialog closed if the active item disappeared (e.g. deleted or archived out of current scope)
    LaunchedEffect(activeDialogItemId, items) {
        if (activeDialogItemId != null && activeDialogItem == null) {
            activeDialogItemId = null
        }
    }

    var moveTargetIds by remember { mutableStateOf<List<Long>?>(null) }
    var moveCurrentFolderId by remember { mutableStateOf<Long?>(null) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddUrlDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.saveUri(context.contentResolver, it) {
                val dest = activeFolder?.name ?: "Inbox"
                Toast.makeText(context, "Saved file to $dest", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp)
        ) {
            // Active Folder / Favorites / Archive Context Banner
            if (isInCollection) {
                val bannerIcon = when {
                    uiState.isFavoritesTab -> Icons.Default.Star
                    uiState.isArchiveTab -> Icons.Default.Archive
                    else -> Icons.Default.FolderOpen
                }
                val bannerLabel = when {
                    uiState.isFavoritesTab -> "Favorites"
                    uiState.isArchiveTab -> "Archive"
                    else -> "Viewing folder: ${activeFolder?.name.orEmpty()}"
                }
                val bannerCountText = if (items.size == 1) "1 item" else "${items.size} items"

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp)
                        .testTag("active_collection_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = bannerIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bannerLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = bannerCountText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        TextButton(
                            onClick = onBackToFolders,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("banner_back_to_folders_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("All Items")
                        }
                    }
                }
            }

            // Multi-select Action Bar or Search Bar
            if (uiState.isMultiSelectMode) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.selectedItemIds.size} Selected",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val selectedItems = items.filter { it.id in uiState.selectedItemIds }
                                    ShareHelper.shareItemsBulk(context, selectedItems)
                                },
                                modifier = Modifier.testTag("multi_select_share_button")
                            ) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "Share Selected",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            IconButton(
                                onClick = {
                                    moveTargetIds = uiState.selectedItemIds.toList()
                                    moveCurrentFolderId = null
                                },
                                modifier = Modifier.testTag("multi_select_move_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.DriveFileMove,
                                    contentDescription = "Move Selected to Folder",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteSelectedItems() },
                                modifier = Modifier.testTag("multi_select_delete_button")
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Selected",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearSelection() },
                                modifier = Modifier.testTag("multi_select_cancel_button")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Cancel Selection",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            } else {
                // Search Bar & Grid/List Toggle
                val searchHint = when {
                    activeFolder != null -> "Search in ${activeFolder.name}..."
                    uiState.isFavoritesTab -> "Search favorites..."
                    uiState.isArchiveTab -> "Search archive..."
                    else -> "Search everything..."
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text(searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("inbox_search_input")
                    )

                    IconButton(
                        onClick = { viewModel.toggleGridView() },
                        modifier = Modifier.testTag("toggle_view_mode_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                            contentDescription = if (uiState.isGridView) "Switch to list view" else "Switch to grid view"
                        )
                    }
                }
            }

            // Filter Chips
            val filters = listOf(
                null to "All",
                ItemType.TEXT to "Text",
                ItemType.URL to "Links",
                ItemType.IMAGE to "Images",
                ItemType.AUDIO to "Audio",
                ItemType.VIDEO to "Video",
                ItemType.PDF to "PDFs",
                ItemType.FILE to "Files"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                items(filters) { (type, label) ->
                    FilterChip(
                        selected = uiState.selectedTypeFilter == type,
                        onClick = { viewModel.setTypeFilter(type) },
                        label = { Text(label) }
                    )
                }
            }

            // Main Items Grid / List
            if (items.isEmpty()) {
                val emptyIcon = when {
                    hasActiveFilter -> Icons.Default.SearchOff
                    uiState.isFavoritesTab -> Icons.Default.StarOutline
                    uiState.isArchiveTab -> Icons.Default.Archive
                    activeFolder != null -> Icons.Default.FolderOpen
                    else -> Icons.Default.Inbox
                }
                val emptyTitle = when {
                    hasActiveFilter -> "No matching items found"
                    uiState.isFavoritesTab -> "No favorites yet"
                    uiState.isArchiveTab -> "Archive is empty"
                    activeFolder != null -> "This folder is empty"
                    else -> "Inbox is empty"
                }
                val emptySubtitle = when {
                    hasActiveFilter -> "Try a different keyword or clear your active filters."
                    uiState.isFavoritesTab -> "Star items to keep them handy here."
                    uiState.isArchiveTab -> "Archived notes and files appear here."
                    activeFolder != null -> "Add a note, link, or file below to save it into ${activeFolder.name}."
                    else -> "Add a note, link, or file below, or send from your browser via Web Access."
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Icon(
                            imageVector = emptyIcon,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                        Text(
                            text = emptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = emptySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                        if (hasActiveFilter) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { viewModel.clearAllFilters() },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("clear_filters_button")
                            ) {
                                Text("Clear filters")
                            }
                        } else if (!isInCollection) {
                            Spacer(modifier = Modifier.height(4.dp))
                            TextButton(
                                onClick = onOpenWebAccess,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Web Access")
                            }
                        }
                    }
                }
            } else {
                val columns = if (uiState.isGridView) GridCells.Fixed(2) else GridCells.Fixed(1)
                LazyVerticalGrid(
                    columns = columns,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items, key = { it.id }) { item ->
                        // Hide redundant folder badge when already viewing that exact folder
                        val badgeFolderName = if (uiState.selectedFolderId == null) {
                            item.folderId?.let { folderNameMap[it] }
                        } else {
                            null
                        }

                        InboxCard(
                            item = item,
                            folderName = badgeFolderName,
                            isSelected = uiState.selectedItemIds.contains(item.id),
                            isMultiSelectMode = uiState.isMultiSelectMode,
                            onClick = {
                                if (uiState.isMultiSelectMode) {
                                    viewModel.toggleItemSelection(item.id)
                                } else {
                                    activeDialogItemId = item.id
                                }
                            },
                            onLongClick = {
                                viewModel.toggleItemSelection(item.id)
                            },
                            onToggleFavorite = {
                                viewModel.toggleFavorite(item)
                            },
                            onCopy = if (ClipboardHelper.canCopyItem(item)) {
                                { ClipboardHelper.copyItem(context, item) }
                            } else {
                                null
                            },
                            onShare = {
                                ShareHelper.shareItem(context, item)
                            },
                            onMoveToFolder = {
                                moveTargetIds = listOf(item.id)
                                moveCurrentFolderId = item.folderId
                            },
                            onToggleArchive = {
                                viewModel.toggleArchive(item)
                                val msg = if (item.archived) "Restored to Inbox" else "Moved to Archive"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            onDelete = {
                                viewModel.deleteItem(item)
                                Toast.makeText(context, "Deleted item", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // Bottom Action FAB Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallFloatingActionButton(
                    onClick = { showAddUrlDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.testTag("add_link_fab")
                ) {
                    Icon(Icons.Default.Link, contentDescription = "Add Link")
                }

                Spacer(modifier = Modifier.width(8.dp))

                SmallFloatingActionButton(
                    onClick = { filePicker.launch(arrayOf("*/*")) },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.testTag("import_file_fab")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = "Import File")
                }

                Spacer(modifier = Modifier.width(8.dp))

                ExtendedFloatingActionButton(
                    onClick = { showAddNoteDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("New Note") },
                    modifier = Modifier.testTag("add_note_fab")
                )
            }
        }
    }

    // Active Item Viewer Dialog
    activeDialogItem?.let { item ->
        val openMoveForCurrentItem = {
            moveTargetIds = listOf(item.id)
            moveCurrentFolderId = item.folderId
        }
        when (item.type) {
            ItemType.TEXT, ItemType.URL -> TextViewerDialog(
                item = item,
                onDismiss = { activeDialogItemId = null },
                onSaveEdit = { title, text ->
                    val updated = if (item.type == ItemType.URL) {
                        item.copy(title = title, url = text)
                    } else {
                        item.copy(title = title, text = text)
                    }
                    viewModel.updateItem(updated)
                },
                onDelete = {
                    viewModel.deleteItem(item)
                    activeDialogItemId = null
                },
                onToggleFavorite = { viewModel.toggleFavorite(item) },
                onMoveToFolder = openMoveForCurrentItem,
                onToggleArchive = {
                    viewModel.toggleArchive(item)
                    val msg = if (item.archived) "Restored to Inbox" else "Moved to Archive"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    activeDialogItemId = null
                }
            )
            ItemType.IMAGE -> ImageViewerDialog(
                item = item,
                onDismiss = { activeDialogItemId = null },
                onDelete = {
                    viewModel.deleteItem(item)
                    activeDialogItemId = null
                },
                onMoveToFolder = openMoveForCurrentItem
            )
            ItemType.AUDIO -> AudioPlayerDialog(
                item = item,
                onDismiss = { activeDialogItemId = null },
                onDelete = {
                    viewModel.deleteItem(item)
                    activeDialogItemId = null
                },
                onMoveToFolder = openMoveForCurrentItem,
                onShare = { ShareHelper.shareItem(context, item) }
            )
            ItemType.VIDEO -> VideoPlayerDialog(
                item = item,
                onDismiss = { activeDialogItemId = null },
                onDelete = {
                    viewModel.deleteItem(item)
                    activeDialogItemId = null
                },
                onMoveToFolder = openMoveForCurrentItem,
                onShare = { ShareHelper.shareItem(context, item) }
            )
            else -> FileViewerDialog(
                item = item,
                onDismiss = { activeDialogItemId = null },
                onDelete = {
                    viewModel.deleteItem(item)
                    activeDialogItemId = null
                },
                onMoveToFolder = openMoveForCurrentItem
            )
        }
    }

    // Move to Folder Dialog
    moveTargetIds?.let { targetIds ->
        MoveToFolderDialog(
            itemCount = targetIds.size,
            folders = folders,
            currentFolderId = if (targetIds.size == 1) moveCurrentFolderId else null,
            onSelectFolder = { folderId, folderName ->
                if (targetIds.size == 1) {
                    viewModel.moveItemToFolder(targetIds.first(), folderId)
                } else {
                    viewModel.moveSelectedToFolder(folderId)
                }
                Toast.makeText(context, "Moved to $folderName", Toast.LENGTH_SHORT).show()
                moveTargetIds = null
            },
            onCreateAndMove = { newName ->
                viewModel.createFolderAndMoveItems(newName, targetIds) { createdName ->
                    Toast.makeText(context, "Moved to $createdName", Toast.LENGTH_SHORT).show()
                }
                moveTargetIds = null
            },
            onDismiss = { moveTargetIds = null }
        )
    }

    // Add Note Dialog
    if (showAddNoteDialog) {
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = {
                Text(if (activeFolder != null) "New Note in ${activeFolder.name}" else "New Note")
            },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("Type note text here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteText.isNotBlank()) {
                            viewModel.saveText(noteText)
                            val dest = activeFolder?.name ?: "Inbox"
                            Toast.makeText(context, "Saved note to $dest", Toast.LENGTH_SHORT).show()
                            showAddNoteDialog = false
                        }
                    },
                    enabled = noteText.isNotBlank(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddNoteDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add URL Dialog
    if (showAddUrlDialog) {
        var urlText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddUrlDialog = false },
            title = {
                Text(if (activeFolder != null) "Add Link to ${activeFolder.name}" else "Add Link")
            },
            text = {
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (urlText.isNotBlank()) {
                            viewModel.saveText(urlText)
                            val dest = activeFolder?.name ?: "Inbox"
                            Toast.makeText(context, "Saved link to $dest", Toast.LENGTH_SHORT).show()
                            showAddUrlDialog = false
                        }
                    },
                    enabled = urlText.isNotBlank(),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddUrlDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
