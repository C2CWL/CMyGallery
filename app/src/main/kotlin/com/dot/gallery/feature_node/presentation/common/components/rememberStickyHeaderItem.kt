package com.dot.gallery.feature_node.presentation.common.components

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaState
import com.dot.gallery.feature_node.domain.model.isHeaderKey
import com.dot.gallery.feature_node.domain.model.isSmallHeaderKey

@Composable
fun <T : Media> rememberStickyHeaderItem(
    gridState: LazyGridState,
    mediaState: State<MediaState<T>>
): State<String?> {
    val stringToday = stringResource(id = R.string.header_today)
    val stringYesterday = stringResource(id = R.string.header_yesterday)

    val label = rememberSaveable { mutableStateOf<String?>(null) }
    val headers = mediaState.value.headers
    LaunchedEffect(gridState, headers, stringToday, stringYesterday) {
        val indices = headers.indices.associateBy { headers[it].key }
        // Only resolve and format when the effective date changes, not on pixel offsets.
        snapshotFlow {
            val visible = gridState.layoutInfo.visibleItemsInfo
            val key = visible.firstOrNull { it.key.isSmallHeaderKey }?.key as? String ?: return@snapshotFlow null
            val index = indices[key] ?: return@snapshotFlow null
            if (visible.first().key.isHeaderKey) index else (index - 1).coerceAtLeast(0)
        }.collect { index ->
            // Keep the last label while a long group fills the viewport.
            if (index != null) {
                val item = headers[index]
                label.value = listOfNotNull(
                    item.text.replace("Today", stringToday).replace("Yesterday", stringYesterday),
                    item.fullDateText,
                ).joinToString("  ")
            }
        }
    }
    return label
}
