/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.playback

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.roundToInt

/**
 * Real-time Media3 AudioProcessor implementing stereo Mid-Side vocal attenuation (Karaoke mode).
 * Lead vocals in modern mixes are centered (Mid = (L + R) / 2), while instruments are panned
 * across the stereo field (Side = (L - R) / 2). Attenuating the Mid channel reduces lead vocals
 * smoothly in real time without altering playback pitch or tempo.
 */
@UnstableApi
class VocalRemoverAudioProcessor : BaseAudioProcessor() {
    @Volatile
    private var strength: Float = 0f

    fun setStrength(value: Float) {
        strength = value.coerceIn(0f, 1f)
    }

    fun getStrength(): Float = strength

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT || inputAudioFormat.channelCount != 2) {
            return AudioFormat.NOT_SET
        }
        return inputAudioFormat
    }

    override fun isActive(): Boolean = super.isActive() && strength > 0.01f

    override fun queueInput(inputBuffer: ByteBuffer) {
        val currentStrength = strength.coerceIn(0f, 1f)
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val outputBuffer = replaceOutputBuffer(remaining)
        if (currentStrength <= 0.01f) {
            outputBuffer.put(inputBuffer)
            outputBuffer.flip()
            return
        }

        // Preserve a gentle floor of low-end bass/center energy so the mix doesn't sound hollow
        val midKeep = 1f - (currentStrength * 0.88f)
        val sideBoost = 1f + (currentStrength * 0.25f)

        while (inputBuffer.remaining() >= 4) {
            val left = inputBuffer.short.toFloat()
            val right = inputBuffer.short.toFloat()

            val mid = (left + right) * 0.5f
            val side = (left - right) * 0.5f

            val outLeft = (mid * midKeep + side * sideBoost).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            val outRight = (mid * midKeep - side * sideBoost).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())

            outputBuffer.putShort(outLeft.toShort())
            outputBuffer.putShort(outRight.toShort())
        }

        // Copy any trailing partial bytes safely
        while (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer.get())
        }

        outputBuffer.flip()
    }
}
