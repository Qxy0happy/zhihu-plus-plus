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

package com.github.zly2006.zhihu.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import com.github.zly2006.zhihu.ui.components.AppDimens
import com.github.zly2006.zhihu.ui.components.LocalAppOverlayBlurController
import com.github.zly2006.zhihu.ui.platform.ImagePreviewLifecycle

internal class ReadingStatusBarOverlayState(
    val imagePreviewLifecycle: ImagePreviewLifecycle,
    val overlayOpen: Boolean,
    val thresholdPx: Int,
)

/** 汇总阅读页自己的弹层条件、图片预览生命周期与全局浮层计数。 */
@Composable
internal fun rememberReadingStatusBarOverlayState(
    previewKey: Any?,
    pageOverlayOpen: Boolean,
): ReadingStatusBarOverlayState {
    val density = LocalDensity.current
    val thresholdPx = with(density) { AppDimens.ReadingScrollThreshold.roundToPx() }
    var imagePreviewOpen by remember(previewKey) { mutableStateOf(false) }
    val imagePreviewLifecycle = remember(previewKey) {
        object : ImagePreviewLifecycle {
            override fun onImagePreviewVisibilityChanged(visible: Boolean) {
                imagePreviewOpen = visible
            }
        }
    }
    val appOverlayOpen = LocalAppOverlayBlurController.current?.hasOpenOverlay == true
    return ReadingStatusBarOverlayState(
        imagePreviewLifecycle = imagePreviewLifecycle,
        overlayOpen = pageOverlayOpen || imagePreviewOpen || appOverlayOpen,
        thresholdPx = thresholdPx,
    )
}
