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

package com.github.qxy0happy.zhihuplusnext.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import com.github.qxy0happy.zhihuplusnext.ui.components.AppDimens
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalAppOverlayController

internal class ReadingStatusBarOverlayState(
    val overlayOpen: Boolean,
    val thresholdPx: Int,
)

/** 读取全局浮层状态并换算阅读页状态栏所需的滚动阈值。 */
@Composable
internal fun rememberReadingStatusBarOverlayState(): ReadingStatusBarOverlayState {
    val density = LocalDensity.current
    val thresholdPx = with(density) { AppDimens.ReadingScrollThreshold.roundToPx() }
    val overlayOpen = LocalAppOverlayController.current?.hasOpenOverlay == true
    return ReadingStatusBarOverlayState(
        overlayOpen = overlayOpen,
        thresholdPx = thresholdPx,
    )
}
