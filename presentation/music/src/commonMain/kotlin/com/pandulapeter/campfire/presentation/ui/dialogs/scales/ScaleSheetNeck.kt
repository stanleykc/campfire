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

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.pandulapeter.campfire.presentation.localization.stringResource
import com.pandulapeter.campfire.presentation.resources.Res
import com.pandulapeter.campfire.presentation.resources.ic_next
import com.pandulapeter.campfire.presentation.resources.ic_previous
import com.pandulapeter.campfire.presentation.resources.scales_neck_show_higher_frets
import com.pandulapeter.campfire.presentation.resources.scales_neck_show_lower_frets
import com.pandulapeter.campfire.presentation.ui.components.CampfireIconButton
import com.pandulapeter.campfire.presentation.ui.components.fadingHorizontalEdges
import com.pandulapeter.campfire.presentation.ui.dialogs.sheet.sheetContainerColor
import com.pandulapeter.campfire.presentation.ui.scales.scaleNeckStopAfter
import com.pandulapeter.campfire.presentation.ui.scales.scaleNeckStopFrets
import com.pandulapeter.campfire.presentation.ui.scales.scaleNeckStopShare
import com.pandulapeter.campfire.presentation.ui.scales.scaleSheetNeckWidth
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

/**
 * The scale sheet's neck, drawn by [diagram] at the width [scaleSheetNeckWidth] gives it, so that its frets are as wide
 * as twelve filling the view, and moved between the stops of [scaleNeckStopShare] by the arrows under it, each disabled
 * at its end. Nothing under the player's hand moves it: a drag on it inside the sheet could compete with the sheet's
 * own, so every gesture over it goes on to the sheet. An edge fades out wherever more neck lies beyond it, as far as
 * the neck has moved from that end, so the fade slides with it, and only partly ([NECK_FADE_STRENGTH]).
 * The position is held here, above the labels' crossfade [diagram] holds, so switching the labels leaves the neck where
 * it is. It is a share of the width the neck overhangs the view, applied as the neck is placed rather than an offset in
 * pixels, so that a sheet of another width has the neck on its stop in the very frame it is laid out at that width.
 * Laid out left to right in every language, as tablature reads: the nut at the left, higher frets and the arrow towards
 * them to the right.
 */
@Composable
internal fun ScaleSheetNeck(
    modifier: Modifier = Modifier,
    diagram: @Composable (Modifier) -> Unit,
) = CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    var stop by remember { mutableIntStateOf(0) }
    val travelled = remember { Animatable(0f) }
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(stop) {
        travelled.animateTo(scaleNeckStopShare(stop), motion)
    }
    fun move(isForward: Boolean) = scaleNeckStopAfter(stop, isForward)?.let { next ->
        stop = next
        scaleNeckStopFrets(next).let { frets -> println("Scale sheet: frets ${frets.first}-${frets.last}") }
    }
    Column(modifier = modifier) {
        BoxWithConstraints {
            val neckWidth = with(LocalDensity.current) { scaleSheetNeckWidth(maxWidth).roundToPx() }
            val overhang = (neckWidth - constraints.maxWidth).coerceAtLeast(0)
            Box(
                modifier = Modifier
                    .fadingHorizontalEdges(
                        scrolledFromStart = { (overhang * travelled.value).roundToInt() },
                        scrolledFromEnd = { (overhang * (1f - travelled.value)).roundToInt() },
                        backgroundColor = sheetContainerColor().copy(alpha = NECK_FADE_STRENGTH),
                    )
                    .clipToBounds(),
            ) {
                diagram(
                    Modifier.layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(minWidth = neckWidth, maxWidth = neckWidth))
                        // Read here rather than in composition, so the slide only places the neck again.
                        layout(constraints.maxWidth, placeable.height) {
                            placeable.place(x = -(overhang * travelled.value).roundToInt(), y = 0)
                        }
                    },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CampfireIconButton(
                icon = painterResource(Res.drawable.ic_previous),
                label = stringResource(Res.string.scales_neck_show_lower_frets),
                enabled = scaleNeckStopAfter(stop, isForward = false) != null,
                onClick = { move(isForward = false) },
            )
            CampfireIconButton(
                icon = painterResource(Res.drawable.ic_next),
                label = stringResource(Res.string.scales_neck_show_higher_frets),
                enabled = scaleNeckStopAfter(stop, isForward = true) != null,
                onClick = { move(isForward = true) },
            )
        }
    }
}

/**
 * How strongly the neck's edges fade, the sheet's colour at that opacity at the very edge: the first fret of the middle
 * and last stops lies within the fade, and its dots and number have to read through it while the fade still shows that
 * the neck goes on.
 */
private const val NECK_FADE_STRENGTH = 0.6f
