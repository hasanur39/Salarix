package com.example.data.update

import androidx.compose.runtime.Immutable
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI

@Immutable
data class GitHubReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val publishedAt: String
)

enum class UpdateErrorReason {
    INVALID_REPO,
    NOT_FOUND,
    NETWORK,
    RATE_LIMITED,
    UNKNOWN
}

@Immutable
sealed interface UpdateCheckStatus {
    data object Idle : UpdateCheckStatus
    data object Checking : UpdateCheckStatus
    data object NeedsRepoSetup : UpdateCheckStatus
    data class UpToDate(val currentVersion: String) : UpdateCheckStatus
    data class UpdateAvailable(
        val currentVersion: String,
        val release: GitHubReleaseInfo
    ) : UpdateCheckStatus
    data class Error(val reason: UpdateErrorReason) : UpdateCheckStatus
}

@JsonClass(generateAdapter = true)
data class GitHubReleaseAssetDto(
    val name: String = "",
    @Json(name = "browser_download_url") val browserDownloadUrl: String = ""
)

@JsonClass(generateAdapter = true)
data class GitHubReleaseDto(
    @Json(name = "tag_name") val tagName: String = "",
    val name: String? = null,
    val body: String? = null,
    @Json(name = "html_url") val htmlUrl: String = "",
    @Json(name = "published_at") val publishedAt: String? = null,
    val assets: List<GitHubReleaseAssetDto> = emptyList()
)

object AppUpdateChecker {

    const val DEFAULT_GITHUB_REPO = "hasanur39/Salarix"

    private val repoSegmentRegex = Regex("^[A-Za-z0-9_.-]+$")
    private val embeddedVersionRegex = Regex("""(\d+(?:\.\d+)+)""")
    private const val MAX_RESPONSE_BYTES = 512 * 1024

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val releaseAdapter by lazy { moshi.adapter(GitHubReleaseDto::class.java) }

    fun normalizeGitHubRepo(raw: String): String? {
        var cleaned = raw.trim()
        if (cleaned.isEmpty()) return null

        cleaned = cleaned
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")

        if (cleaned.startsWith("github.com/", ignoreCase = true)) {
            cleaned = cleaned.substring("github.com/".length)
        } else if (cleaned.contains("://") || cleaned.contains(" ")) {
            return null
        }

        cleaned = cleaned
            .substringBefore("?")
            .substringBefore("#")
            .trim('/')

        val parts = cleaned.split('/').filter { it.isNotEmpty() }
        if (parts.size < 2) return null

        val owner = parts[0]
        val repo = parts[1].removeSuffix(".git")
        if (!isValidGitHubSegment(owner, allowDots = false) || !isValidGitHubSegment(repo, allowDots = true)) {
            return null
        }
        return "$owner/$repo"
    }

    private fun isValidGitHubSegment(segment: String, allowDots: Boolean): Boolean {
        if (segment.isEmpty() || segment == "." || segment == "..") return false
        if (segment.contains("..") || segment.startsWith(".") || segment.endsWith(".")) return false
        if (segment.startsWith("-") || segment.endsWith("-")) return false
        if (!allowDots && segment.contains(".")) return false
        return repoSegmentRegex.matches(segment)
    }

    fun normalizeVersionTag(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V")
    }

    fun parseVersionParts(raw: String): List<Long>? {
        val trimmed = normalizeVersionTag(raw)
        if (trimmed.isEmpty()) return null

        val directCandidate = trimmed.substringBefore("-").substringBefore("+")
        val directParts = directCandidate.split('.')
        if (directParts.isNotEmpty() && directParts.all { it.isNotEmpty() && it.all(Char::isDigit) }) {
            return directParts.mapNotNull { it.toLongOrNull() }
        }

        val match = embeddedVersionRegex.find(trimmed)?.groupValues?.getOrNull(1) ?: return null
        return match.split('.').mapNotNull { it.toLongOrNull() }.takeIf { it.isNotEmpty() }
    }

    fun isRemoteVersionNewer(currentVersion: String, remoteTag: String): Boolean {
        val currentParts = parseVersionParts(currentVersion) ?: return false
        val remoteParts = parseVersionParts(remoteTag) ?: return false
        val maxLen = maxOf(currentParts.size, remoteParts.size)
        for (i in 0 until maxLen) {
            val cur = currentParts.getOrElse(i) { 0L }
            val rem = remoteParts.getOrElse(i) { 0L }
            if (rem > cur) return true
            if (rem < cur) return false
        }
        return false
    }

    fun parseLatestReleaseJson(jsonText: String, repoSlug: String): GitHubReleaseInfo? {
        return try {
            val dto = releaseAdapter.fromJson(jsonText) ?: return null
            val tag = dto.tagName.trim()
            if (tag.isEmpty()) return null

            val title = dto.name.orEmpty().trim().ifEmpty { tag }
            val notes = dto.body.orEmpty().trim()
            val htmlUrl = dto.htmlUrl.trim()
                .takeIf { isTrustedGitHubHttpsUrl(it) }
                ?: "https://github.com/$repoSlug/releases/latest"
            val publishedAt = dto.publishedAt.orEmpty().trim().take(10)

            val apkDownloadUrl = dto.assets.firstOrNull { asset ->
                asset.name.endsWith(".apk", ignoreCase = true) &&
                    isTrustedGitHubHttpsUrl(asset.browserDownloadUrl)
            }?.browserDownloadUrl?.trim()

            GitHubReleaseInfo(
                tagName = tag,
                versionName = normalizeVersionTag(tag),
                releaseTitle = title,
                releaseNotes = notes,
                downloadUrl = apkDownloadUrl ?: htmlUrl,
                releasePageUrl = htmlUrl,
                publishedAt = publishedAt
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun checkLatestRelease(
        repoInput: String,
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckStatus = withContext(Dispatchers.IO) {
        if (repoInput.isBlank()) {
            return@withContext UpdateCheckStatus.NeedsRepoSetup
        }
        val slug = normalizeGitHubRepo(repoInput)
            ?: return@withContext UpdateCheckStatus.Error(UpdateErrorReason.INVALID_REPO)

        var conn: HttpURLConnection? = null
        try {
            val url = URI("https://api.github.com/repos/$slug/releases/latest").toURL()
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "Salarix-Android/$currentVersion")
            }

            var code = conn.responseCode
            var hops = 0
            while (code in listOf(301, 302, 303, 307, 308) && hops < 3) {
                val location = conn?.getHeaderField("Location").orEmpty().trim()
                conn?.disconnect()
                if (!isTrustedGitHubHttpsUrl(location)) {
                    return@withContext UpdateCheckStatus.Error(UpdateErrorReason.NETWORK)
                }
                val redirectUrl = URI(location).toURL()
                conn = (redirectUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                    setRequestProperty("User-Agent", "Salarix-Android/$currentVersion")
                }
                code = conn.responseCode
                hops++
            }

            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val body = conn.inputStream?.use { stream ->
                        val reader = BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
                        val sb = StringBuilder()
                        val buf = CharArray(4096)
                        var total = 0
                        while (true) {
                            val read = reader.read(buf)
                            if (read == -1) break
                            total += read
                            if (total > MAX_RESPONSE_BYTES) {
                                return@withContext UpdateCheckStatus.Error(UpdateErrorReason.NETWORK)
                            }
                            sb.append(buf, 0, read)
                        }
                        sb.toString()
                    } ?: return@withContext UpdateCheckStatus.Error(UpdateErrorReason.NETWORK)
                    val release = parseLatestReleaseJson(body, slug)
                        ?: return@withContext UpdateCheckStatus.Error(UpdateErrorReason.NOT_FOUND)
                    if (isRemoteVersionNewer(currentVersion, release.tagName)) {
                        UpdateCheckStatus.UpdateAvailable(currentVersion = currentVersion, release = release)
                    } else {
                        UpdateCheckStatus.UpToDate(currentVersion = currentVersion)
                    }
                }
                HttpURLConnection.HTTP_NOT_FOUND -> UpdateCheckStatus.Error(UpdateErrorReason.NOT_FOUND)
                HttpURLConnection.HTTP_FORBIDDEN, 429 -> UpdateCheckStatus.Error(UpdateErrorReason.RATE_LIMITED)
                else -> UpdateCheckStatus.Error(UpdateErrorReason.NETWORK)
            }
        } catch (_: java.io.IOException) {
            UpdateCheckStatus.Error(UpdateErrorReason.NETWORK)
        } catch (_: Exception) {
            UpdateCheckStatus.Error(UpdateErrorReason.UNKNOWN)
        } finally {
            conn?.disconnect()
        }
    }

    private val ALLOWED_GITHUB_HOSTS = setOf(
        "api.github.com",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    fun isTrustedGitHubHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() || it.code < 0x20 || it.code == 0x7F }) {
            return false
        }
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            val port = uri.port
            scheme == "https" &&
                uri.rawUserInfo == null &&
                (port == -1 || port == 443) &&
                host in ALLOWED_GITHUB_HOSTS
        } catch (_: Exception) {
            false
        }
    }
}
