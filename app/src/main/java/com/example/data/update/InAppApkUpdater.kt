package com.example.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI

enum class ApkDownloadError {
    INVALID_URL,
    NOT_DIRECT_APK,
    NETWORK,
    TOO_LARGE,
    INVALID_APK,
    PACKAGE_MISMATCH,
    INSTALLER_ERROR
}

@Immutable
sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(
        val tagName: String,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadState {
        val progress: Float?
            get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null
    }
    data class ReadyToInstall(val tagName: String, val file: File) : ApkDownloadState
    data class NeedsInstallPermission(val tagName: String, val file: File) : ApkDownloadState
    data class Failed(val tagName: String, val reason: ApkDownloadError) : ApkDownloadState
}

object InAppApkUpdater {

    private const val UPDATES_DIR_NAME = "updates"
    private const val MAX_APK_BYTES = 150L * 1024L * 1024L
    private const val MIN_APK_BYTES = 100L * 1024L
    private const val MAX_REDIRECT_HOPS = 5
    private const val BUFFER_BYTES = 16 * 1024
    private const val PROGRESS_UPDATE_INTERVAL_MS = 120L

    private fun updatesDir(context: Context): File {
        return File(context.cacheDir, UPDATES_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    fun isDirectApkUrl(rawUrl: String): Boolean {
        if (!AppUpdateChecker.isTrustedGitHubHttpsUrl(rawUrl)) return false
        return try {
            val path = URI(rawUrl.trim()).path.orEmpty()
            path.endsWith(".apk", ignoreCase = true)
        } catch (_: Exception) {
            false
        }
    }

    fun cleanupOldApks(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, UPDATES_DIR_NAME)
            if (dir.exists()) {
                dir.listFiles()?.forEach { file ->
                    if (file.isFile && (file.name.endsWith(".apk", true) || file.name.endsWith(".part", true))) {
                        file.delete()
                    }
                }
            }
        }
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()
    }

    fun openInstallPermissionSettings(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || !apkFile.isFile) return false
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun safeFileTag(tag: String): String {
        val cleaned = tag.replace(Regex("[^A-Za-z0-9._-]"), "_").take(40)
        return cleaned.ifEmpty { "latest" }
    }

    private fun hasZipHeader(file: File): Boolean {
        return runCatching {
            FileInputStream(file).use { fis ->
                val sig = ByteArray(2)
                fis.read(sig) == 2 && sig[0] == 0x50.toByte() && sig[1] == 0x4B.toByte()
            }
        }.getOrDefault(false)
    }

    private fun validateDownloadedApk(context: Context, file: File): ApkDownloadError? {
        if (!file.exists() || file.length() < MIN_APK_BYTES) return ApkDownloadError.INVALID_APK
        if (file.length() > MAX_APK_BYTES) return ApkDownloadError.TOO_LARGE
        if (!hasZipHeader(file)) return ApkDownloadError.INVALID_APK

        val pm = context.packageManager
        val archiveInfo = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(file.absolutePath, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(file.absolutePath, 0)
            }
        } catch (_: Exception) {
            null
        } ?: return ApkDownloadError.INVALID_APK

        if (archiveInfo.packageName != context.packageName) {
            return ApkDownloadError.PACKAGE_MISMATCH
        }
        return null
    }

    suspend fun downloadApk(
        context: Context,
        release: GitHubReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val rawUrl = release.downloadUrl.trim()
        if (!AppUpdateChecker.isTrustedGitHubHttpsUrl(rawUrl)) {
            return@withContext Result.failure(ApkDownloadException(ApkDownloadError.INVALID_URL))
        }
        if (!isDirectApkUrl(rawUrl)) {
            return@withContext Result.failure(ApkDownloadException(ApkDownloadError.NOT_DIRECT_APK))
        }

        val dir = updatesDir(context)
        val finalFile = File(dir, "Salarix-${safeFileTag(release.tagName)}.apk")
        val tempFile = File(dir, "Salarix-update.apk.part")
        if (tempFile.exists()) tempFile.delete()

        var currentUrl = rawUrl
        var hops = 0
        try {
            while (hops <= MAX_REDIRECT_HOPS) {
                currentCoroutineContext().ensureActive()
                if (!AppUpdateChecker.isTrustedGitHubHttpsUrl(currentUrl)) {
                    return@withContext Result.failure(ApkDownloadException(ApkDownloadError.INVALID_URL))
                }
                var conn: HttpURLConnection? = null
                try {
                    conn = (URI(currentUrl).toURL().openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        instanceFollowRedirects = false
                        connectTimeout = 15000
                        readTimeout = 30000
                        useCaches = false
                        setRequestProperty("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
                        setRequestProperty("User-Agent", "Salarix-Android-Updater")
                    }
                    val code = conn.responseCode
                    if (code in listOf(301, 302, 303, 307, 308)) {
                        val location = conn.getHeaderField("Location").orEmpty().trim()
                        if (location.isEmpty()) {
                            return@withContext Result.failure(ApkDownloadException(ApkDownloadError.NETWORK))
                        }
                        currentUrl = if (location.startsWith("/")) {
                            URI(currentUrl).resolve(location).toString()
                        } else {
                            location
                        }
                        hops++
                        continue
                    }

                    if (code != HttpURLConnection.HTTP_OK) {
                        return@withContext Result.failure(ApkDownloadException(ApkDownloadError.NETWORK))
                    }

                    val contentLength = conn.contentLengthLong.takeIf { it > 0L } ?: -1L
                    if (contentLength > MAX_APK_BYTES) {
                        return@withContext Result.failure(ApkDownloadException(ApkDownloadError.TOO_LARGE))
                    }

                    var downloaded = 0L
                    var lastEmitMs = 0L
                    onProgress(0L, contentLength)

                    BufferedInputStream(conn.inputStream, BUFFER_BYTES).use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buf = ByteArray(BUFFER_BYTES)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = input.read(buf)
                                if (read == -1) break
                                downloaded += read
                                if (downloaded > MAX_APK_BYTES) {
                                    throw ApkDownloadException(ApkDownloadError.TOO_LARGE)
                                }
                                output.write(buf, 0, read)
                                val now = System.currentTimeMillis()
                                if (now - lastEmitMs >= PROGRESS_UPDATE_INTERVAL_MS || (contentLength > 0 && downloaded >= contentLength)) {
                                    lastEmitMs = now
                                    onProgress(downloaded, contentLength)
                                }
                            }
                            output.flush()
                        }
                    }

                    val validationError = validateDownloadedApk(context, tempFile)
                    if (validationError != null) {
                        tempFile.delete()
                        return@withContext Result.failure(ApkDownloadException(validationError))
                    }

                    if (finalFile.exists()) finalFile.delete()
                    if (!tempFile.renameTo(finalFile)) {
                        tempFile.copyTo(finalFile, overwrite = true)
                        tempFile.delete()
                    }
                    onProgress(finalFile.length(), finalFile.length())
                    return@withContext Result.success(finalFile)
                } finally {
                    conn?.disconnect()
                }
            }
            Result.failure(ApkDownloadException(ApkDownloadError.NETWORK))
        } catch (ce: CancellationException) {
            tempFile.delete()
            throw ce
        } catch (ade: ApkDownloadException) {
            tempFile.delete()
            Result.failure(ade)
        } catch (_: Exception) {
            tempFile.delete()
            Result.failure(ApkDownloadException(ApkDownloadError.NETWORK))
        }
    }
}

class ApkDownloadException(val reason: ApkDownloadError) : Exception(reason.name)
