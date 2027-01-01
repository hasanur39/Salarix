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
    const val AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L

    private val repoSegmentRegex = Regex("^[A-Za-z0-9_.-]+$")
    private val safeTagRegex = Regex("^[A-Za-z0-9._-]+$")
    private val embeddedVersionRegex = Regex("""(\d+(?:\.\d+)+)""")
    private val atomEntryRegex = Regex("""<entry\b[^>]*>(.*?)</entry>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val atomTitleRegex = Regex("""<title\b[^>]*>(.*?)</title>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val atomUpdatedRegex = Regex("""<(?:updated|published)\b[^>]*>(.*?)</(?:updated|published)>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val atomContentRegex = Regex("""<content\b[^>]*>(.*?)</content>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val atomLinkHrefRegex = Regex("""<link\b[^>]*href\s*=\s*"([^"]+/releases/tag/[^"]+)"[^>]*/?>""", RegexOption.IGNORE_CASE)
    private val htmlTagRegex = Regex("""<[^>]+>""")
    private const val MAX_RESPONSE_BYTES = 512 * 1024
    private const val MAX_REDIRECT_HOPS = 5

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val releaseAdapter by lazy { moshi.adapter(GitHubReleaseDto::class.java) }

    fun shouldAutoCheck(lastCheckedMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (lastCheckedMs <= 0L) return true
        if (nowMs < lastCheckedMs) return true
        return (nowMs - lastCheckedMs) >= AUTO_CHECK_INTERVAL_MS
    }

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

    fun buildReleaseInfoFromTag(
        repoSlug: String,
        tag: String,
        title: String = "",
        notes: String = "",
        publishedAt: String = ""
    ): GitHubReleaseInfo? {
        val cleanTag = tag.trim()
        if (cleanTag.isEmpty() || !safeTagRegex.matches(cleanTag)) return null
        val releasePageUrl = "https://github.com/$repoSlug/releases/tag/$cleanTag"
        val repoName = repoSlug.substringAfter('/').ifEmpty { "Salarix" }
        val apkUrl = "https://github.com/$repoSlug/releases/download/$cleanTag/${repoName}-${cleanTag}.apk"
        return GitHubReleaseInfo(
            tagName = cleanTag,
            versionName = normalizeVersionTag(cleanTag),
            releaseTitle = title.trim().ifEmpty { "$repoName $cleanTag" },
            releaseNotes = notes.trim(),
            downloadUrl = if (isTrustedGitHubHttpsUrl(apkUrl)) apkUrl else releasePageUrl,
            releasePageUrl = releasePageUrl,
            publishedAt = publishedAt.trim().take(10)
        )
    }

    fun parseLatestReleaseAtom(xmlText: String, repoSlug: String): GitHubReleaseInfo? {
        val entryBody = atomEntryRegex.find(xmlText)?.groupValues?.getOrNull(1) ?: return null
        val rawLink = atomLinkHrefRegex.find(entryBody)?.groupValues?.getOrNull(1)
            ?.let(::decodeXmlEntities)
            ?.trim()
            .orEmpty()
        val tag = rawLink.substringAfter("/releases/tag/", missingDelimiterValue = "")
            .substringBefore("?")
            .substringBefore("#")
            .trim('/')
        if (tag.isEmpty() || !safeTagRegex.matches(tag)) return null

        val title = atomTitleRegex.find(entryBody)?.groupValues?.getOrNull(1)
            ?.let(::decodeXmlEntities)
            ?.trim()
            .orEmpty()
        val published = atomUpdatedRegex.find(entryBody)?.groupValues?.getOrNull(1)
            ?.let(::decodeXmlEntities)
            ?.trim()
            .orEmpty()
        val notes = atomContentRegex.find(entryBody)?.groupValues?.getOrNull(1)
            ?.let(::decodeXmlEntities)
            ?.replace(Regex("""<br\s*/?>|</p>|</li>""", RegexOption.IGNORE_CASE), "\n")
            ?.replace(htmlTagRegex, "")
            ?.replace("&nbsp;", " ")
            ?.let(::decodeXmlEntities)
            ?.replace(Regex("""\n{3,}"""), "\n\n")
            ?.trim()
            .orEmpty()

        return buildReleaseInfoFromTag(
            repoSlug = repoSlug,
            tag = tag,
            title = title,
            notes = notes,
            publishedAt = published
        )
    }

    private fun decodeXmlEntities(text: String): String {
        return text
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
    }

    private sealed interface FetchResult {
        data class Ok(val body: String) : FetchResult
        data object NotFound : FetchResult
        data object RateLimited : FetchResult
        data object NetworkError : FetchResult
    }

    private fun fetchTextWithRedirects(
        startUrl: String,
        accept: String,
        currentVersion: String
    ): FetchResult {
        var currentUrl = startUrl
        var hops = 0
        while (hops <= MAX_REDIRECT_HOPS) {
            if (!isTrustedGitHubHttpsUrl(currentUrl)) return FetchResult.NetworkError
            var conn: HttpURLConnection? = null
            try {
                conn = (URI(currentUrl).toURL().openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 9000
                    readTimeout = 9000
                    useCaches = false
                    setRequestProperty("Accept", accept)
                    setRequestProperty("Cache-Control", "no-cache")
                    setRequestProperty("User-Agent", "Salarix-Android/$currentVersion")
                }
                val code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val location = conn.getHeaderField("Location").orEmpty().trim()
                    if (location.isEmpty()) return FetchResult.NetworkError
                    currentUrl = if (location.startsWith("/")) {
                        URI(currentUrl).resolve(location).toString()
                    } else {
                        location
                    }
                    hops++
                    continue
                }
                return when (code) {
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
                                if (total > MAX_RESPONSE_BYTES) return FetchResult.NetworkError
                                sb.append(buf, 0, read)
                            }
                            sb.toString()
                        } ?: return FetchResult.NetworkError
                        FetchResult.Ok(body)
                    }
                    HttpURLConnection.HTTP_NOT_FOUND -> FetchResult.NotFound
                    HttpURLConnection.HTTP_FORBIDDEN, 429 -> FetchResult.RateLimited
                    else -> FetchResult.NetworkError
                }
            } catch (_: java.io.IOException) {
                return FetchResult.NetworkError
            } catch (_: Exception) {
                return FetchResult.NetworkError
            } finally {
                conn?.disconnect()
            }
        }
        return FetchResult.NetworkError
    }

    private fun resolveLatestReleaseFromRedirect(
        repoSlug: String,
        currentVersion: String
    ): FetchResult {
        val url = "https://github.com/$repoSlug/releases/latest"
        var conn: HttpURLConnection? = null
        return try {
            conn = (URI(url).toURL().openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                instanceFollowRedirects = false
                connectTimeout = 9000
                readTimeout = 9000
                useCaches = false
                setRequestProperty("User-Agent", "Salarix-Android/$currentVersion")
            }
            val code = conn.responseCode
            when {
                code in listOf(301, 302, 303, 307, 308) -> {
                    val location = conn.getHeaderField("Location").orEmpty().trim()
                    if (location.contains("/releases/tag/")) {
                        FetchResult.Ok(location)
                    } else {
                        FetchResult.NotFound
                    }
                }
                code == HttpURLConnection.HTTP_NOT_FOUND -> FetchResult.NotFound
                code == HttpURLConnection.HTTP_FORBIDDEN || code == 429 -> FetchResult.RateLimited
                else -> FetchResult.NetworkError
            }
        } catch (_: Exception) {
            FetchResult.NetworkError
        } finally {
            conn?.disconnect()
        }
    }

    private fun toStatus(currentVersion: String, release: GitHubReleaseInfo): UpdateCheckStatus {
        return if (isRemoteVersionNewer(currentVersion, release.tagName)) {
            UpdateCheckStatus.UpdateAvailable(currentVersion = currentVersion, release = release)
        } else {
            UpdateCheckStatus.UpToDate(currentVersion = currentVersion)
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

        var sawNotFound = false
        var sawRateLimit = false

        // 1) Primary: Static update.json release asset (no GitHub REST API 60/hr limit)
        val staticJsonUrl = "https://github.com/$slug/releases/latest/download/update.json"
        when (val res = fetchTextWithRedirects(staticJsonUrl, "application/json", currentVersion)) {
            is FetchResult.Ok -> {
                val parsed = parseLatestReleaseJson(res.body, slug)
                if (parsed != null) return@withContext toStatus(currentVersion, parsed)
            }
            FetchResult.NotFound -> sawNotFound = true
            FetchResult.RateLimited -> sawRateLimit = true
            FetchResult.NetworkError -> Unit
        }

        // 2) Fallback: Public releases.atom feed (no REST API limit; works on older releases too)
        val atomUrl = "https://github.com/$slug/releases.atom"
        when (val res = fetchTextWithRedirects(atomUrl, "application/atom+xml, application/xml, text/xml", currentVersion)) {
            is FetchResult.Ok -> {
                val parsed = parseLatestReleaseAtom(res.body, slug)
                if (parsed != null) return@withContext toStatus(currentVersion, parsed)
                sawNotFound = true
            }
            FetchResult.NotFound -> sawNotFound = true
            FetchResult.RateLimited -> sawRateLimit = true
            FetchResult.NetworkError -> Unit
        }

        // 3) Fallback: /releases/latest HTTP redirect header (no REST API limit)
        when (val res = resolveLatestReleaseFromRedirect(slug, currentVersion)) {
            is FetchResult.Ok -> {
                val tag = res.body.substringAfter("/releases/tag/", missingDelimiterValue = "")
                    .substringBefore("?")
                    .substringBefore("#")
                    .trim('/')
                val parsed = buildReleaseInfoFromTag(slug, tag)
                if (parsed != null) return@withContext toStatus(currentVersion, parsed)
            }
            FetchResult.NotFound -> sawNotFound = true
            FetchResult.RateLimited -> sawRateLimit = true
            FetchResult.NetworkError -> Unit
        }

        when {
            sawNotFound && !sawRateLimit -> UpdateCheckStatus.Error(UpdateErrorReason.NOT_FOUND)
            sawRateLimit -> UpdateCheckStatus.Error(UpdateErrorReason.RATE_LIMITED)
            else -> UpdateCheckStatus.Error(UpdateErrorReason.NETWORK)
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
