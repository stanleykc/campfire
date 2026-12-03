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

import androidx.compose.ui.unit.Dp

/** The stop at the end of the scale sheet's neck, the first being 0, at the nut. */
internal const val SCALE_NECK_LAST_STOP = 2

/**
 * How many frets one press of the scale sheet's arrows moves its neck: the frets the sheet's neck has beyond the cells'
 * split into equal moves, so that the neck rests at the nut, at a stop with the twelfth fret near the middle of the
 * view, and at the end, where the last fret is at the right edge.
 */
internal const val SCALE_NECK_STOP_FRETS = (SCALE_SHEET_FRET_COUNT - SCALE_CELL_FRET_COUNT) / SCALE_NECK_LAST_STOP

/**
 * How far the scale sheet's neck has moved at [stop], as a share of the width it overhangs the view: 0 at the nut, 1 at
 * the end. A share rather than a number of frets or pixels, as the overhang is exactly [SCALE_NECK_STOP_FRETS] frets per
 * stop, so that the stop stays right whatever width the sheet has.
 */
internal fun scaleNeckStopShare(stop: Int) = stop.toFloat() / SCALE_NECK_LAST_STOP

/** The stop a press of an arrow moves the neck to from [stop], towards the end or back to the nut, or null where it ends. */
internal fun scaleNeckStopAfter(stop: Int, isForward: Boolean) =
    (if (isForward) stop + 1 else stop - 1).takeIf { it in 0..SCALE_NECK_LAST_STOP }

/** The frets in view at [stop], the open strings counted as the 0th: what the process log names after a press. */
internal fun scaleNeckStopFrets(stop: Int) = (stop * SCALE_NECK_STOP_FRETS).let { first -> first..first + SCALE_CELL_FRET_COUNT }

/**
 * How wide the scale sheet draws its whole neck in a view [viewWidth] wide: each fret as wide as when
 * [SCALE_CELL_FRET_COUNT] frets and the open-string column fill the view, so that the twelve in view read at a size
 * the dots and their labels fit.
 */
internal fun scaleSheetNeckWidth(viewWidth: Dp) =
    viewWidth * ((SCALE_SHEET_FRET_COUNT + OPEN_COLUMN) / (SCALE_CELL_FRET_COUNT + OPEN_COLUMN))
