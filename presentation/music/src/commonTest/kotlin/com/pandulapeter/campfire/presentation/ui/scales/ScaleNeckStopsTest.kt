/*
 * This file is part of Campfire.
 * Copyright (c) Pandula Péter 2017-2026.
 * https://github.com/pandulapeter/campfire
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at
 * https://mozilla.org/MPL/2.0/.
 */
package com.pandulapeter.campfire.presentation.ui.scales

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScaleNeckStopsTest {

    @Test
    fun `the neck rests at the nut - halfway - and at its end`() {
        assertEquals(listOf(0, 500, 1000), (0..SCALE_NECK_LAST_STOP).map { scaleNeckStopOffset(it, range = 1000) })
        // An odd range never puts the end past where the neck stops.
        assertEquals(listOf(0, 499, 999), (0..SCALE_NECK_LAST_STOP).map { scaleNeckStopOffset(it, range = 999) })
    }

    @Test
    fun `an arrow moves one stop and none past either end`() {
        assertEquals(1, scaleNeckStopAfter(0, isForward = true))
        assertEquals(2, scaleNeckStopAfter(1, isForward = true))
        assertNull(scaleNeckStopAfter(2, isForward = true))
        assertEquals(1, scaleNeckStopAfter(2, isForward = false))
        assertEquals(0, scaleNeckStopAfter(1, isForward = false))
        assertNull(scaleNeckStopAfter(0, isForward = false))
    }

    @Test
    fun `the stops show frets 0 to 12 - 5 to 17 - and 10 to 22`() {
        assertEquals(listOf(0..12, 5..17, 10..22), (0..SCALE_NECK_LAST_STOP).map(::scaleNeckStopFrets))
    }

    @Test
    fun `the sheet’s neck draws its frets as wide as a twelve fret neck filling the view`() {
        val view = 360.dp
        val neck = scaleSheetNeckWidth(view)
        assertEquals(view.value / (SCALE_CELL_FRET_COUNT + OPEN_COLUMN), neck.value / (SCALE_SHEET_FRET_COUNT + OPEN_COLUMN), 0.001f)
    }
}
