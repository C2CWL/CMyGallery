package com.dot.gallery.cloud.webdav

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class WebDavIndexPagesTest {
    @Test
    fun pagesShareOneWalkAndPageZeroRefreshes() = runBlocking {
        val cache = WebDavIndexPages<Int>()
        var scans = 0
        assertEquals(1, cache.scanForPage(0) { ++scans })
        assertEquals(1, cache.scanForPage(1) { ++scans })
        assertEquals(1, cache.scanForPage(2) { ++scans })
        assertEquals(2, cache.scanForPage(0) { ++scans })
        assertEquals(2, cache.scanForPage(1) { ++scans })
    }

    @Test
    fun sessionsCannotReadEachOthersWalks() = runBlocking {
        val before = WebDavIndexPages<String>()
        val after = WebDavIndexPages<String>()
        before.scanForPage(0) { "old connection" }
        assertEquals("new connection", after.scanForPage(1) { "new connection" })
    }

    @Test
    fun failedRefreshDiscardsPreviousSnapshot() = runBlocking {
        val cache = WebDavIndexPages<Int>()
        cache.scanForPage(0) { 1 }
        runCatching { cache.scanForPage(0) { error("refresh failed") } }
        assertEquals(2, cache.scanForPage(1) { 2 })
    }
}
