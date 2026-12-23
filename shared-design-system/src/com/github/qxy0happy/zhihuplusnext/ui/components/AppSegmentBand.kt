/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.qxy0happy.zhihuplusnext.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.github.qxy0happy.zhihuplusnext.theme.LocalAppTheme

/**
 * 采光窗：深绿外壳上的等宽分格切换。当前分格在浅色下用纸面与黄铜点亮，
 * 深色下用黄铜浸染与黄铜墨；非当前分格用外壳文字色降低透明度。
 */
@Composable
fun AppSegmentBand(
    titles: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTags: List<String> = emptyList(),
    maxLines: Int = 1,
) {
    require(titles.isNotEmpty()) { "AppSegmentBand requires at least one segment" }
    val isDark = LocalAppTheme.current.isDarkTheme
    val shellContent = MaterialTheme.colorScheme.onPrimaryContainer
    val activeContainer = if (isDark) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
    val activeContent = if (isDark) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.secondary
    val rule = shellContent.copy(alpha = 0.22f)
    val shape = RoundedCornerShape(AppDimens.CompactCornerRadius)
    val selected = selectedIndex.coerceIn(0, titles.lastIndex)

    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .heightIn(min = AppDimens.TouchTarget)
            .clip(shape)
            .border(AppDimens.Hairline, rule, shape)
            .drawBehind {
                val stroke = AppDimens.Hairline.toPx()
                titles.indices.drop(1).forEach { index ->
                    val x = size.width * index / titles.size
                    drawLine(
                        color = rule,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = stroke,
                    )
                }
            },
    ) {
        titles.forEachIndexed { index, title ->
            val isSelected = index == selected
            val contentColor = when {
                isSelected -> activeContent
                !enabled -> shellContent.copy(alpha = 0.55f)
                else -> shellContent.copy(alpha = 0.78f)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = AppDimens.TouchTarget)
                    .then(testTags.getOrNull(index)?.let { Modifier.testTag(it) } ?: Modifier)
                    .background(if (isSelected) activeContainer else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.Tab,
                        onClick = { onSelect(index) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    modifier = Modifier.padding(horizontal = AppDimens.Space4, vertical = AppDimens.Space8),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = maxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
