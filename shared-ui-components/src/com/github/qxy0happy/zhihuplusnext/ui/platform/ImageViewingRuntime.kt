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

package com.github.qxy0happy.zhihuplusnext.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.github.qxy0happy.zhihuplusnext.platform.ImageGalleryOpener
import com.github.qxy0happy.zhihuplusnext.platform.ImagePreviewOpener
import com.github.qxy0happy.zhihuplusnext.ui.components.AppOverlayController
import com.github.qxy0happy.zhihuplusnext.ui.components.AppOverlayRegistration
import com.github.qxy0happy.zhihuplusnext.ui.components.LocalAppOverlayController

/** 图片预览每次实际打开时登记一个仅可见性浮层，关闭或宿主销毁时幂等释放。 */
private class ImagePreviewOverlayRegistrations {
    private val openRegistrations = mutableListOf<AppOverlayRegistration>()

    fun opened(controller: AppOverlayController?) {
        if (controller == null) return
        openRegistrations += controller.register(participatesInBackgroundBlur = false)
    }

    fun closed() {
        if (openRegistrations.isEmpty()) return
        openRegistrations.removeAt(0).close()
    }

    fun releaseAll() {
        while (openRegistrations.isNotEmpty()) {
            openRegistrations.removeAt(0).close()
        }
    }
}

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
    val currentController = rememberUpdatedState(LocalAppOverlayController.current)
    val registrations = remember { ImagePreviewOverlayRegistrations() }
    val onOpened = remember {
        {
            registrations.opened(currentController.value)
        }
    }
    val onClosed = remember {
        {
            registrations.closed()
        }
    }
    DisposableEffect(registrations) {
        onDispose(registrations::releaseAll)
    }
    return rememberPlatformImageGalleryOpener(onOpened = onOpened, onClosed = onClosed)
}

@Composable
internal expect fun rememberPlatformImageGalleryOpener(
    onOpened: () -> Unit,
    onClosed: () -> Unit,
): ImageGalleryOpener
