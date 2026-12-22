package com.example.diagnostics

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

enum class LogLevel(val label: String) {
    WARN("WARN"),
    ERROR("ERROR"),
    CRASH("CRASH")
}

data class DiagnosticEntry(
    val fingerprint: String,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val stackTrace: String,
    val count: Int,
    val firstSeenMs: Long,
    val lastSeenMs: Long
)

data class DiagnosticsSnapshot(
    val entries: List<DiagnosticEntry> = emptyList(),
    val totalBytes: Long = 0L,
    val maxBytes: Long = AppLogger.MAX_LOG_BYTES.toLong()
) {
    val totalOccurrences: Int get() = entries.sumOf { it.count }
    val crashCount: Int get() = entries.filter { it.level == LogLevel.CRASH }.sumOf { it.count }
    val errorCount: Int get() = entries.filter { it.level == LogLevel.ERROR }.sumOf { it.count }
    val warningCount: Int get() = entries.filter { it.level == LogLevel.WARN }.sumOf { it.count }
}

/**
 * Lightweight, local-only, asynchronous diagnostic logger for DropVault.
 *
 * - Strictly capped at 500 KB by automatically evicting the oldest entries.
 * - Records only warnings, errors, and crashes (plus app/device metadata on export).
 * - Deduplicates recurring issues with occurrence counters and first/last timestamps.
 * - Redacts PINs, session tokens, auth headers, cookies, passwords, and emails before saving.
 * - Stored in `noBackupFilesDir` so logs stay strictly local and excluded from cloud backups.
 */
object AppLogger {

    const val MAX_LOG_BYTES = 500 * 1024
    private const val MAX_MESSAGE_CHARS = 2_000
    private const val MAX_STACK_CHARS = 8_000
    private const val LOG_DIR_NAME = "diagnostics"
    private const val LOG_FILE_NAME = "dropvault_logs.json"

    @OptIn(ExperimentalCoroutinesApi::class)
    private val ioDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val lock = Any()
    private var logFile: File? = null
    private var appContext: Context? = null
    private var crashHandlerInstalled = false

    private val _snapshot = MutableStateFlow(DiagnosticsSnapshot())
    val snapshot: StateFlow<DiagnosticsSnapshot> = _snapshot.asStateFlow()

    // Patterns for scrubbing credentials or personal data before persistence
    private val SENSITIVE_PATTERNS = listOf(
        Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}") to "[REDACTED_EMAIL]",
        Regex("(?i)(authorization|x-auth-token|cookie|set-cookie)\\s*[:=]\\s*[^\\r\\n,;]+") to "$1: [REDACTED]",
        Regex("(?i)\\b(bearer)\\s+[A-Za-z0-9._\\-]+") to "$1 [REDACTED]",
        Regex("(?i)\\b(pin|passcode|password|passwd|secret|token|dropvault_token|inbox_token|api[_-]?key)(\"?\\s*[:=]\\s*\"?)([^\"\\s,&;}\\r\\n]+)") to "$1$2[REDACTED]"
    )

    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        val file = File(File(app.noBackupFilesDir, LOG_DIR_NAME), LOG_FILE_NAME)
        synchronized(lock) {
            logFile = file
        }
        scope.launch {
            refreshSnapshotInternal()
        }
    }

    fun installCrashHandler(context: Context) {
        init(context)
        if (crashHandlerInstalled) return
        crashHandlerInstalled = true
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val latch = CountDownLatch(1)
            scope.launch {
                try {
                    recordInternal(
                        level = LogLevel.CRASH,
                        tag = "UncaughtException",
                        message = "Thread '${thread.name}' crashed: ${throwable::class.java.simpleName}: ${throwable.message.orEmpty()}",
                        stackTrace = formatThrowable(throwable)
                    )
                } catch (_: Exception) {
                    // Never throw inside the crash handler
                } finally {
                    latch.countDown()
                }
            }
            try {
                latch.await(1500, TimeUnit.MILLISECONDS)
            } catch (_: InterruptedException) {
                // Ignore and continue delegating
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun warn(tag: String, message: String, throwable: Throwable? = null) {
        enqueue(LogLevel.WARN, tag, message, throwable)
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        enqueue(LogLevel.ERROR, tag, message, throwable)
    }

    fun crash(tag: String, message: String, throwable: Throwable? = null) {
        enqueue(LogLevel.CRASH, tag, message, throwable)
    }

    private fun enqueue(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        val file = synchronized(lock) { logFile } ?: return
        if (file.parentFile == null) return
        val stack = throwable?.let { formatThrowable(it) }.orEmpty()
        scope.launch {
            recordInternal(level, tag, message, stack)
        }
    }

    fun clearLogs(onComplete: (() -> Unit)? = null) {
        scope.launch {
            val file = synchronized(lock) { logFile }
            try {
                if (file != null && file.exists()) {
                    file.delete()
                }
            } catch (_: Exception) {
                // Best-effort clear
            }
            _snapshot.value = DiagnosticsSnapshot()
            onComplete?.invoke()
        }
    }

    fun refreshSnapshot() {
        scope.launch {
            refreshSnapshotInternal()
        }
    }

    fun buildReportText(): String {
        val snap = _snapshot.value
        val deviceHeader = buildDeviceHeader()
        val sb = StringBuilder()
        sb.appendLine("=== DropVault Diagnostic Report ===")
        sb.appendLine("Generated: ${formatIso(System.currentTimeMillis())}")
        sb.appendLine(deviceHeader)
        sb.appendLine(
            "Log Summary: ${snap.entries.size} unique entries, " +
                "${snap.totalOccurrences} total occurrences " +
                "(Crashes: ${snap.crashCount}, Errors: ${snap.errorCount}, Warnings: ${snap.warningCount})"
        )
        sb.appendLine("Storage Used: ${snap.totalBytes} / ${snap.maxBytes} bytes")
        sb.appendLine("Privacy: Credentials, PINs, tokens, headers, cookies, and emails are redacted.")
        sb.appendLine()

        if (snap.entries.isEmpty()) {
            sb.appendLine("No warnings, errors, or crashes recorded.")
            return sb.toString()
        }

        snap.entries.forEachIndexed { index, entry ->
            sb.appendLine("------------------------------------------------------------")
            sb.appendLine("#${index + 1} [${entry.level.label}] ${entry.tag} (count: ${entry.count})")
            sb.appendLine("First seen: ${formatIso(entry.firstSeenMs)}")
            sb.appendLine("Last seen:  ${formatIso(entry.lastSeenMs)}")
            sb.appendLine("Message:    ${entry.message}")
            if (entry.stackTrace.isNotBlank()) {
                sb.appendLine("Stack trace:")
                entry.stackTrace.lines().forEach { line ->
                    sb.appendLine("  $line")
                }
            }
            sb.appendLine()
        }
        return sb.toString()
    }

    private fun buildDeviceHeader(): String {
        val ctx = appContext
        val versionInfo = if (ctx != null) {
            try {
                val pm = ctx.packageManager
                val pkg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(ctx.packageName, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(ctx.packageName, 0)
                }
                val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pkg.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    pkg.versionCode.toLong()
                }
                "${ctx.packageName} v${pkg.versionName ?: "unknown"} (code $code)"
            } catch (_: Exception) {
                ctx.packageName
            }
        } else {
            "DropVault"
        }

        return buildString {
            appendLine("App: $versionInfo")
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL} | Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        }
    }

    private fun recordInternal(
        level: LogLevel,
        tag: String,
        message: String,
        stackTrace: String,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val file = synchronized(lock) { logFile } ?: return
        val existing = readEntriesFromFile(file)
        val updated = mergeEntry(
            existing = existing,
            level = level,
            tag = tag,
            message = message,
            stackTrace = stackTrace,
            nowMs = nowMs,
            maxBytes = MAX_LOG_BYTES
        )
        val payload = serializeEntries(updated).toByteArray(Charsets.UTF_8)
        writeAtomically(file, payload)
        _snapshot.value = DiagnosticsSnapshot(
            entries = updated.sortedByDescending { it.lastSeenMs },
            totalBytes = payload.size.toLong(),
            maxBytes = MAX_LOG_BYTES.toLong()
        )
    }

    private fun refreshSnapshotInternal() {
        val file = synchronized(lock) { logFile } ?: return
        val entries = readEntriesFromFile(file).sortedByDescending { it.lastSeenMs }
        val size = if (file.exists()) file.length() else 0L
        _snapshot.value = DiagnosticsSnapshot(
            entries = entries,
            totalBytes = size,
            maxBytes = MAX_LOG_BYTES.toLong()
        )
    }

    private fun readEntriesFromFile(file: File): List<DiagnosticEntry> {
        if (!file.exists()) return emptyList()
        return try {
            deserializeEntries(file.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeAtomically(file: File, bytes: ByteArray) {
        val parent = file.parentFile ?: return
        if (!parent.exists()) parent.mkdirs()
        val temp = File(parent, "${file.name}.tmp")
        temp.writeBytes(bytes)
        if (file.exists()) {
            file.delete()
        }
        if (!temp.renameTo(file)) {
            file.writeBytes(bytes)
            temp.delete()
        }
    }

    private fun formatThrowable(throwable: Throwable): String {
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        return sw.toString()
    }

    // Internal pure helpers exposed for unit testing

    internal fun redactSensitive(input: String): String {
        var result = input
        for ((regex, replacement) in SENSITIVE_PATTERNS) {
            result = regex.replace(result, replacement)
        }
        return result
    }

    internal fun computeFingerprint(
        level: LogLevel,
        tag: String,
        sanitizedMessage: String,
        sanitizedStack: String
    ): String {
        // Normalize volatile numbers/UUIDs/hex IDs so identical recurring errors deduplicate cleanly
        val normalizedMsg = sanitizedMessage
            .replace(Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"), "<uuid>")
            .replace(Regex("\\b\\d{3,}\\b"), "<num>")
            .trim()
        val topFrame = sanitizedStack
            .lineSequence()
            .firstOrNull { it.trimStart().startsWith("at com.example") || it.trimStart().startsWith("at ") }
            ?.trim()
            .orEmpty()
        return "${level.label}|$tag|$normalizedMsg|$topFrame"
    }

    internal fun mergeEntry(
        existing: List<DiagnosticEntry>,
        level: LogLevel,
        tag: String,
        message: String,
        stackTrace: String,
        nowMs: Long,
        maxBytes: Int = MAX_LOG_BYTES
    ): List<DiagnosticEntry> {
        val safeTag = redactSensitive(tag).take(64).ifBlank { "App" }
        val safeMsg = redactSensitive(message).take(MAX_MESSAGE_CHARS).ifBlank { "(no message)" }
        val safeStack = redactSensitive(stackTrace).take(MAX_STACK_CHARS)
        val fp = computeFingerprint(level, safeTag, safeMsg, safeStack)

        val mutable = existing.toMutableList()
        val idx = mutable.indexOfFirst { it.fingerprint == fp }
        if (idx >= 0) {
            val prev = mutable[idx]
            mutable[idx] = prev.copy(
                count = prev.count + 1,
                lastSeenMs = nowMs,
                message = safeMsg,
                stackTrace = if (safeStack.isNotBlank()) safeStack else prev.stackTrace
            )
        } else {
            mutable.add(
                DiagnosticEntry(
                    fingerprint = fp,
                    level = level,
                    tag = safeTag,
                    message = safeMsg,
                    stackTrace = safeStack,
                    count = 1,
                    firstSeenMs = nowMs,
                    lastSeenMs = nowMs
                )
            )
        }

        // Enforce strict total size limit by evicting oldest entries first
        mutable.sortBy { it.lastSeenMs }
        while (mutable.isNotEmpty() && serializeEntries(mutable).toByteArray(Charsets.UTF_8).size > maxBytes) {
            if (mutable.size == 1) {
                // Trim stack trace/message of the single remaining entry so it still fits
                val sole = mutable[0]
                if (sole.stackTrace.isNotEmpty()) {
                    mutable[0] = sole.copy(stackTrace = sole.stackTrace.take(sole.stackTrace.length / 2))
                } else {
                    mutable[0] = sole.copy(message = sole.message.take((sole.message.length / 2).coerceAtLeast(16)))
                }
                if (serializeEntries(mutable).toByteArray(Charsets.UTF_8).size > maxBytes && sole.message.length <= 16) {
                    mutable.clear()
                }
            } else {
                mutable.removeAt(0)
            }
        }
        return mutable
    }

    internal fun serializeEntries(entries: List<DiagnosticEntry>): String {
        val array = JSONArray()
        for (entry in entries) {
            array.put(
                JSONObject().apply {
                    put("fingerprint", entry.fingerprint)
                    put("level", entry.level.label)
                    put("tag", entry.tag)
                    put("message", entry.message)
                    put("stackTrace", entry.stackTrace)
                    put("count", entry.count)
                    put("firstSeenMs", entry.firstSeenMs)
                    put("lastSeenMs", entry.lastSeenMs)
                }
            )
        }
        return JSONObject().apply {
            put("schemaVersion", 1)
            put("entries", array)
        }.toString()
    }

    internal fun deserializeEntries(rawJson: String): List<DiagnosticEntry> {
        if (rawJson.isBlank()) return emptyList()
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("entries") ?: return emptyList()
        val out = ArrayList<DiagnosticEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val level = when (obj.optString("level")) {
                "CRASH" -> LogLevel.CRASH
                "WARN" -> LogLevel.WARN
                else -> LogLevel.ERROR
            }
            val fp = obj.optString("fingerprint")
            if (fp.isBlank()) continue
            out.add(
                DiagnosticEntry(
                    fingerprint = fp,
                    level = level,
                    tag = obj.optString("tag", "App"),
                    message = obj.optString("message", ""),
                    stackTrace = obj.optString("stackTrace", ""),
                    count = obj.optInt("count", 1).coerceAtLeast(1),
                    firstSeenMs = obj.optLong("firstSeenMs", 0L),
                    lastSeenMs = obj.optLong("lastSeenMs", 0L)
                )
            )
        }
        return out
    }

    internal fun formatIso(timeMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(timeMs))
    }
}
