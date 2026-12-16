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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.ai.AiMusicRecommendationService
import moe.rukamori.archivetune.ai.AiServiceConfig
import moe.rukamori.archivetune.ai.AiSongRecommendation
import moe.rukamori.archivetune.ai.AiTasteProfile
import moe.rukamori.archivetune.ui.theme.GlassPillBadge
import moe.rukamori.archivetune.ui.theme.glassSurface

enum class AiRecommendationMode {
    SIMILAR_TO_SONG,
    YOUTUBE_TASTE,
}

private val QuickMoodPresets =
    listOf(
        "هادئ ليلي",
        "حماسي",
        "حزين عميق",
        "سفر وطريق",
        "تركيز وعمل",
        "نوستالجيا",
    )

/**
 * Glassmorphic AI Music Discovery Bottom Sheet.
 * Supports recommending songs similar to a seed track OR personalized recommendations
 * derived from the user's YouTube Music listening taste.
 */
@Composable
fun AiRecommendationSheet(
    aiConfig: AiServiceConfig,
    currentSongTitle: String?,
    currentSongArtist: String?,
    tasteProfile: AiTasteProfile,
    onDismiss: () -> Unit,
    onSelectRecommendation: (AiSongRecommendation) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var mode by remember {
        mutableStateOf(
            if (!currentSongTitle.isNullOrBlank()) {
                AiRecommendationMode.SIMILAR_TO_SONG
            } else {
                AiRecommendationMode.YOUTUBE_TASTE
            },
        )
    }
    var moodInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<AiSongRecommendation>>(emptyList()) }

    BackAwareModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.auto_awesome),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                    Text(
                        text = "اقتراحات الذكاء الاصطناعي",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "أغاني مشابهة أو مختارة حسب ذوقك في يوتيوب ميوزك",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = mode == AiRecommendationMode.SIMILAR_TO_SONG,
                    onClick = { mode = AiRecommendationMode.SIMILAR_TO_SONG },
                    enabled = !currentSongTitle.isNullOrBlank(),
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) {
                    Text("مشابهة للأغنية", maxLines = 1)
                }
                SegmentedButton(
                    selected = mode == AiRecommendationMode.YOUTUBE_TASTE,
                    onClick = { mode = AiRecommendationMode.YOUTUBE_TASTE },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) {
                    Text("حسب ذوقك", maxLines = 1)
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(QuickMoodPresets) { mood ->
                    FilterChip(
                        selected = moodInput == mood,
                        onClick = { moodInput = if (moodInput == mood) "" else mood },
                        label = { Text(mood) },
                    )
                }
            }

            OutlinedTextField(
                value = moodInput,
                onValueChange = { moodInput = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("الجو أو المزاج المطلوب (اختياري)") },
                placeholder = { Text("مثال: أغاني تركية هادئة للسفر بالليل...") },
            )

            Button(
                onClick = {
                    if (!aiConfig.canCallApi) {
                        errorMessage = "فعّل مزود الذكاء الاصطناعي أولاً من الإعدادات ← تكامل الذكاء الاصطناعي."
                        return@Button
                    }
                    scope.launch {
                        isLoading = true
                        errorMessage = null
                        runCatching {
                            when (mode) {
                                AiRecommendationMode.SIMILAR_TO_SONG ->
                                    AiMusicRecommendationService.recommendSimilarSongs(
                                        config = aiConfig,
                                        seedTitle = currentSongTitle.orEmpty(),
                                        seedArtist = currentSongArtist.orEmpty(),
                                        moodHint = moodInput,
                                    )

                                AiRecommendationMode.YOUTUBE_TASTE ->
                                    AiMusicRecommendationService.recommendFromTaste(
                                        config = aiConfig,
                                        tasteProfile = tasteProfile,
                                        moodPrompt = moodInput,
                                    )
                            }
                        }.onSuccess { list ->
                            results = list
                        }.onFailure { err ->
                            errorMessage = err.localizedMessage ?: "تعذّر جلب الاقتراحات"
                        }
                        isLoading = false
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text =
                            if (mode == AiRecommendationMode.SIMILAR_TO_SONG) {
                                "اقترح أغاني مشابهة الآن"
                            } else {
                                "ولّد اقتراحات على ذوقي"
                            },
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(results, key = { "${it.artist}|${it.title}" }) { item ->
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .glassSurface(
                                    shape = RoundedCornerShape(20.dp),
                                    tint = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                    borderAlpha = 0.20f,
                                )
                                .clickable { onSelectRecommendation(item) }
                                .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = item.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            GlassPillBadge(
                                text = "${item.matchScore}% • ${item.vibeTag}",
                                accentColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (item.reason.isNotBlank()) {
                            Text(
                                text = item.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
