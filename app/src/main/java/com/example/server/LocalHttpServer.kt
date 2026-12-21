package com.example.server

import android.content.Context
import com.example.data.database.InboxItem
import com.example.data.domain.InboxRepository
import com.example.device.DeviceInfoProvider
import com.example.device.StorageInfoProvider
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class LocalHttpServer(
    port: Int,
    private val context: Context,
    private val repository: InboxRepository,
    @Volatile private var activePin: String
) : NanoHTTPD(port) {

    private val sessionTokens = ConcurrentHashMap.newKeySet<String>()
    private val deviceInfoProvider = DeviceInfoProvider(context)
    private val storageInfoProvider = StorageInfoProvider(context)

    fun updatePin(newPin: String) {
        activePin = newPin
        sessionTokens.clear()
    }

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        val method = session.method

        if (method == Method.OPTIONS) {
            return newFixedLengthResponse(Response.Status.NO_CONTENT, "text/plain", "").apply {
                addHeader("Access-Control-Allow-Origin", "*")
                addHeader("Access-Control-Allow-Headers", "Content-Type, X-Auth-Token")
                addHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS")
            }
        }

        if (uri == "/" || uri == "/index.html") {
            return newFixedLengthResponse(Response.Status.OK, "text/html; charset=utf-8", WebAssets.INDEX_HTML)
        }

        if (uri == "/api/login" && method == Method.POST) {
            val body = parseJsonBody(session)
            val pin = body.optString("pin").trim()
            return if (pin.isNotEmpty() && pin == activePin) {
                val token = UUID.randomUUID().toString()
                sessionTokens.add(token)
                jsonResponse(JSONObject().put("status", "ok").put("token", token)).apply {
                    addHeader("Set-Cookie", "$AUTH_COOKIE_NAME=$token; Path=/; HttpOnly; SameSite=Strict")
                }
            } else {
                jsonResponse(
                    JSONObject().put("status", "error").put("message", "Invalid PIN"),
                    Response.Status.UNAUTHORIZED
                )
            }
        }

        // Authenticate API requests via header, query parameter, or HttpOnly cookie
        val token = resolveAuthToken(session)
        if (token == null || !sessionTokens.contains(token)) {
            return jsonResponse(
                JSONObject().put("error", "Unauthorized"),
                Response.Status.UNAUTHORIZED
            )
        }

        if (uri == "/api/logout" && method == Method.POST) {
            sessionTokens.remove(token)
            return jsonResponse(JSONObject().put("status", "ok")).apply {
                addHeader("Set-Cookie", "$AUTH_COOKIE_NAME=; Path=/; Max-Age=0; HttpOnly; SameSite=Strict")
            }
        }

        return try {
            when {
                uri == "/api/status" -> jsonResponse(JSONObject().put("status", "running"))
                uri == "/api/device" -> handleDevice()
                uri == "/api/storage" -> handleStorage()
                uri == "/api/items" && method == Method.GET -> handleGetItems(session)
                uri.startsWith("/api/files/") && method == Method.GET -> handleServeFile(session, uri)
                uri == "/api/items/text" && method == Method.POST -> handleCreateText(session)
                uri == "/api/items/url" && method == Method.POST -> handleCreateUrl(session)
                uri == "/api/upload" && method == Method.POST -> handleUpload(session)
                uri.startsWith("/api/items/") && method == Method.DELETE -> handleDeleteItem(uri)
                else -> jsonResponse(JSONObject().put("error", "Not Found"), Response.Status.NOT_FOUND)
            }
        } catch (e: Exception) {
            jsonResponse(
                JSONObject().put("error", e.message ?: "Server error"),
                Response.Status.INTERNAL_ERROR
            )
        }
    }

    private fun resolveAuthToken(session: IHTTPSession): String? {
        val headerToken = session.headers["x-auth-token"]?.takeIf { it.isNotBlank() }
        if (headerToken != null) return headerToken

        val queryToken = getQueryParam(session, "token")?.takeIf { it.isNotBlank() }
        if (queryToken != null) return queryToken

        val cookieToken = session.cookies?.read(AUTH_COOKIE_NAME)?.takeIf { it.isNotBlank() }
        if (cookieToken != null) return cookieToken

        return null
    }

    private fun handleDevice(): Response {
        val d = deviceInfoProvider.getDeviceDetails()
        val json = JSONObject()
            .put("manufacturer", d.manufacturer)
            .put("model", d.model)
            .put("androidVersion", d.androidVersion)
            .put("batteryPercent", d.batteryPercent)
            .put("isCharging", d.isCharging)
            .put("ipAddress", d.ipAddress)
        return jsonResponse(json)
    }

    private fun handleStorage(): Response {
        val s = storageInfoProvider.getSystemStorageStats()
        val totalInboxSize = runBlocking { repository.getTotalInboxSize().first() ?: 0L }
        val json = JSONObject()
            .put("totalBytes", s.totalBytes)
            .put("usedBytes", s.usedBytes)
            .put("freeBytes", s.freeBytes)
            .put("inboxSize", totalInboxSize)
        return jsonResponse(json)
    }

    private fun handleGetItems(session: IHTTPSession): Response {
        val query = getQueryParam(session, "q") ?: ""
        val typeFilter = getQueryParam(session, "type")?.takeIf { it.isNotBlank() }

        val items = runBlocking {
            if (query.isNotBlank() || typeFilter != null) {
                repository.searchItems(query, typeFilter).first()
            } else {
                repository.getAllItems().first()
            }
        }

        val jsonArray = JSONArray()
        items.forEach { item ->
            jsonArray.put(itemToJson(item))
        }
        return jsonResponse(jsonArray)
    }

    private fun handleServeFile(session: IHTTPSession, uri: String): Response {
        val idStr = uri.removePrefix("/api/files/").split("?")[0]
        val id = idStr.toLongOrNull()
            ?: return jsonResponse(JSONObject().put("error", "Invalid ID"), Response.Status.BAD_REQUEST)

        val item = runBlocking { repository.getItemById(id) }
        val filePath = item?.localFilePath
            ?: return jsonResponse(JSONObject().put("error", "File not found"), Response.Status.NOT_FOUND)

        val file = File(filePath)
        if (!file.exists()) {
            return jsonResponse(JSONObject().put("error", "Physical file missing"), Response.Status.NOT_FOUND)
        }

        val mimeType = item.mimeType.ifBlank { "application/octet-stream" }
        val isDownload = getQueryParam(session, "download") == "true"

        val rangeHeader = session.headers["range"]
        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            return serveRangeFile(file, mimeType, rangeHeader)
        }

        val response = newFixedLengthResponse(Response.Status.OK, mimeType, FileInputStream(file), file.length())
        response.addHeader("Accept-Ranges", "bytes")
        response.addHeader("Cache-Control", "no-store")
        if (isDownload) {
            val safeName = (item.originalFileName ?: file.name)
                .replace(Regex("[\"\\r\\n]"), "_")
                .ifBlank { "download" }
            response.addHeader("Content-Disposition", "attachment; filename=\"$safeName\"")
        }
        return response
    }

    private fun serveRangeFile(file: File, mimeType: String, rangeHeader: String): Response {
        val fileLength = file.length()
        if (fileLength <= 0L) {
            return newFixedLengthResponse(Response.Status.RANGE_NOT_SATISFIABLE, "text/plain", "")
        }

        var start = 0L
        var end = fileLength - 1
        val range = rangeHeader.removePrefix("bytes=").split("-")
        try {
            if (range[0].isNotEmpty()) start = range[0].toLong()
            if (range.size > 1 && range[1].isNotEmpty()) end = range[1].toLong()
        } catch (_: Exception) {
            return newFixedLengthResponse(Response.Status.RANGE_NOT_SATISFIABLE, "text/plain", "")
        }

        if (end >= fileLength) end = fileLength - 1
        if (start < 0 || start > end) {
            return newFixedLengthResponse(Response.Status.RANGE_NOT_SATISFIABLE, "text/plain", "").apply {
                addHeader("Content-Range", "bytes */$fileLength")
            }
        }

        val contentLength = end - start + 1
        val fis = FileInputStream(file)
        if (start > 0) {
            var remaining = start
            while (remaining > 0) {
                val skipped = fis.skip(remaining)
                if (skipped <= 0) break
                remaining -= skipped
            }
        }

        return newFixedLengthResponse(Response.Status.PARTIAL_CONTENT, mimeType, fis, contentLength).apply {
            addHeader("Content-Range", "bytes $start-$end/$fileLength")
            addHeader("Content-Length", contentLength.toString())
            addHeader("Accept-Ranges", "bytes")
        }
    }

    private fun handleCreateText(session: IHTTPSession): Response {
        val body = parseJsonBody(session)
        val text = body.optString("text")
        if (text.isBlank()) {
            return jsonResponse(JSONObject().put("error", "Empty text"), Response.Status.BAD_REQUEST)
        }

        val item = runBlocking { repository.saveTextOrUrl(text, sourceApp = "Web Access") }
        return jsonResponse(itemToJson(item))
    }

    private fun handleCreateUrl(session: IHTTPSession): Response {
        val body = parseJsonBody(session)
        val url = body.optString("url").trim()
        if (url.isBlank() || !(url.startsWith("http://") || url.startsWith("https://"))) {
            return jsonResponse(JSONObject().put("error", "Enter a valid http:// or https:// URL"), Response.Status.BAD_REQUEST)
        }

        val item = runBlocking { repository.saveTextOrUrl(url, sourceApp = "Web Access") }
        return jsonResponse(itemToJson(item))
    }

    private fun handleUpload(session: IHTTPSession): Response {
        val filesMap = HashMap<String, String>()
        session.parseBody(filesMap)

        var uploadedCount = 0
        for ((key, tempFilePath) in filesMap) {
            if (key.startsWith("file") || key == "content") {
                val tempFile = File(tempFilePath)
                if (tempFile.exists()) {
                    val originalName = session.parameters[key]?.firstOrNull() ?: tempFile.name
                    val mimeType = session.headers["content-type"] ?: "application/octet-stream"

                    runBlocking {
                        FileInputStream(tempFile).use { inputStream ->
                            repository.saveInputStream(inputStream, originalName, mimeType, sourceApp = "Web Upload")
                        }
                    }
                    uploadedCount++
                }
            }
        }
        return jsonResponse(JSONObject().put("status", "ok").put("count", uploadedCount))
    }

    private fun handleDeleteItem(uri: String): Response {
        val idStr = uri.removePrefix("/api/items/").split("?")[0]
        val id = idStr.toLongOrNull()
            ?: return jsonResponse(JSONObject().put("error", "Invalid ID"), Response.Status.BAD_REQUEST)

        runBlocking {
            val item = repository.getItemById(id)
            if (item != null) {
                repository.deleteItem(item)
            }
        }
        return jsonResponse(JSONObject().put("status", "deleted"))
    }

    private fun parseJsonBody(session: IHTTPSession): JSONObject {
        val map = HashMap<String, String>()
        session.parseBody(map)
        val postData = map["postData"] ?: ""
        return try {
            JSONObject(postData)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun getQueryParam(session: IHTTPSession, name: String): String? {
        return session.parameters[name]?.firstOrNull()
    }

    private fun itemToJson(item: InboxItem): JSONObject {
        return JSONObject()
            .put("id", item.id)
            .put("type", item.type)
            .put("title", item.title)
            .put("text", item.text)
            .put("url", item.url)
            .put("hasFile", !item.localFilePath.isNullOrEmpty())
            .put("mimeType", item.mimeType)
            .put("originalFileName", item.originalFileName ?: JSONObject.NULL)
            .put("fileSize", item.fileSize)
            .put("createdAt", item.createdAt)
            .put("favorite", item.favorite)
            .put("archived", item.archived)
    }

    private fun jsonResponse(data: Any, status: Response.IStatus = Response.Status.OK): Response {
        return newFixedLengthResponse(status, "application/json; charset=utf-8", data.toString()).apply {
            addHeader("Access-Control-Allow-Origin", "*")
            addHeader("Cache-Control", "no-store")
        }
    }

    companion object {
        private const val AUTH_COOKIE_NAME = "dropvault_token"
    }
}
