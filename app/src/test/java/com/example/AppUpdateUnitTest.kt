package com.example

import com.example.data.update.AppUpdateChecker
import com.example.data.update.InAppApkUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateUnitTest {

    @Test
    fun shouldAutoCheck_respects24HourCooldown() {
        val now = 1_800_000_000_000L
        assertTrue(AppUpdateChecker.shouldAutoCheck(0L, now))
        assertFalse(AppUpdateChecker.shouldAutoCheck(now - (23L * 60 * 60 * 1000), now))
        assertTrue(AppUpdateChecker.shouldAutoCheck(now - AppUpdateChecker.AUTO_CHECK_INTERVAL_MS, now))
        assertTrue(AppUpdateChecker.shouldAutoCheck(now - (25L * 60 * 60 * 1000), now))
        assertTrue(AppUpdateChecker.shouldAutoCheck(now + 10_000L, now))
    }

    @Test
    fun parseLatestReleaseAtom_extractsLatestReleaseAndDirectApkUrl() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>Release notes from Salarix</title>
              <entry>
                <id>tag:github.com,2008:Repository/123/v1.0.9</id>
                <updated>2026-12-31T10:20:30Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/hasanur39/Salarix/releases/tag/v1.0.9"/>
                <title>Salarix v1.0.9</title>
                <content type="html">&lt;p&gt;Bug fixes &amp;amp; faster updates&lt;/p&gt;</content>
              </entry>
              <entry>
                <updated>2026-12-30T10:00:00Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/hasanur39/Salarix/releases/tag/v1.0.8"/>
                <title>Salarix v1.0.8</title>
              </entry>
            </feed>
        """.trimIndent()

        val release = AppUpdateChecker.parseLatestReleaseAtom(xml, "hasanur39/Salarix")
        assertNotNull(release)
        assertEquals("v1.0.9", release?.tagName)
        assertEquals("1.0.9", release?.versionName)
        assertEquals("Salarix v1.0.9", release?.releaseTitle)
        assertEquals("2026-12-31", release?.publishedAt)
        assertEquals("Bug fixes & faster updates", release?.releaseNotes)
        assertEquals(
            "https://github.com/hasanur39/Salarix/releases/download/v1.0.9/Salarix-v1.0.9.apk",
            release?.downloadUrl
        )
        assertEquals(
            "https://github.com/hasanur39/Salarix/releases/tag/v1.0.9",
            release?.releasePageUrl
        )
    }

    @Test
    fun buildReleaseInfoFromTag_rejectsUnsafeTags() {
        assertNull(AppUpdateChecker.buildReleaseInfoFromTag("hasanur39/Salarix", "../evil"))
        assertNull(AppUpdateChecker.buildReleaseInfoFromTag("hasanur39/Salarix", "v1.0/bad"))
        assertNull(AppUpdateChecker.buildReleaseInfoFromTag("hasanur39/Salarix", "  "))
    }

    @Test
    fun isDirectApkUrl_validatesTrustedDirectApkOnly() {
        assertTrue(
            InAppApkUpdater.isDirectApkUrl(
                "https://github.com/hasanur39/Salarix/releases/download/v1.0.9/Salarix-v1.0.9.apk"
            )
        )
        assertTrue(
            InAppApkUpdater.isDirectApkUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/123/Salarix.apk?token=abc"
            )
        )
        assertFalse(
            InAppApkUpdater.isDirectApkUrl(
                "https://github.com/hasanur39/Salarix/releases/tag/v1.0.9"
            )
        )
        assertFalse(
            InAppApkUpdater.isDirectApkUrl(
                "http://github.com/hasanur39/Salarix/releases/download/v1.0.9/Salarix.apk"
            )
        )
        assertFalse(
            InAppApkUpdater.isDirectApkUrl(
                "https://evil.example/Salarix.apk"
            )
        )
    }
}
