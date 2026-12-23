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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** 统一的应用浮层状态；模糊浮层参与背景模糊，轻量菜单只登记可见性。 */
class AppOverlayController {
    private var blurOverlayCount by mutableIntStateOf(0)
    private var visibilityOverlayCount by mutableIntStateOf(0)

    /** 任一已登记浮层或轻量弹出菜单是否打开。 */
    val hasOpenOverlay: Boolean
        get() = blurOverlayCount > 0 || visibilityOverlayCount > 0

    /** 是否有会触发背景模糊的已登记浮层打开。 */
    val hasBlurOverlay: Boolean
        get() = blurOverlayCount > 0

    fun register(participatesInBackgroundBlur: Boolean): AppOverlayRegistration {
        if (participatesInBackgroundBlur) {
            blurOverlayCount += 1
        } else {
            visibilityOverlayCount += 1
        }
        return object : AppOverlayRegistration {
            private var closed = false

            override fun close() {
                if (closed) return
                closed = true
                if (participatesInBackgroundBlur) {
                    blurOverlayCount = (blurOverlayCount - 1).coerceAtLeast(0)
                } else {
                    visibilityOverlayCount = (visibilityOverlayCount - 1).coerceAtLeast(0)
                }
            }
        }
    }
}

val LocalAppOverlayController = staticCompositionLocalOf<AppOverlayController?> { null }

/** 将浮层登记绑定到当前组合的可见生命周期；未提供控制器时为空操作。 */
@Composable
fun RegisterAppOverlay(participatesInBackgroundBlur: Boolean) {
    val controller = LocalAppOverlayController.current ?: return
    DisposableEffect(controller, participatesInBackgroundBlur) {
        val registration = controller.register(participatesInBackgroundBlur)
        onDispose(registration::close)
    }
}

fun interface AppOverlayRegistration {
    fun close()
}
