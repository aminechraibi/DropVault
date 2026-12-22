package com.example.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.database.InboxItem
import com.example.data.database.ItemType
import com.example.diagnostics.AppLogger
import java.io.File

/**
 * Shared utility for sending single or multiple DropVault items (documents, media,
 * notes, and links) to external apps such as WhatsApp, Telegram, Gmail, and Drive.
 */
object ShareHelper {

    fun shareItem(context: Context, item: InboxItem) {
        val file = item.localFilePath?.takeIf { it.isNotBlank() }?.let { File(it) }
        if (file != null) {
            if (!file.exists()) {
                AppLogger.warn("ShareHelper", "Attempted to share missing file for item ${item.id}")
                Toast.makeText(context, "File is unavailable on disk", Toast.LENGTH_SHORT).show()
                return
            }
            try {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val mime = item.mimeType.ifBlank { "*/*" }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = mime
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                    clipData = ClipData.newRawUri(item.originalFileName ?: item.title, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                launchChooser(context, intent, "Share ${item.title}")
            } catch (e: Exception) {
                AppLogger.error("ShareHelper", "Failed to share file item ${item.id}", e)
                Toast.makeText(context, "Unable to share this file", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val textPayload = when (item.type) {
            ItemType.URL -> item.url
            else -> item.text.ifBlank { item.title }
        }
        if (textPayload.isBlank()) {
            Toast.makeText(context, "Nothing to share", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, textPayload)
        }
        launchChooser(context, intent, "Share ${item.title}")
    }

    fun shareItemsBulk(context: Context, items: List<InboxItem>) {
        if (items.isEmpty()) return
        if (items.size == 1) {
            shareItem(context, items.first())
            return
        }

        val uris = ArrayList<Uri>()
        val mimeTypes = ArrayList<String>()
        val textParts = ArrayList<String>()
        var missingFiles = 0

        for (item in items) {
            val filePath = item.localFilePath
            if (!filePath.isNullOrBlank()) {
                val file = File(filePath)
                if (file.exists()) {
                    try {
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        uris.add(uri)
                        mimeTypes.add(item.mimeType.ifBlank { "*/*" })
                    } catch (e: Exception) {
                        AppLogger.error("ShareHelper", "Bulk share skipped item ${item.id}", e)
                        missingFiles++
                    }
                } else {
                    missingFiles++
                }
            } else {
                val content = if (item.type == ItemType.URL) item.url else item.text
                if (content.isNotBlank()) {
                    textParts.add(
                        if (item.title.isNotBlank() && item.title != content) {
                            "${item.title}\n$content"
                        } else {
                            content
                        }
                    )
                }
            }
        }

        if (missingFiles > 0) {
            AppLogger.warn("ShareHelper", "Bulk share skipped $missingFiles missing/unreadable file(s)")
            Toast.makeText(context, "Skipped $missingFiles unavailable file(s)", Toast.LENGTH_SHORT).show()
        }

        if (uris.isEmpty()) {
            if (textParts.isEmpty()) {
                Toast.makeText(context, "No shareable content selected", Toast.LENGTH_SHORT).show()
                return
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textParts.joinToString("\n\n"))
            }
            launchChooser(context, intent, "Share ${items.size} items")
            return
        }

        val commonMime = resolveCommonMimeType(mimeTypes)
        val clip = ClipData.newRawUri("Shared files", uris.first()).apply {
            for (i in 1 until uris.size) {
                addItem(ClipData.Item(uris[i]))
            }
        }

        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = commonMime
                putExtra(Intent.EXTRA_STREAM, uris.first())
                if (textParts.isNotEmpty()) {
                    putExtra(Intent.EXTRA_TEXT, textParts.joinToString("\n\n"))
                }
                clipData = clip
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = commonMime
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                if (textParts.isNotEmpty()) {
                    putExtra(Intent.EXTRA_TEXT, textParts.joinToString("\n\n"))
                }
                clipData = clip
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        launchChooser(context, intent, "Share ${uris.size} file(s)")
    }

    fun sharePlainText(context: Context, title: String, text: String) {
        if (text.isBlank()) return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        launchChooser(context, intent, title)
    }

    internal fun resolveCommonMimeType(mimeTypes: List<String>): String {
        if (mimeTypes.isEmpty()) return "*/*"
        val cleaned = mimeTypes.map { it.lowercase().trim().ifBlank { "*/*" } }.toSet()
        if (cleaned.size == 1) return cleaned.first()
        val topLevels = cleaned.map { it.substringBefore('/') }.toSet()
        return if (topLevels.size == 1 && topLevels.first() != "*") {
            "${topLevels.first()}/*"
        } else {
            "*/*"
        }
    }

    private fun launchChooser(context: Context, intent: Intent, chooserTitle: String) {
        try {
            val chooser = Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No app available to handle sharing", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            AppLogger.error("ShareHelper", "Failed to launch share chooser", e)
            Toast.makeText(context, "Unable to open share sheet", Toast.LENGTH_SHORT).show()
        }
    }
}
