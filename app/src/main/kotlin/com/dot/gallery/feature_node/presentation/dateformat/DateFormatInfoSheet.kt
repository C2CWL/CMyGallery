/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.dateformat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dot.gallery.R

private data class FormatRow(
    val pattern: String,
    val description: String,
    val example: String,
)

private val timeRows = listOf(
    FormatRow("H:mm", "24 小时制（0–23）", "9:50"),
    FormatRow("HH:mm", "24 小时制（00–23）", "09:50"),
    FormatRow("h:mm a", "12 小时制，含上午或下午", "1:00 下午"),
    FormatRow("hh:mm a", "12 小时制（01–12），含上午或下午", "01:00 下午"),
    FormatRow("mm", "分钟（两位）", "05"),
    FormatRow("ss", "秒钟（两位）", "09"),
    FormatRow("a", "上午或下午标记", "下午"),
)

private val dateRows = listOf(
    FormatRow("yyyy", "年份（四位）", "2026"),
    FormatRow("yy", "年份（两位）", "26"),
    FormatRow("MMMM", "月份全称", "六月"),
    FormatRow("MMM", "月份简称", "6月"),
    FormatRow("MM", "月份（两位）", "06"),
    FormatRow("M", "月份（不补零）", "6"),
    FormatRow("dd", "每月日期（两位）", "05"),
    FormatRow("d", "每月日期（不补零）", "5"),
    FormatRow("EEEE", "星期全称", "星期一"),
    FormatRow("EEE", "星期简称", "周一"),
    FormatRow("D", "一年中的第几天", "156"),
    FormatRow("w", "一年中的第几周", "23"),
    FormatRow("G", "纪元标记", "公元"),
)

private val standardRows = listOf(
    FormatRow("yyyy-MM-dd", "ISO 8601 日期", "2026-06-15"),
    FormatRow("dd/MM/yyyy", "欧洲常用日期", "15/06/2026"),
    FormatRow("MM/dd/yyyy", "美国常用日期", "06/15/2026"),
    FormatRow("MMMM d, yyyy", "长文本日期", "六月 15, 2026"),
    FormatRow("EEE, MMM d", "简写日期", "周一, 6月 15"),
    FormatRow("EEEE, MMMM d, yyyy", "完整文本日期", "星期一, 六月 15, 2026"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFormatInfoSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.date_format_info_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            item {
                Text(
                    text = stringResource(R.string.date_format_info_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            sectionHeader(R.string.date_format_info_time_section)
            formatRows(timeRows)

            item { Spacer(Modifier.height(16.dp)) }
            sectionHeader(R.string.date_format_info_date_section)
            formatRows(dateRows)

            item { Spacer(Modifier.height(16.dp)) }
            sectionHeader(R.string.date_format_info_standard_section)
            formatRows(standardRows)

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.sectionHeader(resId: Int) {
    item {
        Text(
            text = stringResource(resId),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.formatRows(rows: List<FormatRow>) {
    itemsIndexed(rows) { index, row ->
        val shape = when {
            rows.size == 1 -> RoundedCornerShape(16.dp)
            index == 0 -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
            index == rows.lastIndex -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
            else -> RoundedCornerShape(4.dp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                text = row.pattern,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = row.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1.4f)
            )
            Text(
                text = row.example,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
