package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.database.InboxItem
import com.example.data.database.ItemType
import com.example.device.StorageInfoProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InboxCard(
    item: InboxItem,
    folderName: String? = null,
    isSelected: Boolean = false,
    isMultiSelectMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopy: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onMoveToFolder: (() -> Unit)? = null,
    onToggleArchive: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val dateStr = remember(item.createdAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(item.createdAt))
    }
    val storageProvider = remember(context) { StorageInfoProvider(context) }
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 0.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 14.dp)
        ) {
            // Header Row: Type chip + folder badge + Favorite + Overflow menu / Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = getTypeColor(item.type).copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = getTypeIcon(item.type),
                                contentDescription = item.type,
                                tint = getTypeColor(item.type),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = item.type,
                                style = MaterialTheme.typography.labelSmall,
                                color = getTypeColor(item.type)
                            )
                        }
                    }

                    if (!folderName.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = folderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isMultiSelectMode) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onClick() }
                        )
                    } else {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (item.favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (item.favorite) "Remove from favorites" else "Add to favorites",
                                tint = if (item.favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        if (onCopy != null || onShare != null || onMoveToFolder != null || onToggleArchive != null || onDelete != null) {
                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More actions",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    if (onCopy != null) {
                                        DropdownMenuItem(
                                            text = { Text(if (item.type == ItemType.IMAGE) "Copy Image" else "Copy") },
                                            leadingIcon = {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onCopy()
                                            }
                                        )
                                    }
                                    if (onShare != null) {
                                        DropdownMenuItem(
                                            text = { Text("Share") },
                                            leadingIcon = {
                                                Icon(Icons.Default.Share, contentDescription = null)
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onShare()
                                            }
                                        )
                                    }
                                    if (onMoveToFolder != null) {
                                        DropdownMenuItem(
                                            text = { Text("Move to Folder") },
                                            leadingIcon = {
                                                Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = null)
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onMoveToFolder()
                                            }
                                        )
                                    }
                                    if (onToggleArchive != null) {
                                        DropdownMenuItem(
                                            text = { Text(if (item.archived) "Unarchive" else "Archive") },
                                            leadingIcon = {
                                                Icon(
                                                    if (item.archived) Icons.Default.Unarchive else Icons.Default.Archive,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onToggleArchive()
                                            }
                                        )
                                    }
                                    if (onDelete != null) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Delete",
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onDelete()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.type == ItemType.IMAGE && !item.localFilePath.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(item.localFilePath))
                            .crossfade(true)
                            .build(),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else if (item.type == ItemType.TEXT && item.text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (item.type == ItemType.URL && item.url.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val infoText = when {
                        item.fileSize > 0 -> storageProvider.formatBytes(item.fileSize)
                        item.sourceApp.isNotBlank() -> item.sourceApp
                        else -> ""
                    }

                    if (infoText.isNotBlank()) {
                        Text(
                            text = infoText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun getTypeIcon(type: String) = when (type) {
    ItemType.TEXT -> Icons.AutoMirrored.Filled.Notes
    ItemType.URL -> Icons.Default.Link
    ItemType.IMAGE -> Icons.Default.Image
    ItemType.AUDIO -> Icons.Default.GraphicEq
    ItemType.VIDEO -> Icons.Default.Movie
    ItemType.PDF -> Icons.Default.PictureAsPdf
    ItemType.DOCUMENT -> Icons.Default.Description
    else -> Icons.AutoMirrored.Filled.InsertDriveFile
}

@Composable
fun getTypeColor(type: String): Color = when (type) {
    ItemType.TEXT -> Color(0xFF0F766E)
    ItemType.URL -> Color(0xFF0E7490)
    ItemType.IMAGE -> Color(0xFF15803D)
    ItemType.AUDIO -> Color(0xFFB45309)
    ItemType.VIDEO -> Color(0xFFBE185D)
    ItemType.PDF -> Color(0xFFB91C1C)
    ItemType.DOCUMENT -> Color(0xFF6D28D9)
    else -> Color(0xFF475569)
}
