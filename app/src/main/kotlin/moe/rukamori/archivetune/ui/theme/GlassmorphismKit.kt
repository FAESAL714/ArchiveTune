/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ProBackgroundPreset(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val baseColor: Color,
) {
    DEFAULT(
        id = "default",
        titleAr = "الافتراضي",
        titleEn = "Default",
        primaryColor = Color(0xFF1F2937),
        secondaryColor = Color(0xFF111827),
        accentColor = Color(0xFF374151),
        baseColor = Color(0xFF0B0F17),
    ),
    AURORA_BOREALIS(
        id = "aurora_borealis",
        titleAr = "شفق قطبي متحرك",
        titleEn = "Aurora Borealis",
        primaryColor = Color(0xFF00E5A0),
        secondaryColor = Color(0xFF3B82F6),
        accentColor = Color(0xFF8B5CF6),
        baseColor = Color(0xFF060B14),
    ),
    MIDNIGHT_NEBULA(
        id = "midnight_nebula",
        titleAr = "سديم ليلي فخم",
        titleEn = "Midnight Nebula",
        primaryColor = Color(0xFF7C3AED),
        secondaryColor = Color(0xFFEC4899),
        accentColor = Color(0xFF2563EB),
        baseColor = Color(0xFF080514),
    ),
    ROYAL_GOLD_NOIR(
        id = "royal_gold_noir",
        titleAr = "أسود ملكي ذهبي",
        titleEn = "Royal Gold Noir",
        primaryColor = Color(0xFFD4AF37),
        secondaryColor = Color(0xFF92400E),
        accentColor = Color(0xFFFDE68A),
        baseColor = Color(0xFF0A0906),
    ),
    LIQUID_CRYSTAL(
        id = "liquid_crystal",
        titleAr = "كريستال زجاجي سائل",
        titleEn = "Liquid Crystal",
        primaryColor = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF818CF8),
        accentColor = Color(0xFFE0F2FE),
        baseColor = Color(0xFF07111F),
    ),
    ;

    companion object {
        fun fromId(id: String?): ProBackgroundPreset =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * Luxury glassmorphic container modifier with subtle specular top-left rim light
 * and translucent frosted surface.
 */
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    tint: Color = Color.White.copy(alpha = 0.14f),
    borderAlpha: Float = 0.42f,
): Modifier =
    composed {
        val sheenBrush =
            Brush.verticalGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.26f),
                        Color.White.copy(alpha = 0.06f),
                        Color.White.copy(alpha = 0.13f),
                    ),
            )
        val borderBrush =
            Brush.linearGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = (borderAlpha * 1.35f).coerceAtMost(0.75f)),
                        Color.White.copy(alpha = borderAlpha * 0.22f),
                        Color.White.copy(alpha = borderAlpha * 0.85f),
                    ),
            )
        this
            .clip(shape)
            .background(tint)
            .background(sheenBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
    }

/**
 * Glassmorphic icon button with specular highlight border and frosted fill.
 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    tint: Color = Color.White.copy(alpha = 0.12f),
    contentColor: Color = Color.White,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .size(size)
                .glassSurface(shape = CircleShape, tint = tint, borderAlpha = 0.30f)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun GlassPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    Box(
        modifier =
            modifier
                .glassSurface(
                    shape = RoundedCornerShape(50),
                    tint = accentColor.copy(alpha = 0.18f),
                    borderAlpha = 0.32f,
                )
                .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
    }
}

/**
 * Smooth 60fps animated mesh-gradient background compatible with all Android versions.
 */
@Composable
fun ProAnimatedBackground(
    preset: ProBackgroundPreset,
    modifier: Modifier = Modifier,
    customPrimary: Color? = null,
    customSecondary: Color? = null,
) {
    val transition = rememberInfiniteTransition(label = "pro_bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "pro_bg_phase",
    )

    val c1 = customPrimary ?: preset.primaryColor
    val c2 = customSecondary ?: preset.secondaryColor
    val c3 = preset.accentColor

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = preset.baseColor)
        val w = size.width
        val h = size.height

        val orb1 = Offset(w * (0.28f + 0.18f * cos(phase)), h * (0.24f + 0.14f * sin(phase)))
        val orb2 = Offset(w * (0.76f + 0.16f * sin(phase * 0.8f)), h * (0.58f + 0.16f * cos(phase * 0.8f)))
        val orb3 = Offset(w * (0.45f + 0.20f * cos(phase * 1.2f)), h * (0.85f + 0.10f * sin(phase * 1.2f)))

        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = 0.42f), Color.Transparent),
                    center = orb1,
                    radius = w * 0.85f,
                ),
            radius = w * 0.85f,
            center = orb1,
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(c2.copy(alpha = 0.36f), Color.Transparent),
                    center = orb2,
                    radius = w * 0.90f,
                ),
            radius = w * 0.90f,
            center = orb2,
        )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(c3.copy(alpha = 0.26f), Color.Transparent),
                    center = orb3,
                    radius = w * 0.75f,
                ),
            radius = w * 0.75f,
            center = orb3,
        )
    }
}
