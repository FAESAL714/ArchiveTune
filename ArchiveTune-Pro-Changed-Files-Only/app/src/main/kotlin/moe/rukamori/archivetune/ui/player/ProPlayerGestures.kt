/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.player

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

/**
 * Adds world-class media player gestures to any artwork container:
 * - Double-tap left half: Seek backward 10s
 * - Double-tap right half: Seek forward 10s
 * - Horizontal swipe left/right: Next / Previous track
 */
fun Modifier.proPlayerGestures(
    enabled: Boolean,
    onSeekBackward: () -> Unit,
    onSeekForward: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSingleTap: () -> Unit = {},
): Modifier =
    composed {
        if (!enabled) return@composed this
        this
            .pointerInput(enabled) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = { offset ->
                        if (offset.x < size.width / 2f) {
                            onSeekBackward()
                        } else {
                            onSeekForward()
                        }
                    },
                )
            }
            .pointerInput(enabled) {
                var totalDragX = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDragX = 0f },
                    onHorizontalDrag = { _, dragAmount -> totalDragX += dragAmount },
                    onDragEnd = {
                        val threshold = 110f
                        if (abs(totalDragX) > threshold) {
                            if (totalDragX < 0f) onSkipNext() else onSkipPrevious()
                        }
                        totalDragX = 0f
                    },
                )
            }
    }
