package com.dot.gallery.feature_node.presentation.edit.components.filters

import androidx.compose.ui.res.stringResource
import com.dot.gallery.R
import android.graphics.Bitmap
import androidx.core.graphics.scale
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.dot.gallery.feature_node.domain.model.editor.Adjustment
import com.dot.gallery.feature_node.domain.model.editor.ImageFilter
import com.dot.gallery.feature_node.presentation.edit.adjustments.filters.ImageFilterTypes
import com.dot.gallery.feature_node.presentation.edit.components.core.HorizontalScrubber
import com.dot.gallery.feature_node.presentation.edit.components.core.SupportiveLazyLayout
import com.dot.gallery.feature_node.presentation.util.safeSystemGesturesPadding

@Composable
fun WindowInsets.Companion.horizontalSystemGesturesPadding(): PaddingValues {
    val padding = WindowInsets.systemGestures.asPaddingValues()
    val layoutDirection = LocalLayoutDirection.current
    return remember(padding, layoutDirection) {
        PaddingValues(
            start = padding.calculateStartPadding(layoutDirection),
            end = padding.calculateEndPadding(layoutDirection)
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun FiltersSelector(
    modifier: Modifier = Modifier,
    bitmap: Bitmap,
    isSupportingPanel: Boolean,
    appliedAdjustments: List<Adjustment> = emptyList(),
    activeFilterName: String? = null,
    onClick: (ImageFilter) -> Unit = {},
    filterIntensity: Float = 1f,
    onFilterIntensityChange: (Float) -> Unit = {},
) {
    // Pre-compute a small thumbnail for filter previews to avoid lag
    val thumbnailBitmap = remember(bitmap) {
        val maxSize = 200
        val scale = minOf(maxSize.toFloat() / bitmap.width, maxSize.toFloat() / bitmap.height, 1f)
        if (scale < 1f) {
            bitmap.scale((bitmap.width * scale).toInt().coerceAtLeast(1), (bitmap.height * scale).toInt().coerceAtLeast(1))
        } else bitmap
    }
    val noFilterActive = activeFilterName == null

    if (isSupportingPanel) {
        LazyVerticalGrid(
            modifier = modifier
                .fillMaxWidth()
                .safeSystemGesturesPadding(onlyRight = true)
                .clipToBounds()
                .clip(RoundedCornerShape(16.dp)),
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(0.dp),
        ) {
            items(
                items = ImageFilterTypes.entries,
                key = { it.name }
            ) { filter ->
                val isSelected = filter.name == activeFilterName || (noFilterActive && filter == ImageFilterTypes.Original)
                val strokeSize by animateDpAsState(
                    if (isSelected) 4.dp else 0.dp,
                    label = "strokeSize"
                )
                val strokeAlpha by animateFloatAsState(
                    if (isSelected) 1f else 0f,
                    label = "strokeAlpha"
                )
                val filterLabel = stringResource(filter.labelRes)
                val imageFilter = remember(filter) {
                    filter.createImageFilter()
                }
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GlideImage(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = strokeSize,
                                color = MaterialTheme.colorScheme.tertiary.copy(strokeAlpha),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                if (!isSelected) onClick(imageFilter)
                            },
                        model = thumbnailBitmap,
                        colorFilter = remember(imageFilter) {
                            imageFilter.colorMatrix()?.let { ColorFilter.colorMatrix(it) }
                        },
                        contentDescription = filterLabel,
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = filterLabel,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            val hasActiveFilter = activeFilterName != null
            if (hasActiveFilter) {
                HorizontalScrubber(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    allowNegative = false,
                    minValue = 0f,
                    maxValue = 1f,
                    defaultValue = 0f,
                    currentValue = filterIntensity,
                    displayValue = { "${(it * 100).toInt()}%" },
                    onValueChanged = { _, newValue ->
                        onFilterIntensityChange(newValue)
                    }
                )
            }
            SupportiveLazyLayout(
                modifier = Modifier
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                isSupportingPanel = false
            ) {
                items(
                    items = ImageFilterTypes.entries,
                    key = { it.name }
                ) { filter ->
                    val isSelected = filter.name == activeFilterName || (noFilterActive && filter == ImageFilterTypes.Original)
                    val strokeSize by animateDpAsState(
                        if (isSelected) 3.dp else 0.dp,
                        label = "strokeSize_${filter.name}"
                    )
                    val strokeAlpha by animateFloatAsState(
                        if (isSelected) 1f else 0f,
                        label = "strokeAlpha_${filter.name}"
                    )
                    val filterLabel = stringResource(filter.labelRes)
                    val imageFilter = remember(filter) {
                        filter.createImageFilter()
                    }
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlideImage(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    width = strokeSize,
                                    color = MaterialTheme.colorScheme.tertiary.copy(strokeAlpha),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    onClick(imageFilter)
                                },
                            model = thumbnailBitmap,
                            colorFilter = remember(imageFilter) {
                                imageFilter.colorMatrix()?.let { ColorFilter.colorMatrix(it) }
                            },
                            contentDescription = filterLabel,
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = filterLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
private val ImageFilterTypes.labelRes: Int
    get() = when (this) {
        ImageFilterTypes.Original -> R.string.filter_label_original
        ImageFilterTypes.Lite -> R.string.filter_label_lite
        ImageFilterTypes.Playa -> R.string.filter_label_playa
        ImageFilterTypes.Honey -> R.string.filter_label_honey
        ImageFilterTypes.Isla -> R.string.filter_label_isla
        ImageFilterTypes.Desert -> R.string.filter_label_desert
        ImageFilterTypes.Clay -> R.string.filter_label_clay
        ImageFilterTypes.Palma -> R.string.filter_label_palma
        ImageFilterTypes.Blush -> R.string.filter_label_blush
        ImageFilterTypes.Alpaca -> R.string.filter_label_alpaca
        ImageFilterTypes.Modena -> R.string.filter_label_modena
        ImageFilterTypes.West -> R.string.filter_label_west
        ImageFilterTypes.Metro -> R.string.filter_label_metro
        ImageFilterTypes.Reel -> R.string.filter_label_reel
        ImageFilterTypes.Bazaar -> R.string.filter_label_bazaar
        ImageFilterTypes.Ollie -> R.string.filter_label_ollie
        ImageFilterTypes.Onyx -> R.string.filter_label_onyx
        ImageFilterTypes.Eiffel -> R.string.filter_label_eiffel
        ImageFilterTypes.Vogue -> R.string.filter_label_vogue
        ImageFilterTypes.Vista -> R.string.filter_label_vista
        ImageFilterTypes.Astro -> R.string.filter_label_astro
        ImageFilterTypes.Negative -> R.string.filter_label_negative
    }
