/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package moe.rukamori.archivetune.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.rukamori.archivetune.playback.HeadphoneAutoEqDatabase
import moe.rukamori.archivetune.playback.HeadphoneAutoEqProfile
import moe.rukamori.archivetune.playback.ProAudioConfig
import moe.rukamori.archivetune.playback.ProAudioEngine
import moe.rukamori.archivetune.playback.ProAudioPreset
import moe.rukamori.archivetune.ui.theme.GlassPillBadge
import moe.rukamori.archivetune.ui.theme.glassSurface
import kotlin.math.roundToInt

/**
 * Luxury Pro Audio & Headphone Studio Bottom Sheet.
 * Controls Spatial 3D Surround, Ambient Isolation Focus, Real-Time Karaoke / Vocal Remover,
 * AutoEQ Headphone Profiles, Sub-Bass, and Loudness/Clarity Gain.
 */
@Composable
fun ProAudioStudioSheet(
    config: ProAudioConfig,
    vocalRemoverStrength: Float = 0f,
    selectedAutoEqId: String? = null,
    onConfigChange: (ProAudioConfig) -> Unit,
    onVocalRemoverChange: (Float) -> Unit = {},
    onSelectAutoEq: (HeadphoneAutoEqProfile?) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val outputDevice = remember(context) { ProAudioEngine.detectOutputDevice(context) }
    val detectedHeadphone = remember(context) { HeadphoneAutoEqDatabase.detectMatchingProfile(context) }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "استوديو الصوت والسماعات",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = detectedHeadphone.first ?: "تحكم احترافي بالصوت المحيطي والعزل والكاريوكي",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                GlassPillBadge(
                    text = outputDevice.labelAr,
                    accentColor = MaterialTheme.colorScheme.primary,
                )
            }

            // Auto-detected headphone banner if matched
            detectedHeadphone.second?.let { matched ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .glassSurface(
                                shape = RoundedCornerShape(18.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                borderAlpha = 0.35f,
                            )
                            .clickable {
                                onSelectAutoEq(matched)
                                onConfigChange(
                                    config.copy(
                                        bassStrength = matched.recommendedBassBoost,
                                        spatialStrength = matched.recommendedSpatial,
                                        loudnessGainMb = matched.recommendedLoudnessMb,
                                    ),
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تم اكتشاف سماعتك: ${matched.modelName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "اضغط لتطبيق منحنى AutoEQ المثالي لها",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    GlassPillBadge(text = "AutoEQ")
                }
            }

            // 1-Tap Pro Sound Presets
            Text(
                text = "أوضاع الصوت الاحترافية",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(ProAudioPreset.entries) { preset ->
                    val selected = config.preset == preset
                    Column(
                        modifier =
                            Modifier
                                .glassSurface(
                                    shape = RoundedCornerShape(18.dp),
                                    tint =
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                                        },
                                    borderAlpha = if (selected) 0.45f else 0.18f,
                                )
                                .clickable {
                                    onConfigChange(
                                        ProAudioConfig(
                                            preset = preset,
                                            spatialStrength = preset.spatialStrength,
                                            bassStrength = preset.bassStrength,
                                            loudnessGainMb = preset.loudnessGainMb,
                                            ambientFocusEnabled = preset.ambientFocus,
                                        ),
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = preset.displayNameAr,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            // AutoEQ Headphone Profiles Selector
            Text(
                text = "معادل AutoEQ للسماعات الشهيرة",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(HeadphoneAutoEqDatabase.profiles, key = { it.id }) { profile ->
                    val selected = selectedAutoEqId == profile.id
                    Column(
                        modifier =
                            Modifier
                                .glassSurface(
                                    shape = RoundedCornerShape(18.dp),
                                    tint =
                                        if (selected) {
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.58f)
                                        },
                                    borderAlpha = if (selected) 0.45f else 0.18f,
                                )
                                .clickable {
                                    if (selected) {
                                        onSelectAutoEq(null)
                                    } else {
                                        onSelectAutoEq(profile)
                                        onConfigChange(
                                            config.copy(
                                                bassStrength = profile.recommendedBassBoost,
                                                spatialStrength = profile.recommendedSpatial,
                                                loudnessGainMb = profile.recommendedLoudnessMb,
                                            ),
                                        )
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = profile.modelName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = profile.brand,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Ambient Isolation & Headphone Focus Switch
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .glassSurface(
                            shape = RoundedCornerShape(20.dp),
                            tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "العزل المحيطي وتركيز السماعة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "يعزز وضوح الترددات القريبة لعزل الضوضاء المحيطة أثناء الاستماع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = config.ambientFocusEnabled,
                    onCheckedChange = { enabled ->
                        onConfigChange(config.copy(ambientFocusEnabled = enabled))
                    },
                )
            }

            // Karaoke / Real-Time Vocal Remover Slider
            AudioSliderCard(
                title = "وضع الكاريوكي / عزل صوت المغني (Vocal Remover)",
                valueLabel = "${(vocalRemoverStrength * 100f).roundToInt()}%",
                value = vocalRemoverStrength,
                range = 0f..1f,
                onValueChange = onVocalRemoverChange,
            )

            // Spatial 3D Surround Slider
            AudioSliderCard(
                title = "الصوت المحيطي ثلاثي الأبعاد (Spatial 3D)",
                valueLabel = "${(config.spatialStrength / 10f).roundToInt()}%",
                value = config.spatialStrength.toFloat(),
                range = 0f..1000f,
                onValueChange = { onConfigChange(config.copy(spatialStrength = it.roundToInt())) },
            )

            // Deep Sub-Bass Slider
            AudioSliderCard(
                title = "معزز الجهير العميق (Sub-Bass)",
                valueLabel = "${(config.bassStrength / 10f).roundToInt()}%",
                value = config.bassStrength.toFloat(),
                range = 0f..1000f,
                onValueChange = { onConfigChange(config.copy(bassStrength = it.roundToInt())) },
            )

            // Loudness & Clarity Gain Slider
            AudioSliderCard(
                title = "قوة ونقاء القراءة الصوتية (Clarity Gain)",
                valueLabel = "+${String.format("%.1f", config.loudnessGainMb / 100f)} dB",
                value = config.loudnessGainMb.toFloat(),
                range = 0f..900f,
                onValueChange = { onConfigChange(config.copy(loudnessGainMb = it.roundToInt())) },
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AudioSliderCard(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .glassSurface(
                    shape = RoundedCornerShape(20.dp),
                    tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
        )
    }
}
