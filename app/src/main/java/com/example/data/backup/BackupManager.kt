package com.example.data.backup

import com.example.data.database.InboxDao
import com.example.data.database.InboxFolder
import com.example.data.database.InboxItem
import com.example.data.database.InboxTag
import com.example.data.database.ItemType
import com.example.data.preferences.SettingsRepository
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class BackupRestoreSummary(
    val foldersImported: Int,
    val tagsImported: Int,
    val itemsImported: Int,
    val itemsSkipped: Int
)

class BackupManager(
    private val inboxDao: InboxDao,
    private val settingsRepository: SettingsRepository
) {

    companion object {
        const val SCHEMA_VERSION = 1
        private const val MAX_ITEMS = 10_000
        private const val MAX_FOLDERS = 500
        private const val MAX_TAGS = 1_000
        private const val MAX_TEXT_LENGTH = 200_000
        private val VALID_TYPES = setOf(
            ItemType.TEXT,
            ItemType.URL,
            ItemType.IMAGE,
            ItemType.PDF,
            ItemType.AUDIO,
            ItemType.VIDEO,
            ItemType.DOCUMENT,
            ItemType.FILE
        )
        private val VALID_THEMES = setOf("light", "dark", "system")
        private val VALID_DUPLICATE_MODES = setOf("skip", "keep_both")
    }

    /**
     * Exports non-sensitive app metadata, folders, tags, text/URL items, file metadata,
     * and safe user preferences to JSON. Deliberately excludes server PIN and any credentials.
     */
    suspend fun exportToJson(): String {
        val folders = inboxDao.getAllFoldersSnapshot()
        val tags = inboxDao.getAllTagsSnapshot()
        val items = inboxDao.getAllItemsSnapshot()
        val folderNameById = folders.associate { it.id to it.name }

        val root = JSONObject().apply {
            put("app", "DropVault")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAt", System.currentTimeMillis())

            put("preferences", JSONObject().apply {
                put("appTheme", settingsRepository.appTheme.first())
                put("duplicateBehavior", settingsRepository.duplicateBehavior.first())
                put("quickSaveEnabled", settingsRepository.quickSaveEnabled.first())
                put("serverPort", settingsRepository.serverPort.first())
                put("dynamicColor", settingsRepository.dynamicColor.first())
                // serverPin is intentionally excluded from backups
            })

            put("folders", JSONArray().apply {
                folders.forEach { folder ->
                    put(JSONObject().apply {
                        put("name", folder.name)
                        put("icon", folder.icon)
                        put("createdAt", folder.createdAt)
                    })
                }
            })

            put("tags", JSONArray().apply {
                tags.forEach { tag ->
                    put(tag.name)
                }
            })

            put("items", JSONArray().apply {
                items.forEach { item ->
                    put(JSONObject().apply {
                        put("type", item.type)
                        put("title", item.title)
                        put("text", item.text)
                        put("url", item.url)
                        put("mimeType", item.mimeType)
                        put("originalFileName", item.originalFileName ?: JSONObject.NULL)
                        put("fileSize", item.fileSize)
                        put("createdAt", item.createdAt)
                        put("updatedAt", item.updatedAt)
                        put("sourceApp", item.sourceApp)
                        put("folderName", item.folderId?.let { folderNameById[it] } ?: JSONObject.NULL)
                        put("favorite", item.favorite)
                        put("archived", item.archived)
                        put("checksum", item.checksum ?: JSONObject.NULL)
                        put("tags", item.tags)
                    })
                }
            })
        }

        return root.toString(2)
    }

    /**
     * Strictly validates and imports a JSON backup created by [exportToJson].
     * Never writes arbitrary file paths from untrusted JSON and ignores any credentials.
     */
    suspend fun importFromJson(rawJson: String): Result<BackupRestoreSummary> = runCatching {
        require(rawJson.isNotBlank()) { "Backup file is empty." }
        require(rawJson.length <= 20_000_000) { "Backup file exceeds maximum supported size (20 MB)." }

        val root = JSONObject(rawJson)
        val schemaVersion = root.optInt("schemaVersion", -1)
        require(schemaVersion == SCHEMA_VERSION) {
            "Unsupported backup schema version: $schemaVersion"
        }

        // Import safe preferences
        root.optJSONObject("preferences")?.let { prefs ->
            prefs.optString("appTheme", "").takeIf { it in VALID_THEMES }?.let {
                settingsRepository.setAppTheme(it)
            }
            prefs.optString("duplicateBehavior", "").takeIf { it in VALID_DUPLICATE_MODES }?.let {
                settingsRepository.setDuplicateBehavior(it)
            }
            if (prefs.has("quickSaveEnabled")) {
                settingsRepository.setQuickSaveEnabled(prefs.optBoolean("quickSaveEnabled", true))
            }
            if (prefs.has("dynamicColor")) {
                settingsRepository.setDynamicColor(prefs.optBoolean("dynamicColor", false))
            }
            val port = prefs.optInt("serverPort", -1)
            if (port in 1024..65535) {
                settingsRepository.setServerPort(port)
            }
        }

        // Import folders
        val existingFolders = inboxDao.getAllFoldersSnapshot().associateBy { it.name.lowercase() }.toMutableMap()
        var foldersImported = 0
        root.optJSONArray("folders")?.let { arr ->
            val count = minOf(arr.length(), MAX_FOLDERS)
            for (i in 0 until count) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").trim().take(100)
                if (name.isEmpty()) continue
                if (!existingFolders.containsKey(name.lowercase())) {
                    val folder = InboxFolder(
                        name = name,
                        icon = obj.optString("icon", "folder").take(32).ifBlank { "folder" },
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()).coerceAtLeast(0L)
                    )
                    val id = inboxDao.insertFolder(folder)
                    existingFolders[name.lowercase()] = folder.copy(id = id)
                    foldersImported++
                }
            }
        }

        // Import tags
        val existingTags = inboxDao.getAllTagsSnapshot().map { it.name.lowercase() }.toMutableSet()
        var tagsImported = 0
        root.optJSONArray("tags")?.let { arr ->
            val count = minOf(arr.length(), MAX_TAGS)
            for (i in 0 until count) {
                val tagName = arr.optString(i, "").trim().take(64)
                if (tagName.isNotEmpty() && existingTags.add(tagName.lowercase())) {
                    inboxDao.insertTag(InboxTag(name = tagName))
                    tagsImported++
                }
            }
        }

        // Import items (text/URL items directly; skip raw binary file paths for security)
        var itemsImported = 0
        var itemsSkipped = 0
        root.optJSONArray("items")?.let { arr ->
            val count = minOf(arr.length(), MAX_ITEMS)
            for (i in 0 until count) {
                val obj = arr.optJSONObject(i)
                if (obj == null) {
                    itemsSkipped++
                    continue
                }
                val type = obj.optString("type", ItemType.TEXT)
                if (type !in VALID_TYPES) {
                    itemsSkipped++
                    continue
                }
                val title = obj.optString("title", "").trim().take(200)
                if (title.isEmpty()) {
                    itemsSkipped++
                    continue
                }
                val text = obj.optString("text", "").take(MAX_TEXT_LENGTH)
                val url = obj.optString("url", "").take(4_096)
                val isSafeUrl = url.isEmpty() || url.startsWith("http://") || url.startsWith("https://")
                if (!isSafeUrl) {
                    itemsSkipped++
                    continue
                }
                val checksum = obj.optString("checksum", "").takeIf { !obj.isNull("checksum") && it.isNotBlank() }
                if (checksum != null && inboxDao.findByChecksum(checksum) != null) {
                    itemsSkipped++
                    continue
                }
                val folderName = obj.optString("folderName", "").takeIf { !obj.isNull("folderName") && it.isNotBlank() }
                val folderId = folderName?.let { existingFolders[it.lowercase()]?.id }

                val item = InboxItem(
                    type = type,
                    title = title,
                    text = text,
                    url = url,
                    localFilePath = null, // Never trust arbitrary paths from imported JSON
                    mimeType = obj.optString("mimeType", "text/plain").take(120).ifBlank { "text/plain" },
                    originalFileName = obj.optString("originalFileName", "").takeIf { !obj.isNull("originalFileName") && it.isNotBlank() }?.take(255),
                    fileSize = obj.optLong("fileSize", 0L).coerceAtLeast(0L),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()).coerceAtLeast(0L),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()).coerceAtLeast(0L),
                    sourceApp = obj.optString("sourceApp", "Backup Restore").take(100),
                    folderId = folderId,
                    favorite = obj.optBoolean("favorite", false),
                    archived = obj.optBoolean("archived", false),
                    checksum = checksum,
                    tags = obj.optString("tags", "").take(500)
                )
                inboxDao.insertItem(item)
                itemsImported++
            }
        }

        BackupRestoreSummary(
            foldersImported = foldersImported,
            tagsImported = tagsImported,
            itemsImported = itemsImported,
            itemsSkipped = itemsSkipped
        )
    }
}
