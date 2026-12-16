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
import androidx.compose.runtime.Immutable

@Immutable
data class HeadphoneAutoEqProfile(
    val id: String,
    val modelName: String,
    val brand: String,
    val matchKeywords: List<String>,
    val targetCurveSummary: String,
    /** 5-band standard EQ offsets in millibels (60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz). */
    val bandLevelsMb: List<Int>,
    val recommendedBassBoost: Int,
    val recommendedSpatial: Int,
    val recommendedLoudnessMb: Int,
)

/**
 * Curated AutoEQ headphone compensation profiles modeled around Harman IE/OE targets,
 * with automatic connected Bluetooth/USB headphone detection.
 */
object HeadphoneAutoEqDatabase {
    val profiles: List<HeadphoneAutoEqProfile> =
        listOf(
            HeadphoneAutoEqProfile(
                id = "airpods_pro_2",
                modelName = "Apple AirPods Pro (2nd Gen)",
                brand = "Apple",
                matchKeywords = listOf("airpods pro", "airpods"),
                targetCurveSummary = "Harman Balanced • Tight Sub-Bass & Airy Highs",
                bandLevelsMb = listOf(180, -120, 80, 150, 220),
                recommendedBassBoost = 240,
                recommendedSpatial = 550,
                recommendedLoudnessMb = 180,
            ),
            HeadphoneAutoEqProfile(
                id = "airpods_max",
                modelName = "Apple AirPods Max",
                brand = "Apple",
                matchKeywords = listOf("airpods max"),
                targetCurveSummary = "Studio Reference • Open Upper-Midrange",
                bandLevelsMb = listOf(120, -80, 160, 240, 140),
                recommendedBassBoost = 180,
                recommendedSpatial = 680,
                recommendedLoudnessMb = 150,
            ),
            HeadphoneAutoEqProfile(
                id = "sony_wh1000xm5",
                modelName = "Sony WH-1000XM5",
                brand = "Sony",
                matchKeywords = listOf("wh-1000xm5", "1000xm5", "xm5"),
                targetCurveSummary = "De-Mudded Bass • Crisp Vocal Presence",
                bandLevelsMb = listOf(-220, -280, 140, 260, 180),
                recommendedBassBoost = 120,
                recommendedSpatial = 520,
                recommendedLoudnessMb = 200,
            ),
            HeadphoneAutoEqProfile(
                id = "sony_wh1000xm4",
                modelName = "Sony WH-1000XM4",
                brand = "Sony",
                matchKeywords = listOf("wh-1000xm4", "1000xm4", "xm4"),
                targetCurveSummary = "Clean Low-Mids • Enhanced Treble Detail",
                bandLevelsMb = listOf(-260, -320, 180, 280, 200),
                recommendedBassBoost = 100,
                recommendedSpatial = 500,
                recommendedLoudnessMb = 200,
            ),
            HeadphoneAutoEqProfile(
                id = "sony_wf1000xm5",
                modelName = "Sony WF-1000XM5",
                brand = "Sony",
                matchKeywords = listOf("wf-1000xm5"),
                targetCurveSummary = "Neutral Clarity • Balanced Stage",
                bandLevelsMb = listOf(-100, -140, 100, 240, 260),
                recommendedBassBoost = 180,
                recommendedSpatial = 480,
                recommendedLoudnessMb = 180,
            ),
            HeadphoneAutoEqProfile(
                id = "galaxy_buds2_pro",
                modelName = "Samsung Galaxy Buds2 Pro / Buds3 Pro",
                brand = "Samsung",
                matchKeywords = listOf("galaxy buds", "buds2 pro", "buds3 pro", "buds pro"),
                targetCurveSummary = "Smooth Treble • Warm Natural Vocals",
                bandLevelsMb = listOf(80, -100, 60, -120, 140),
                recommendedBassBoost = 220,
                recommendedSpatial = 580,
                recommendedLoudnessMb = 160,
            ),
            HeadphoneAutoEqProfile(
                id = "bose_qc_ultra",
                modelName = "Bose QuietComfort Ultra / QC45",
                brand = "Bose",
                matchKeywords = listOf("bose", "qc ultra", "quietcomfort", "qc45"),
                targetCurveSummary = "Balanced Midrange • Controlled Highs",
                bandLevelsMb = listOf(140, -160, 120, 180, -80),
                recommendedBassBoost = 200,
                recommendedSpatial = 640,
                recommendedLoudnessMb = 180,
            ),
            HeadphoneAutoEqProfile(
                id = "sennheiser_momentum_4",
                modelName = "Sennheiser Momentum 4",
                brand = "Sennheiser",
                matchKeywords = listOf("momentum 4", "sennheiser", "hd 600", "hd600"),
                targetCurveSummary = "Audiophile Neutral • Refined Sub-Bass",
                bandLevelsMb = listOf(-140, -120, 120, 160, 120),
                recommendedBassBoost = 150,
                recommendedSpatial = 600,
                recommendedLoudnessMb = 150,
            ),
            HeadphoneAutoEqProfile(
                id = "jbl_tour_tune",
                modelName = "JBL Tour / Tune / Live Series",
                brand = "JBL",
                matchKeywords = listOf("jbl", "tour one", "tune", "live pro"),
                targetCurveSummary = "Tight Punchy Bass • Clear Vocals",
                bandLevelsMb = listOf(-180, -140, 160, 200, 150),
                recommendedBassBoost = 180,
                recommendedSpatial = 460,
                recommendedLoudnessMb = 190,
            ),
            HeadphoneAutoEqProfile(
                id = "nothing_ear",
                modelName = "Nothing Ear / Ear (2)",
                brand = "Nothing",
                matchKeywords = listOf("nothing ear", "ear (2)", "cmf buds"),
                targetCurveSummary = "Crisp Detail • Balanced Low End",
                bandLevelsMb = listOf(120, -160, 100, 140, 160),
                recommendedBassBoost = 200,
                recommendedSpatial = 500,
                recommendedLoudnessMb = 180,
            ),
            HeadphoneAutoEqProfile(
                id = "beats_studio_pro",
                modelName = "Beats Studio Pro / Fit Pro",
                brand = "Beats",
                matchKeywords = listOf("beats", "studio pro", "fit pro", "solo"),
                targetCurveSummary = "Balanced Studio • Controlled Bass",
                bandLevelsMb = listOf(-120, -180, 140, 220, 160),
                recommendedBassBoost = 160,
                recommendedSpatial = 540,
                recommendedLoudnessMb = 180,
            ),
            HeadphoneAutoEqProfile(
                id = "huawei_freebuds",
                modelName = "HUAWEI FreeBuds Pro Series",
                brand = "HUAWEI",
                matchKeywords = listOf("freebuds", "huawei"),
                targetCurveSummary = "Wide Stage • Natural Vocals",
                bandLevelsMb = listOf(100, -120, 120, 180, 140),
                recommendedBassBoost = 200,
                recommendedSpatial = 520,
                recommendedLoudnessMb = 180,
            ),
        )

    fun findById(id: String?): HeadphoneAutoEqProfile? =
        profiles.firstOrNull { it.id == id }

    /**
     * Inspects active output audio devices (Bluetooth A2DP / BLE / USB) and attempts
     * to match the product name against the curated AutoEQ database.
     */
    fun detectMatchingProfile(context: Context): Pair<String?, HeadphoneAutoEqProfile?> {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return null to null
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val externalDevice =
            devices.firstOrNull {
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
            } ?: return null to null

        val rawName = externalDevice.productName?.toString()?.trim().orEmpty()
        val normalized = rawName.lowercase()
        val matched =
            profiles.firstOrNull { profile ->
                profile.matchKeywords.any { keyword -> normalized.contains(keyword) }
            }
        return rawName.ifBlank { null } to matched
    }
}
