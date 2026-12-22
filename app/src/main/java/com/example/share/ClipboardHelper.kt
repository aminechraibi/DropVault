package com.example.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.database.InboxItem
import com.example.data.database.ItemType
import com.example.diagnostics.AppLogger
import java.io.File

/**
 * Copies notes, URLs, and images from DropVault to the Android system clipboard.
 */
object ClipboardHelper {

    fun canCopyItem(item: InboxItem): Boolean = when (item.type) {
        ItemType.TEXT -> item.text.isNotBlank() || item.title.isNotBlank()
        ItemType.URL -> item.url.isNotBlank() || item.title.isNotBlank()
        ItemType.IMAGE -> !item.localFilePath.isNullOrBlank()
        else -> false
    }

    fun copyItem(context: Context, item: InboxItem): Boolean {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: run {
                Toast.makeText(context, "Clipboard unavailable", Toast.LENGTH_SHORT).show()
                return false
            }

        return when (item.type) {
            ItemType.IMAGE -> {
                val path = item.localFilePath
                val file = path?.takeIf { it.isNotBlank() }?.let { File(it) }
                if (file == null || !file.exists()) {
                    AppLogger.warn("ClipboardHelper", "Attempted to copy missing image for item ${item.id}")
                    Toast.makeText(context, "Image file unavailable", Toast.LENGTH_SHORT).show()
                    false
                } else {
                    try {
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        val clip = ClipData.newUri(context.contentResolver, item.title.ifBlank { "Image" }, uri)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Image copied to clipboard", Toast.LENGTH_SHORT).show()
                        true
                    } catch (e: Exception) {
                        AppLogger.error("ClipboardHelper", "Failed to copy image item ${item.id}", e)
                        Toast.makeText(context, "Unable to copy image", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
            }
            ItemType.URL -> {
                val text = item.url.ifBlank { item.title }
                clipboard.setPrimaryClip(ClipData.newPlainText(item.title.ifBlank { "Link" }, text))
                Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
                true
            }
            ItemType.TEXT -> {
                val text = item.text.ifBlank { item.title }
                clipboard.setPrimaryClip(ClipData.newPlainText(item.title.ifBlank { "Note" }, text))
                Toast.makeText(context, "Text copied to clipboard", Toast.LENGTH_SHORT).show()
                true
            }
            else -> false
        }
    }
}
