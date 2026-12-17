/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.ui.theme.glassSurface

/**
 * Glassmorphic live audio quality badge (e.g., "OPUS • 256kbps • 48kHz • 3D")
 * displayed inside the player. Tapping opens the Pro Audio & Headphone Studio.
 */
@Composable
fun HiResAudioBadge(
    codec: String?,
    bitrateKbps: Int?,
    sampleRateHz: Int?,
    isSpatialActive: Boolean = false,
    isVocalRemoverActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label =
        buildString {
            append(codec?.uppercase()?.ifBlank { "HQ" } ?: "HQ")
            if (bitrateKbps != null && bitrateKbps > 0) {
                append(" • ")
                append("${bitrateKbps}kbps")
            }
            if (sampleRateHz != null && sampleRateHz > 0) {
                append(" • ")
                append("${sampleRateHz / 1000}kHz")
            }
            if (isSpatialActive) append(" • 3D")
            if (isVocalRemoverActive) append(" • KARAOKE")
        }

    Row(
        modifier =
            modifier
                .glassSurface(
                    shape = RoundedCornerShape(50),
                    tint = Color.White.copy(alpha = 0.11f),
                    borderAlpha = 0.28f,
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.equalizer),
            contentDescription = null,
            tint = Color(0xFFFDE68A),
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.94f),
        )
    }
}
