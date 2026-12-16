/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.ai

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class AiSongRecommendation(
    val title: String,
    val artist: String,
    val reason: String,
    val vibeTag: String,
    val matchScore: Int,
) {
    val searchQuery: String
        get() = "$artist - $title".trim()
}

@Immutable
data class AiTasteProfile(
    val topSongs: List<String> = emptyList(),
    val recentSongs: List<String> = emptyList(),
    val favoriteArtists: List<String> = emptyList(),
)

/**
 * AI-powered music discovery engine supporting:
 * 1. Similar-song recommendations seeded from a specific track.
 * 2. Personalized taste-based recommendations seeded from YouTube Music listening history & favorites.
 */
object AiMusicRecommendationService {
    suspend fun recommendSimilarSongs(
        config: AiServiceConfig,
        seedTitle: String,
        seedArtist: String,
        moodHint: String = "",
        responseLanguage: String = "Arabic",
        count: Int = 8,
    ): List<AiSongRecommendation> {
        val systemPrompt =
            """
            You are an elite music curator and DJ with encyclopedic knowledge of global, Arabic, Turkish, Azerbaijani, English, and indie music on YouTube Music.
            Recommend exactly $count real, well-known or hidden-gem songs that deeply match the emotional atmosphere, tempo, instrumentation, vocal feel, and vibe of the seed song.
            Do NOT repeat the seed song itself.
            Write "reason" and "vibeTag" in natural $responseLanguage, while keeping "title" and "artist" in their exact original searchable names on YouTube Music.

            STRICT OUTPUT FORMAT:
            Return ONLY a valid JSON array of $count objects. No markdown, no code fences, no extra text.
            Each object MUST have:
            - "title": string (exact song title)
            - "artist": string (exact artist name)
            - "vibeTag": string (2-3 words describing the mood)
            - "matchScore": integer between 82 and 99
            - "reason": string (one concise sentence explaining why it matches)
            """.trimIndent()

        val payload =
            JSONObject().apply {
                put("mode", "similar_to_song")
                put("seedSong", JSONObject().put("title", seedTitle).put("artist", seedArtist))
                if (moodHint.isNotBlank()) put("moodPreference", moodHint.trim())
                put("count", count)
            }

        val raw =
            AiTextService.complete(
                config = config,
                systemPrompt = systemPrompt,
                userPrompt = payload.toString(),
                temperature = 0.65,
                maxTokens = 4096,
            )
        return parseRecommendations(raw)
    }

    suspend fun recommendFromTaste(
        config: AiServiceConfig,
        tasteProfile: AiTasteProfile,
        moodPrompt: String = "",
        responseLanguage: String = "Arabic",
        count: Int = 10,
    ): List<AiSongRecommendation> {
        val systemPrompt =
            """
            You are a personal AI music curator analyzing a listener's YouTube Music taste profile (top songs, recent plays, and favorite artists).
            Recommend exactly $count real songs they will love — balancing familiar emotional tones with fresh discoveries they haven't overplayed.
            Do NOT repeat songs already listed in topSongs or recentSongs.
            Write "reason" and "vibeTag" in natural $responseLanguage, while keeping "title" and "artist" in their exact original searchable names on YouTube Music.

            STRICT OUTPUT FORMAT:
            Return ONLY a valid JSON array of $count objects. No markdown, no code fences, no extra text.
            Each object MUST have:
            - "title": string
            - "artist": string
            - "vibeTag": string (2-3 words)
            - "matchScore": integer between 85 and 99
            - "reason": string (one concise sentence linking it to their taste)
            """.trimIndent()

        val payload =
            JSONObject().apply {
                put("mode", "youtube_music_taste")
                put("topSongs", JSONArray(tasteProfile.topSongs.take(15)))
                put("recentSongs", JSONArray(tasteProfile.recentSongs.take(15)))
                put("favoriteArtists", JSONArray(tasteProfile.favoriteArtists.take(12)))
                if (moodPrompt.isNotBlank()) put("moodRequest", moodPrompt.trim())
                put("count", count)
            }

        val raw =
            AiTextService.complete(
                config = config,
                systemPrompt = systemPrompt,
                userPrompt = payload.toString(),
                temperature = 0.72,
                maxTokens = 4096,
            )
        return parseRecommendations(raw)
    }

    private fun parseRecommendations(raw: String): List<AiSongRecommendation> {
        val trimmed = raw.trim()
        val start = trimmed.indexOf('[')
        val end = trimmed.lastIndexOf(']')
        if (start == -1 || end <= start) {
            throw AiServiceException("AI recommendation response did not contain a valid JSON list")
        }
        val array = JSONArray(trimmed.substring(start, end + 1))
        return buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val artist = obj.optString("artist").trim()
                if (title.isEmpty() || artist.isEmpty()) continue
                add(
                    AiSongRecommendation(
                        title = title,
                        artist = artist,
                        reason = obj.optString("reason").trim(),
                        vibeTag = obj.optString("vibeTag").trim().ifBlank { "AI Match" },
                        matchScore = obj.optInt("matchScore", 90).coerceIn(70, 99),
                    ),
                )
            }
        }
    }
}
