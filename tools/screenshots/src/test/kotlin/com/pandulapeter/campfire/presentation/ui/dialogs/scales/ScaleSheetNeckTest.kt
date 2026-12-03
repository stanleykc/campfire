/*
 * This file is part of Campfire.
 * Copyright (c) Pandula Péter 2017-2026.
 * https://github.com/pandulapeter/campfire
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at
 * https://mozilla.org/MPL/2.0/.
 */
package com.pandulapeter.campfire.presentation.ui.dialogs.scales

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.ScrollWheel
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import com.pandulapeter.campfire.data.model.preferences.AppLanguage
import com.pandulapeter.campfire.presentation.resources.Res
import com.pandulapeter.campfire.presentation.resources.scale_major
import com.pandulapeter.campfire.presentation.resources.scales_diagram
import com.pandulapeter.campfire.presentation.resources.scales_labels_show_notes
import com.pandulapeter.campfire.presentation.resources.scales_neck_show_higher_frets
import com.pandulapeter.campfire.presentation.resources.scales_neck_show_lower_frets
import com.pandulapeter.campfire.presentation.resources.scales_sheet_title
import com.pandulapeter.campfire.presentation.ui.dialogs.DialogType
import com.pandulapeter.campfire.presentation.ui.platform.ImpersonatedPlatform
import com.pandulapeter.campfire.screenshots.AppTestScope
import com.pandulapeter.campfire.screenshots.TestAppearance
import com.pandulapeter.campfire.screenshots.TestWindow
import com.pandulapeter.campfire.screenshots.runAppTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
internal class ScaleSheetNeckTest {

    @Test
    fun `the neck opens at the nut and the arrows move it between three stops`() = runAppTest(window = TestWindow.PHONE) {
        openMajorScale()
        assertStop(0)
        onNode(backArrow()).assertIsNotEnabled()
        onNode(forwardArrow()).assertIsEnabled()
        pressArrow(forwardArrow())
        assertStop(1)
        pressArrow(forwardArrow())
        assertStop(2)
        onNode(forwardArrow()).assertIsNotEnabled()
        onNode(backArrow()).assertIsEnabled()
        pressArrow(backArrow())
        assertStop(1)
        pressArrow(backArrow())
        assertStop(0)
        onNode(backArrow()).assertIsNotEnabled()
    }

    @Test
    fun `a resized window keeps the neck on its stop on every frame`() = runAppTest(window = TestWindow.PHONE) {
        openMajorScale()
        pressArrow(forwardArrow())
        mainClock.autoAdvance = false
        resizeWindow(WIDER.width, WIDER.height)
        repeat(RESIZE_FRAMES) {
            mainClock.advanceTimeByFrame()
            assertStop(1)
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertStop(1)
    }

    @Test
    fun `switching the labels keeps the neck where it is`() = runAppTest(window = TestWindow.PHONE) {
        openMajorScale()
        pressArrow(forwardArrow())
        onNode(hasContentDescription(string(Res.string.scales_labels_show_notes))).performClick()
        waitForIdle()
        assertStop(1)
    }

    @Test
    fun `a sheet opened again starts at the nut`() = runAppTest(window = TestWindow.PHONE) {
        openMajorScale()
        pressArrow(forwardArrow())
        pressArrow(forwardArrow())
        pressBack()
        openMajorScale()
        assertStop(0)
    }

    @Test
    fun `a swipe over the neck leaves it where it is`() = runAppTest(window = TestWindow.PHONE) {
        openMajorScale()
        onNode(diagram()).performTouchInput { swipeLeft() }
        waitForIdle()
        assertStop(0)
    }

    @Test
    fun `a downward drag on the neck drags the sheet as it always has`() = runAppTest(window = TestWindow.PHONE) {
        openMajorScale()
        onNode(diagram()).performTouchInput {
            down(center)
            moveBy(Offset(0f, 40f))
            moveBy(Offset(0f, 150f))
            moveBy(Offset(0f, 150f))
            up()
        }
        waitForIdle()
        assertTrue(onAllNodes(diagram()).fetchSemanticsNodes().isEmpty(), "The drag did not take the sheet down.")
    }

    @Test
    fun `a sideways wheel over the neck leaves it where it is`() = runAppTest(window = TestWindow.DESKTOP, platform = ImpersonatedPlatform.MACOS) {
        openMajorScale()
        onNode(diagram()).performMouseInput { scroll(5f, ScrollWheel.Horizontal) }
        waitForIdle()
        assertStop(0)
    }

    @Test
    fun `the neck reads left to right in Hebrew too`() = runAppTest(window = TestWindow.PHONE, appearance = TestAppearance(language = AppLanguage.HEBREW)) {
        openMajorScale()
        assertStop(0)
        pressArrow(forwardArrow())
        assertStop(1)
    }

    private fun AppTestScope.openMajorScale() {
        viewModel.dialogHost.showDialog(DialogType.Scale(scaleId = "major", rootName = "C"))
        waitForIdle()
    }

    private fun AppTestScope.diagram() = hasContentDescription(
        text(Res.string.scales_diagram, text(Res.string.scales_sheet_title, "C", string(Res.string.scale_major)), ""),
        substring = true,
    )

    private fun AppTestScope.backArrow() = hasContentDescription(string(Res.string.scales_neck_show_lower_frets))

    private fun AppTestScope.forwardArrow() = hasContentDescription(string(Res.string.scales_neck_show_higher_frets))

    private fun AppTestScope.pressArrow(arrow: SemanticsMatcher) {
        onNode(arrow).performClick()
        waitForIdle()
    }

    /**
     * Checks that the neck rests at [stop], measured as how far its drawing has moved left of the view, as a share of how
     * far it can: the drawing's bounds in the root are clipped to the view, so they are the view's edges, while its
     * position and size are the whole neck's.
     */
    private fun AppTestScope.assertStop(stop: Int) {
        val neck = onAllNodes(diagram()).fetchSemanticsNodes().single()
        val view = neck.boundsInRoot
        val moved = (view.left - neck.positionInRoot.x) / (neck.size.width - view.width)
        assertEquals(stop / 2f, moved, 0.005f, "The neck is not at stop $stop.")
    }
}

/** A window as tall as the phone's and wider, so that the sheet and its neck widen with it. */
private val WIDER = TestWindow(width = 600.dp, height = 640.dp)

/** How many frames the resize is followed for: longer than any slide of the neck takes. */
private const val RESIZE_FRAMES = 30
