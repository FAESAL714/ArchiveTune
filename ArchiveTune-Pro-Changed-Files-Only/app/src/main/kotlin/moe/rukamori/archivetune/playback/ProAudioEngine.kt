/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.playback

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.audiofx.BassBoost
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import android.os.Build
import androidx.compose.runtime.Immutable

enum class ProAudioPreset(
    val id: String,
    val displayNameAr: String,
    val displayNameEn: String,
    val bassStrength: Int,
    val spatialStrength: Int,
    val loudnessGainMb: Int,
    val reverbPreset: Short,
    val ambientFocus: Boolean,
) {
    OFF(
        id = "off",
        displayNameAr = "عادي (بدون تعديل)",
        displayNameEn = "Original Flat",
        bassStrength = 0,
        spatialStrength = 0,
        loudnessGainMb = 0,
        reverbPreset = PresetReverb.PRESET_NONE,
        ambientFocus = false,
    ),
    STUDIO_CLARITY(
        id = "studio_clarity",
        displayNameAr = "نقاء الاستوديو",
        displayNameEn = "Studio Clarity",
        bassStrength = 280,
        spatialStrength = 350,
        loudnessGainMb = 250,
        reverbPreset = PresetReverb.PRESET_SMALLROOM,
        ambientFocus = false,
    ),
    SPATIAL_3D(
        id = "spatial_3d",
        displayNameAr = "صوت محيطي 3D",
        displayNameEn = "Spatial 3D Surround",
        bassStrength = 420,
        spatialStrength = 880,
        loudnessGainMb = 300,
        reverbPreset = PresetReverb.PRESET_MEDIUMHALL,
        ambientFocus = false,
    ),
    AMBIENT_ISOLATION(
        id = "ambient_isolation",
        displayNameAr = "عزل محيطي للسماعات",
        displayNameEn = "Ambient Focus & Isolation",
        bassStrength = 520,
        spatialStrength = 620,
        loudnessGainMb = 450,
        reverbPreset = PresetReverb.PRESET_NONE,
        ambientFocus = true,
    ),
    DEEP_SUB_BASS(
        id = "deep_sub_bass",
        displayNameAr = "جهير عميق فائق",
        displayNameEn = "Deep Sub-Bass",
        bassStrength = 850,
        spatialStrength = 300,
        loudnessGainMb = 350,
        reverbPreset = PresetReverb.PRESET_NONE,
        ambientFocus = false,
    ),
    VOCAL_PURE(
        id = "vocal_pure",
        displayNameAr = "إبراز الصوت والكلمات",
        displayNameEn = "Pure Vocal Focus",
        bassStrength = 180,
        spatialStrength = 450,
        loudnessGainMb = 380,
        reverbPreset = PresetReverb.PRESET_SMALLROOM,
        ambientFocus = true,
    ),
    NIGHT_SOFT(
        id = "night_soft",
        displayNameAr = "استماع ليلي هادئ",
        displayNameEn = "Night Comfort",
        bassStrength = 220,
        spatialStrength = 400,
        loudnessGainMb = 120,
        reverbPreset = PresetReverb.PRESET_SMALLROOM,
        ambientFocus = false,
    ),
    ;

    companion object {
        fun fromId(id: String?): ProAudioPreset =
            entries.firstOrNull { it.id == id } ?: OFF
    }
}

enum class ConnectedAudioDeviceType(
    val labelAr: String,
    val labelEn: String,
) {
    BLUETOOTH_HEADPHONES("سماعة بلوتوث", "Bluetooth Headphones"),
    WIRED_HEADPHONES("سماعة سلكية", "Wired Headphones"),
    USB_DAC("محول صوت USB DAC", "USB Hi-Res DAC"),
    SPEAKER("سماعة الهاتف", "Device Speaker"),
}

@Immutable
data class ProAudioConfig(
    val preset: ProAudioPreset = ProAudioPreset.OFF,
    val spatialStrength: Int = 0,
    val bassStrength: Int = 0,
    val loudnessGainMb: Int = 0,
    val ambientFocusEnabled: Boolean = false,
)

/**
 * Manages spatial surround, environmental isolation/ambient focus tuning,
 * loudness enhancement, and automatic headphone output detection.
 */
class ProAudioEngine {
    private var attachedSessionId: Int = 0
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var presetReverb: PresetReverb? = null

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId == 0 || audioSessionId == attachedSessionId) return
        release()
        attachedSessionId = audioSessionId
        bassBoost = runCatching { BassBoost(0, audioSessionId) }.getOrNull()
        virtualizer = runCatching { Virtualizer(0, audioSessionId) }.getOrNull()
        loudnessEnhancer = runCatching { LoudnessEnhancer(audioSessionId) }.getOrNull()
        presetReverb = runCatching { PresetReverb(0, audioSessionId) }.getOrNull()
    }

    fun applyConfig(config: ProAudioConfig) {
        val effectiveBass =
            if (config.ambientFocusEnabled) {
                (config.bassStrength + 140).coerceIn(0, 1000)
            } else {
                config.bassStrength.coerceIn(0, 1000)
            }

        val effectiveLoudness =
            if (config.ambientFocusEnabled) {
                (config.loudnessGainMb + 180).coerceIn(0, 900)
            } else {
                config.loudnessGainMb.coerceIn(0, 900)
            }

        runCatching {
            bassBoost?.apply {
                if (strengthSupported) setStrength(effectiveBass.toShort())
                enabled = effectiveBass > 0
            }
        }

        runCatching {
            virtualizer?.apply {
                if (strengthSupported) setStrength(config.spatialStrength.coerceIn(0, 1000).toShort())
                enabled = config.spatialStrength > 0
            }
        }

        runCatching {
            loudnessEnhancer?.apply {
                setTargetGain(effectiveLoudness)
                enabled = effectiveLoudness > 0
            }
        }

        runCatching {
            presetReverb?.apply {
                preset = config.preset.reverbPreset
                enabled = config.preset.reverbPreset != PresetReverb.PRESET_NONE
            }
        }
    }

    fun release() {
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        runCatching { presetReverb?.release() }
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
        presetReverb = null
        attachedSessionId = 0
    }

    companion object {
        fun detectOutputDevice(context: Context): ConnectedAudioDeviceType {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                ?: return ConnectedAudioDeviceType.SPEAKER
            val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            for (device in devices) {
                when (device.type) {
                    AudioDeviceInfo.TYPE_USB_HEADSET,
                    AudioDeviceInfo.TYPE_USB_DEVICE,
                    -> return ConnectedAudioDeviceType.USB_DAC

                    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                    AudioDeviceInfo.TYPE_BLE_HEADSET,
                    -> return ConnectedAudioDeviceType.BLUETOOTH_HEADPHONES

                    AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                    AudioDeviceInfo.TYPE_WIRED_HEADSET,
                    -> return ConnectedAudioDeviceType.WIRED_HEADPHONES
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
                ) {
                    return ConnectedAudioDeviceType.BLUETOOTH_HEADPHONES
                }
            }
            return ConnectedAudioDeviceType.SPEAKER
        }
    }
}
