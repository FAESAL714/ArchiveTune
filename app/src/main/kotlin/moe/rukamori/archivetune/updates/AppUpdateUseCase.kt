/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package moe.rukamori.archivetune.updates

import moe.rukamori.archivetune.BuildConfig
import moe.rukamori.archivetune.utils.AppUpdateInstaller
import moe.rukamori.archivetune.utils.Updater
import java.io.File
import javax.inject.Inject

data class AppUpdateRelease(
    val version: String,
    val notes: String?,
    val publishedAt: String,
    val downloadSizeBytes: Long?,
    val downloadUrl: String,
    val isUpdateAvailable: Boolean,
    val isMandatory: Boolean,
    val canInstallInApp: Boolean,
)

class AppUpdateUseCase @Inject constructor(
    private val repository: AppUpdateRepository,
) {
    suspend fun check(forceRefresh: Boolean): AppUpdateRelease? {
        return null
    }


    suspend fun download(release: AppUpdateRelease, onProgress: (AppUpdateInstaller.Progress) -> Unit): File {
        check(release.isUpdateAvailable && release.canInstallInApp) { "Release cannot be installed in app" }
        return repository.download(release.downloadUrl, onProgress)
    }
}
