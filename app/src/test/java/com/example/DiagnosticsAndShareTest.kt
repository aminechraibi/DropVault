package com.example

import com.example.diagnostics.AppLogger
import com.example.diagnostics.DiagnosticEntry
import com.example.diagnostics.LogLevel
import com.example.share.ShareHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiagnosticsAndShareTest {

    @Test
    fun redactSensitive_masksCredentialsAndEmails() {
        val raw = buildString {
            appendLine("Failed auth pin=482910 token=abc-123-xyz")
            appendLine("Authorization: Bearer eyJhbGciOiJIUzI1NiJ9")
            appendLine("Cookie: dropvault_token=secret99")
            appendLine("user=alice@example.com")
        }
        val clean = AppLogger.redactSensitive(raw)

        assertFalse(clean.contains("482910"))
        assertFalse(clean.contains("abc-123-xyz"))
        assertFalse(clean.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertFalse(clean.contains("secret99"))
        assertFalse(clean.contains("alice@example.com"))
        assertTrue(clean.contains("[REDACTED]"))
        assertTrue(clean.contains("[REDACTED_EMAIL]"))
    }

    @Test
    fun mergeEntry_deduplicatesRecurringErrorsAndTracksTimestamps() {
        val first = AppLogger.mergeEntry(
            existing = emptyList(),
            level = LogLevel.ERROR,
            tag = "LocalHttpServer",
            message = "Failed to serve item 1042",
            stackTrace = "java.io.IOException: broken pipe\n\tat com.example.server.LocalHttpServer.serve(LocalHttpServer.kt:89)",
            nowMs = 1_000L
        )
        val second = AppLogger.mergeEntry(
            existing = first,
            level = LogLevel.ERROR,
            tag = "LocalHttpServer",
            message = "Failed to serve item 2088",
            stackTrace = "java.io.IOException: broken pipe\n\tat com.example.server.LocalHttpServer.serve(LocalHttpServer.kt:89)",
            nowMs = 5_000L
        )

        assertEquals(1, second.size)
        assertEquals(2, second[0].count)
        assertEquals(1_000L, second[0].firstSeenMs)
        assertEquals(5_000L, second[0].lastSeenMs)
    }

    @Test
    fun mergeEntry_evictsOldestEntriesToStayWithinLimit() {
        var entries: List<DiagnosticEntry> = emptyList()
        val smallLimit = 1_024
        for (i in 1..20) {
            entries = AppLogger.mergeEntry(
                existing = entries,
                level = LogLevel.WARN,
                tag = "TestTag",
                message = "Event number $i " + "x".repeat(80),
                stackTrace = "",
                nowMs = i.toLong() * 1_000L,
                maxBytes = smallLimit
            )
        }
        val totalBytes = AppLogger.serializeEntries(entries).toByteArray(Charsets.UTF_8).size
        assertTrue("Expected <= $smallLimit bytes, got $totalBytes", totalBytes <= smallLimit)
        assertTrue(entries.isNotEmpty())
        assertTrue(entries.last().message.contains("Event number 20"))
        assertFalse(entries.any { it.message.contains("Event number 1 ") })
    }

    @Test
    fun resolveCommonMimeType_handlesSameCategoryAndMixedTypes() {
        assertEquals("application/pdf", ShareHelper.resolveCommonMimeType(listOf("application/pdf", "application/pdf")))
        assertEquals("image/*", ShareHelper.resolveCommonMimeType(listOf("image/png", "image/jpeg")))
        assertEquals("*/*", ShareHelper.resolveCommonMimeType(listOf("application/pdf", "image/jpeg")))
        assertEquals("*/*", ShareHelper.resolveCommonMimeType(emptyList()))
    }
}
