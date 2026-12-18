package com.dot.gallery.feature_node.presentation.util

import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaItem
import com.dot.gallery.feature_node.domain.model.MediaState

/**
 * MediaStore exposes the trash expiry, not the removal timestamp. For local items with the
 * system retention period, a later expiry means a more recent removal. Cloud items and
 * entries without an expiry come after known dates; capture time only breaks unknown ties.
 *
 * Keep this listing flat: capture-date groups can reorder entries in the mosaic grid and
 * hide duplicates that may have been removed at different times.
 */
internal fun <T : Media> mapTrashMediaToState(
    data: List<T>,
    error: String = "",
    cloudBackups: Map<Long, List<Media.UriMedia>> = emptyMap()
): MediaState<T> {
    val sorted = data.sortedWith(
        compareByDescending<T> { it.expiryTimestamp?.takeIf { time -> time > 0L } }
            .thenByDescending { if ((it.expiryTimestamp ?: 0L) <= 0L) it.definedTimestamp else 0L }
            .thenByDescending { it.id }
    )
    val tiles = sorted.map { MediaItem.MediaViewItem("media_${it.id}", it) }
    return MediaState(
        isLoading = false,
        error = error,
        media = sorted,
        pagerMedia = sorted.distinctBy { it.id },
        mappedMedia = tiles,
        mappedMediaWithMonthly = tiles,
        mappedMediaWithYearly = tiles,
        cloudBackups = cloudBackups
    )
}
