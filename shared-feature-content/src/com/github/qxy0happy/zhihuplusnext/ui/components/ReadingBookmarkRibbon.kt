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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

private fun readingProgress(scrollValue: Int, maxValue: Int): Float {
    if (maxValue <= 0 || maxValue == Int.MAX_VALUE) return 0f
    return (scrollValue.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
}

/** 右缘黄铜书签带：只展示当前阅读进度，不承担拖动或滚动操作。 */
@Composable
fun ReadingBookmarkRibbon(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    val progress = remember(scrollState) {
        derivedStateOf { readingProgress(scrollState.value, scrollState.maxValue) }
    }
    val scrollable = scrollState.maxValue > 0 && scrollState.maxValue != Int.MAX_VALUE
    if (!scrollable) return

    val brass = MaterialTheme.colorScheme.secondary
    val track = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    Canvas(modifier) {
        val centerX = size.width / 2f
        val trackWidth = 1.dp.toPx()
        val ribbonWidth = 4.dp.toPx()
        val notch = 4.dp.toPx()
        val minVisibleLength = 12.dp.toPx()

        drawRoundRect(
            color = track,
            topLeft = Offset(centerX - trackWidth / 2f, 0f),
            size = Size(trackWidth, size.height),
            cornerRadius = CornerRadius(trackWidth / 2f, trackWidth / 2f),
        )

        val currentProgress = progress.value
        val length = (size.height * currentProgress).coerceAtLeast(minVisibleLength).coerceAtMost(size.height)
        val notchHeight = notch.coerceAtMost(length * 0.5f)
        val halfWidth = ribbonWidth / 2f
        val ribbon = Path().apply {
            moveTo(centerX - halfWidth, 0f)
            lineTo(centerX + halfWidth, 0f)
            lineTo(centerX + halfWidth, length)
            lineTo(centerX, length - notchHeight)
            lineTo(centerX - halfWidth, length)
            close()
        }
        drawPath(ribbon, brass)
    }
}
