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

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppOverlayControllerTest {
    @Test
    fun noRegistrationMeansNoOpenOverlay() {
        val controller = AppOverlayController()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }

    @Test
    fun blurRegistrationOpensOverlayAndRequestsBlur() {
        val controller = AppOverlayController()

        controller.register(participatesInBackgroundBlur = true)

        assertTrue(controller.hasOpenOverlay)
        assertTrue(controller.hasBlurOverlay)
    }

    @Test
    fun visibilityRegistrationOnlyOpensOverlay() {
        val controller = AppOverlayController()

        controller.register(participatesInBackgroundBlur = false)

        assertTrue(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }

    @Test
    fun closingOneOfOverlappingRegistrationsKeepsOverlayOpen() {
        val controller = AppOverlayController()
        val first = controller.register(participatesInBackgroundBlur = true)
        val second = controller.register(participatesInBackgroundBlur = true)

        first.close()

        assertTrue(controller.hasOpenOverlay)
        assertTrue(controller.hasBlurOverlay)

        second.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }

    @Test
    fun mixedRegistrationsKeepDerivedStatesIndependent() {
        val controller = AppOverlayController()
        val blur = controller.register(participatesInBackgroundBlur = true)
        val visibility = controller.register(participatesInBackgroundBlur = false)

        assertTrue(controller.hasOpenOverlay)
        assertTrue(controller.hasBlurOverlay)

        blur.close()

        assertTrue(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)

        visibility.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }

    @Test
    fun closingLastRegistrationClearsOverlay() {
        val controller = AppOverlayController()
        val visibility = controller.register(participatesInBackgroundBlur = false)
        val blur = controller.register(participatesInBackgroundBlur = true)

        visibility.close()

        assertTrue(controller.hasOpenOverlay)
        assertTrue(controller.hasBlurOverlay)

        blur.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }

    @Test
    fun repeatedCloseDoesNotAffectOtherRegistrationsOrUnderflow() {
        val controller = AppOverlayController()
        val target = controller.register(participatesInBackgroundBlur = true)
        val other = controller.register(participatesInBackgroundBlur = false)

        target.close()
        target.close()

        assertTrue(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)

        other.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)

        val next = controller.register(participatesInBackgroundBlur = true)

        assertTrue(controller.hasOpenOverlay)
        assertTrue(controller.hasBlurOverlay)

        next.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }

    @Test
    fun registrationWorksAgainAfterAllClosed() {
        val controller = AppOverlayController()
        val blur = controller.register(participatesInBackgroundBlur = true)
        val visibility = controller.register(participatesInBackgroundBlur = false)

        blur.close()
        visibility.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)

        val next = controller.register(participatesInBackgroundBlur = false)

        assertTrue(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)

        next.close()

        assertFalse(controller.hasOpenOverlay)
        assertFalse(controller.hasBlurOverlay)
    }
}
