package com.dot.gallery.feature_node.presentation.util

import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrashMediaStateTest {
    @Test
    fun mostRecentlyRemovedItemsLeadInGridMosaicAndViewerRegardlessOfCaptureDate() {
        val sameCaptureDay = 1700000000L
        val oldestRemoval = item(id = 1, captured = sameCaptureDay, expiry = 50L)
        val middleRemoval = item(id = 2, captured = 1800000000L, expiry = 60L)
        val newestRemoval = item(id = 3, captured = sameCaptureDay, expiry = 70L)
        val state = mapTrashMediaToState(listOf(oldestRemoval, middleRemoval, newestRemoval))
        val expected = listOf(3L, 2L, 1L)
        assertEquals(expected, state.media.map { it.id })
        assertEquals(expected, state.pagerMedia.map { it.id })
        for (tiles in listOf(state.mappedMedia, state.mappedMediaWithMonthly, state.mappedMediaWithYearly)) {
            assertEquals(expected.map { "media_$it" }, tiles.map { it.key })
            assertTrue(tiles.all { it is MediaItem.MediaViewItem })
        }
        assertTrue(state.headers.isEmpty())
    }

    @Test
    fun unknownOrUnsetDatesFollowKnownDatesAndTiesAreStable() {
        val result = mapTrashMediaToState(listOf(
            item(id = 3, captured = 987654L, expiry = null),
            item(id = 1, captured = 200L, expiry = 60L),
            item(id = 4, captured = 987655L, expiry = 0L),
            item(id = 2, captured = 100L, expiry = 60L)
        ))
        assertEquals(listOf(2L, 1L, 4L, 3L), result.media.map { it.id })
    }

    private fun item(id: Long, captured: Long, expiry: Long?) = Media.EncryptedMedia(
        id = id, label = "$id.jpg", bytes = byteArrayOf(), path = "", relativePath = "",
        albumID = 0L, albumLabel = "", timestamp = captured, expiryTimestamp = expiry,
        takenTimestamp = captured * 1000L, fullDate = "", mimeType = "image/jpeg",
        favorite = 0, trashed = 1, size = 0L
    )
}
