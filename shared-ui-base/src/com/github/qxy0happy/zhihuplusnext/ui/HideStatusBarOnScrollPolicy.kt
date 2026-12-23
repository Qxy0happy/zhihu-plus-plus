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

/**
 * 阅读页滚动自动隐藏状态栏的纯状态策略，与平台滚动容器和窗口 API 无关。
 *
 * 正文向前滚动（[offset] 增大）累计超过阈值时隐藏；向后滚动超过阈值或回到顶部时显示。
 * 方向改变会清空相反方向的累计，停止滚动保持当前状态；短内容、不可滚动内容与未测量的
 * `maxValue`（[Int.MAX_VALUE]）始终显示。恢复滚动位置通过 [rebase]，重置页面通过 [reset]。
 */
class HideStatusBarOnScrollPolicy {
    var isStatusBarVisible: Boolean = true
        private set

    private var lastOffset: Int? = null
    private var accumulatedDelta = 0

    /** 新帖子、切换、离开页面或重建时恢复显示并清空滚动基线。 */
    fun reset() {
        isStatusBarVisible = true
        lastOffset = null
        accumulatedDelta = 0
    }

    /** 恢复上次滚动位置时重建基线，不把位置跳变当成新的滚动。 */
    fun rebase(offset: Int) {
        lastOffset = offset
        accumulatedDelta = 0
    }

    /**
     * 输入当前滚动位置、可滚动范围、调用方换算的像素阈值、开关与弹层状态，返回目标显隐。
     * [maxScroll] 为 [Int.MAX_VALUE] 表示滚动范围尚未测量，不视为可滚动内容。
     */
    fun update(
        offset: Int,
        maxScroll: Int,
        thresholdPx: Int,
        enabled: Boolean,
        overlayOpen: Boolean,
    ): Boolean {
        val canScroll = maxScroll > 0 && maxScroll != Int.MAX_VALUE
        if (!enabled || overlayOpen || !canScroll || offset <= 0) {
            isStatusBarVisible = true
            accumulatedDelta = 0
            lastOffset = offset
            return isStatusBarVisible
        }
        val previous = lastOffset
        lastOffset = offset
        if (previous == null) {
            accumulatedDelta = 0
            return isStatusBarVisible
        }
        val delta = offset - previous
        if (delta == 0) return isStatusBarVisible
        accumulatedDelta = when {
            accumulatedDelta == 0 -> delta
            (accumulatedDelta > 0) == (delta > 0) -> accumulatedDelta + delta
            else -> delta
        }
        when {
            accumulatedDelta > thresholdPx -> isStatusBarVisible = false
            accumulatedDelta < -thresholdPx -> isStatusBarVisible = true
        }
        return isStatusBarVisible
    }
}
