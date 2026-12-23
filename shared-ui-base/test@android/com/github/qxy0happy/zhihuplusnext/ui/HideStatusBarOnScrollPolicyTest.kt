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

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HideStatusBarOnScrollPolicyTest {
    private val thresholdPx = 10

    private fun policyAt(offset: Int = 0, maxScroll: Int = 1000): HideStatusBarOnScrollPolicy =
        HideStatusBarOnScrollPolicy().apply {
            update(
                offset = offset,
                maxScroll = maxScroll,
                thresholdPx = thresholdPx,
                enabled = true,
                overlayOpen = false,
            )
        }

    @Test
    fun upwardScrollBeyondThresholdHides() {
        val policy = policyAt()
        assertTrue(policy.update(4, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(10, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(11, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun upwardScrollWithinThresholdStaysVisible() {
        val policy = policyAt()
        assertTrue(policy.update(5, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(10, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun downwardScrollBeyondThresholdShows() {
        val policy = policyAt()
        assertFalse(policy.update(60, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(54, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(50, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(49, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun reachingTopShowsImmediately() {
        val policy = policyAt()
        assertFalse(policy.update(60, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(0, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun shortOrUnscrollableContentStaysVisible() {
        val shortContent = policyAt(maxScroll = 0)
        assertTrue(shortContent.update(0, 0, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(shortContent.update(20, 0, thresholdPx, enabled = true, overlayOpen = false))

        val unmeasuredContent = policyAt(maxScroll = Int.MAX_VALUE)
        assertTrue(unmeasuredContent.update(20, Int.MAX_VALUE, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun stoppingScrollKeepsHiddenState() {
        val policy = policyAt()
        assertFalse(policy.update(60, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(60, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun restoredScrollPositionBaselineDoesNotTrigger() {
        val policy = HideStatusBarOnScrollPolicy()
        assertTrue(policy.update(500, 1000, thresholdPx, enabled = true, overlayOpen = false))
        policy.rebase(900)
        assertTrue(policy.update(900, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(905, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(911, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun overlayForcesVisibleAndClosingKeepsVisibleUntilNextUpwardScroll() {
        val policy = policyAt()
        assertFalse(policy.update(40, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(40, 1000, thresholdPx, enabled = true, overlayOpen = true))
        assertTrue(policy.update(40, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(45, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(51, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun disablingSettingShowsImmediatelyAndReenablingWaitsForNextUpwardScroll() {
        val policy = policyAt()
        assertFalse(policy.update(40, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(40, 1000, thresholdPx, enabled = false, overlayOpen = false))
        assertTrue(policy.update(40, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(45, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(51, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun resetRestoresVisibleAndRebaselinesScrollPosition() {
        val policy = policyAt()
        assertFalse(policy.update(40, 1000, thresholdPx, enabled = true, overlayOpen = false))
        policy.reset()
        assertTrue(policy.isStatusBarVisible)
        assertTrue(policy.update(400, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(405, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(411, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }

    @Test
    fun directionChangeResetsOppositeAccumulation() {
        val policy = policyAt()
        assertFalse(policy.update(50, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(44, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(45, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertFalse(policy.update(39, 1000, thresholdPx, enabled = true, overlayOpen = false))
        assertTrue(policy.update(34, 1000, thresholdPx, enabled = true, overlayOpen = false))
    }
}
