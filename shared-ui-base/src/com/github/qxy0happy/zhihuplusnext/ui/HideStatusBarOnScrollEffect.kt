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

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/**
 * 把共享滚动位置、设置开关、弹层状态与生命周期重置接到状态栏显隐效果。
 *
 * [active] 为假（非栈顶或离开阅读页）时重置为显示并建立新的滚动基线；[resetKey] 变化时
 * 重新创建策略，使新帖子、切换和重建先显示。第一次观察到的滚动位置只作为基线，不触发隐藏。
 * [scrollRestoring] 仅在真实程序化恢复写入期间为真，只重建基线；[scrollBaselineKey] 变化时
 * 只重建一次基线，避免恢复结束瞬间的偏移跳变被当成用户滚动。恢复基线不改变当前显隐。
 */
@Composable
fun HideStatusBarOnScrollEffect(
    scrollState: ScrollState,
    enabled: Boolean,
    overlayOpen: Boolean,
    active: Boolean,
    resetKey: Any?,
    thresholdPx: Int,
    scrollRestoring: Boolean = false,
    scrollBaselineKey: Any? = null,
) {
    val policy = remember(resetKey) { HideStatusBarOnScrollPolicy() }
    val statusBarVisible = remember(policy) { mutableStateOf(policy.isStatusBarVisible) }
    val restoring = rememberUpdatedState(scrollRestoring)
    val baselineKey = rememberUpdatedState(scrollBaselineKey)
    val baselineTracker = remember(policy) { ScrollBaselineTracker() }

    LaunchedEffect(policy, active, enabled, overlayOpen, thresholdPx, scrollState.maxValue) {
        if (!active) {
            policy.reset()
            statusBarVisible.value = true
            return@LaunchedEffect
        }
        snapshotFlow {
            Triple(scrollState.value, restoring.value, baselineKey.value)
        }.collect { (offset, isRestoring, key) ->
            val baselineChanged = baselineTracker.consume(key)
            if ((isRestoring || baselineChanged) && enabled && !overlayOpen) {
                policy.rebase(offset)
            } else {
                statusBarVisible.value = policy.update(
                    offset = offset,
                    maxScroll = scrollState.maxValue,
                    thresholdPx = thresholdPx,
                    enabled = enabled,
                    overlayOpen = overlayOpen,
                )
            }
        }
    }

    if (active) {
        ReadingStatusBarEffect(statusBarVisible = statusBarVisible.value)
    }
}

private class ScrollBaselineTracker {
    private var hasKey = false
    private var consumedKey: Any? = null

    fun consume(key: Any?): Boolean {
        val changed = !hasKey || consumedKey != key
        hasKey = true
        consumedKey = key
        return changed
    }
}
