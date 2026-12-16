/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.R

/**
 * Layered Liquid-Glass & Duotone action icon with spring press physics
 * and a subtle specular rim highlight.
 */
@Composable
fun LiquidGlassActionIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    containerSize: Dp = 48.dp,
    iconSize: Dp = 22.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "glass_icon_scale",
    )
    val bgTint by animateColorAsState(
        targetValue = if (isActive) accentColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.10f),
        label = "glass_icon_bg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) Color.White else Color.White.copy(alpha = 0.88f),
        label = "glass_icon_fg",
    )

    Box(
        modifier =
            modifier
                .scale(scale)
                .size(containerSize)
                .glassSurface(
                    shape = CircleShape,
                    tint = bgTint,
                    borderAlpha = if (isActive) 0.48f else 0.24f,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle duotone glow layer behind the icon when active
        if (isActive) {
            Box(
                modifier =
                    Modifier
                        .size(iconSize + 10.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(accentColor.copy(alpha = 0.45f), Color.Transparent),
                            ),
                        ),
            )
        }
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Morphing Liquid-Glass Play/Pause hero button that smoothly transitions
 * between a soft squircle (playing) and a circle (paused) with spring physics.
 */
@Composable
fun LiquidGlassPlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 68.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "play_btn_scale",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isPlaying) 22.dp else size / 2,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "play_btn_corner",
    )

    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush =
        Brush.linearGradient(
            colors =
                listOf(
                    accentColor.copy(alpha = 0.92f),
                    accentColor.copy(alpha = 0.68f),
                ),
        )
    val borderBrush =
        Brush.linearGradient(
            colors =
                listOf(
                    Color.White.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.45f),
                ),
        )

    Box(
        modifier =
            modifier
                .scale(scale)
                .size(size)
                .clip(shape)
                .background(fillBrush)
                .border(width = 1.25.dp, brush = borderBrush, shape = shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(32.dp),
        )
    }
}

/**
 * Spring-bouncing Liquid-Glass Favorite Heart button.
 */
@Composable
fun LiquidGlassFavoriteButton(
    isLiked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassActionIcon(
        iconRes = if (isLiked) R.drawable.favorite else R.drawable.favorite_border,
        contentDescription = null,
        onClick = onClick,
        modifier = modifier,
        isActive = isLiked,
        accentColor = Color(0xFFFF3B6B),
    )
}
