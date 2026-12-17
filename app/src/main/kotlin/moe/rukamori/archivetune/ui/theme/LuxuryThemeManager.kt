/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package moe.rukamori.archivetune.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.ui.component.BackAwareModalBottomSheet

enum class LuxuryThemePreset(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val backgroundPreset: ProBackgroundPreset,
    val enableGlassIcons: Boolean,
    val accentColor: Color,
) {
    DEFAULT(
        id = "default",
        titleAr = "التصميم الأصلي",
        subtitleAr = "إعدادات ArchiveTune الافتراضية",
        backgroundPreset = ProBackgroundPreset.DEFAULT,
        enableGlassIcons = false,
        accentColor = Color(0xFF6366F1),
    ),
    LIQUID_GLASS(
        id = "liquid_glass",
        titleAr = "زجاجي سائل (Liquid Glass)",
        subtitleAr = "أيقونات زجاجية شفافة + خلفية كريستال متحركة",
        backgroundPreset = ProBackgroundPreset.LIQUID_CRYSTAL,
        enableGlassIcons = true,
        accentColor = Color(0xFF38BDF8),
    ),
    OLED_ROYAL_GOLD(
        id = "oled_royal_gold",
        titleAr = "أسود ملكي ذهبي (Royal Gold)",
        subtitleAr = "تباين OLED فاخر بلمسات ذهبية دافئة",
        backgroundPreset = ProBackgroundPreset.ROYAL_GOLD_NOIR,
        enableGlassIcons = true,
        accentColor = Color(0xFFD4AF37),
    ),
    APPLE_SPATIAL_MESH(
        id = "apple_spatial_mesh",
        titleAr = "شفق قطبي ديناميكي (Spatial Mesh)",
        subtitleAr = "تموجات ألوان حية ناعمة بسرعة 60 إطار/ث",
        backgroundPreset = ProBackgroundPreset.AURORA_BOREALIS,
        enableGlassIcons = true,
        accentColor = Color(0xFF00E5A0),
    ),
    CYBER_NEON_STUDIO(
        id = "cyber_neon_studio",
        titleAr = "استوديو السديم الليلي (Midnight Nebula)",
        subtitleAr = "تدرجات بنفسجية ووردية سينمائية للمشغّل",
        backgroundPreset = ProBackgroundPreset.MIDNIGHT_NEBULA,
        enableGlassIcons = true,
        accentColor = Color(0xFFEC4899),
    ),
    ;

    companion object {
        fun fromId(id: String?): LuxuryThemePreset =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * 1-Tap Luxury Theme & Glass Icons Selector Bottom Sheet.
 */
@Composable
fun LuxuryThemePickerSheet(
    selectedTheme: LuxuryThemePreset,
    glassIconsEnabled: Boolean,
    proGesturesEnabled: Boolean,
    onSelectTheme: (LuxuryThemePreset) -> Unit,
    onGlassIconsChange: (Boolean) -> Unit,
    onProGesturesChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BackAwareModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "الثيمات الفاخرة والأيقونات الزجاجية",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "قوالب تصميم عالمية جاهزة بضغطة واحدة بدون تعقيد",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LuxuryThemePreset.entries.forEach { theme ->
                val isSelected = selectedTheme == theme
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .glassSurface(
                                shape = RoundedCornerShape(22.dp),
                                tint =
                                    if (isSelected) {
                                        theme.accentColor.copy(alpha = 0.22f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                                    },
                                borderAlpha = if (isSelected) 0.50f else 0.18f,
                            )
                            .clickable { onSelectTheme(theme) }
                            .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Live animated mini-preview swatch
                    Box(
                        modifier =
                            Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp)),
                    ) {
                        ProAnimatedBackground(
                            preset = theme.backgroundPreset,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = theme.titleAr,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = theme.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (isSelected) {
                        GlassPillBadge(text = "مفعّل", accentColor = theme.accentColor)
                    }
                }
            }

            // Glass Icons Toggle
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .glassSurface(
                            shape = RoundedCornerShape(20.dp),
                            tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "الأيقونات الزجاجية (Liquid Glass Icons)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "أيقونات متوهجة بحدود زجاجية وحركة مرنة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = glassIconsEnabled, onCheckedChange = onGlassIconsChange)
            }

            // Pro Gestures Toggle
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .glassSurface(
                            shape = RoundedCornerShape(20.dp),
                            tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "إيماءات المشغّل الاحترافية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "نقر مزدوج يمين/يسار (±10 ثوانٍ) وسحب لتبديل الأغاني",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = proGesturesEnabled, onCheckedChange = onProGesturesChange)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
