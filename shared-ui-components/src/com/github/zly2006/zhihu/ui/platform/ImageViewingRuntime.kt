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

package com.github.zly2006.zhihu.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import com.github.zly2006.zhihu.platform.ImageGalleryOpener
import com.github.zly2006.zhihu.platform.ImagePreviewOpener

/** 宿主接收应用内图片预览的打开/关闭，用于同步弹层状态并保持阅读页系统栏显示。 */
interface ImagePreviewLifecycle {
    fun onImagePreviewVisibilityChanged(visible: Boolean)
}

/** 预览由各自的窗口或全屏弹层处理系统栏，宿主只同步自己的弹层信号。 */
val LocalImagePreviewLifecycle = staticCompositionLocalOf<ImagePreviewLifecycle?> { null }

@Composable
fun rememberImagePreviewOpener(): ImagePreviewOpener {
    val openGallery = rememberImageGalleryOpener()
    return remember(openGallery) {
        object : ImagePreviewOpener {
            override fun invoke(url: String) = openGallery(listOf(url), 0)
        }
    }
}

@Composable
fun rememberImageGalleryOpener(): ImageGalleryOpener {
    val lifecycle = LocalImagePreviewLifecycle.current
    val currentLifecycle = rememberUpdatedState(lifecycle)
    val onOpened = remember {
        {
            val current = currentLifecycle.value
            if (current != null) current.onImagePreviewVisibilityChanged(true)
        }
    }
    val onClosed = remember {
        {
            val current = currentLifecycle.value
            if (current != null) current.onImagePreviewVisibilityChanged(false)
        }
    }
    return rememberPlatformImageGalleryOpener(onOpened = onOpened, onClosed = onClosed)
}

@Composable
internal fun ImagePreviewLifecycleEffect(
    onOpened: () -> Unit,
    onClosed: () -> Unit,
) {
    val currentOpened = rememberUpdatedState(onOpened)
    val currentClosed = rememberUpdatedState(onClosed)
    DisposableEffect(Unit) {
        currentOpened.value()
        onDispose { currentClosed.value() }
    }
}

@Composable
internal expect fun rememberPlatformImageGalleryOpener(
    onOpened: () -> Unit,
    onClosed: () -> Unit,
): ImageGalleryOpener
