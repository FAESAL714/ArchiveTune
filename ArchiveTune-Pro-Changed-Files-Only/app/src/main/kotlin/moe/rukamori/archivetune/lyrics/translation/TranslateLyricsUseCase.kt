/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.lyrics.translation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import me.bush.translator.Language
import moe.rukamori.archivetune.ai.AiLyricsDocumentParser
import moe.rukamori.archivetune.ai.AiLyricsSegment
import moe.rukamori.archivetune.lyrics.LyricsUtils
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

sealed interface TranslateLyricsResult {
    data object Success : TranslateLyricsResult

    data object Empty : TranslateLyricsResult

    data object UnsupportedLanguage : TranslateLyricsResult
}

class TranslateLyricsUseCase
    @Inject
    constructor(
        private val translationRepository: StandardLyricsTranslationRepository,
        private val translatedLyricsRepository: TranslatedLyricsRepository,
    ) {
        suspend operator fun invoke(
            mediaId: String,
            lyrics: String,
            targetLanguage: String,
        ): TranslateLyricsResult {
            val targetLanguageCode = resolveLanguageCode(targetLanguage) ?: return TranslateLyricsResult.UnsupportedLanguage
            val document = withContext(Dispatchers.Default) { AiLyricsDocumentParser.parse(lyrics) }
            if (document.segments.isEmpty()) return TranslateLyricsResult.Empty

            val translatedSegments = LinkedHashMap<Int, String>(document.segments.size)
            document.segments.chunkedForTranslation().forEach { batch ->
                coroutineContext.ensureActive()
                val batchResults = translateBatchResilient(batch, targetLanguageCode)
                batch.forEachIndexed { index, segment ->
                    translatedSegments[segment.id] = batchResults[index]
                }
            }

            val rebuiltLyrics = withContext(Dispatchers.Default) { document.rebuild(translatedSegments) }
            val usableLyrics =
                LyricsUtils
                    .normalizeLyricsText(rebuiltLyrics)
                    .takeIf(LyricsUtils::hasMeaningfulLyricsContent)
                    ?: return TranslateLyricsResult.Empty
            translatedLyricsRepository.replaceLyrics(mediaId = mediaId, lyrics = usableLyrics)
            return TranslateLyricsResult.Success
        }

        /**
         * Translates a batch of lyric segments using newline separation (which Google Translate
         * preserves far more reliably than synthetic <<<SEP-UUID>>> tokens). If the remote service
         * still merges or splits lines, recursively splits the batch down to single-line parallel
         * translation so TTML/LRC translation never fails due to boundary drift.
         */
        private suspend fun translateBatchResilient(
            batch: List<AiLyricsSegment>,
            targetLanguageCode: String,
        ): List<String> {
            if (batch.isEmpty()) return emptyList()
            if (batch.size == 1) {
                val cleaned = sanitizeSingleLine(batch[0].text)
                val translated = translationRepository.translate(cleaned, targetLanguageCode)
                return listOf(sanitizeSingleLine(translated))
            }

            val sanitizedLines = batch.map { sanitizeSingleLine(it.text) }
            val joinedText = sanitizedLines.joinToString(separator = "\n")
            val translatedText =
                runCatching { translationRepository.translate(joinedText, targetLanguageCode) }.getOrNull()

            if (translatedText != null) {
                val translatedLines =
                    translatedText
                        .replace("\r\n", "\n")
                        .replace('\r', '\n')
                        .split('\n')
                        .map { it.trim() }
                if (translatedLines.size == batch.size) {
                    return translatedLines
                }
            }

            // Fallback: split batch in half (or translate small slices concurrently)
            if (batch.size <= ParallelSingleLineThreshold) {
                return coroutineScope {
                    batch
                        .map { segment ->
                            async {
                                coroutineContext.ensureActive()
                                val cleaned = sanitizeSingleLine(segment.text)
                                sanitizeSingleLine(translationRepository.translate(cleaned, targetLanguageCode))
                            }
                        }.awaitAll()
                }
            }

            val mid = batch.size / 2
            val firstHalf = translateBatchResilient(batch.subList(0, mid), targetLanguageCode)
            val secondHalf = translateBatchResilient(batch.subList(mid, batch.size), targetLanguageCode)
            return firstHalf + secondHalf
        }

        private fun sanitizeSingleLine(text: String): String =
            text.replace(LineBreakRegex, " ").trim()

        private fun resolveLanguageCode(language: String): String? {
            val normalizedLanguage = language.trim().uppercase()
            LanguageCodeAliases[normalizedLanguage]?.let { return it }
            return runCatching { Language(normalizedLanguage, strict = true).code }.getOrNull()
        }

        private fun List<AiLyricsSegment>.chunkedForTranslation(): List<List<AiLyricsSegment>> {
            val chunks = ArrayList<List<AiLyricsSegment>>()
            val current = ArrayList<AiLyricsSegment>()
            var currentChars = 0

            forEach { segment ->
                val separatorChars = if (current.isEmpty()) 0 else 1
                val nextSize = currentChars + separatorChars + segment.text.length
                if (current.isNotEmpty() && (current.size >= MaxItemsPerBatch || nextSize > MaxCharsPerBatch)) {
                    chunks.add(current.toList())
                    current.clear()
                    currentChars = 0
                }
                if (current.isNotEmpty()) currentChars += 1
                current.add(segment)
                currentChars += segment.text.length
            }

            if (current.isNotEmpty()) chunks.add(current.toList())
            return chunks
        }

        private companion object {
            const val MaxItemsPerBatch = 35
            const val MaxCharsPerBatch = 3_500
            const val ParallelSingleLineThreshold = 6
            val LineBreakRegex = Regex("""\s*[\r\n]+\s*""")

            val LanguageCodeAliases =
                mapOf(
                    "ASSAMESE" to "as",
                    "BURMESE" to "my",
                    "HAITIAN_CREOLE" to "ht",
                    "HEBREW" to "he",
                    "KINYARWANDA" to "rw",
                    "NYANJA_CHICHEWA" to "ny",
                    "ODIA_ORIYA" to "or",
                    "SUNDANESE" to "su",
                    "TATAR" to "tt",
                    "TURKMEN" to "tk",
                    "UIGHUR" to "ug",
                )
        }
    }
