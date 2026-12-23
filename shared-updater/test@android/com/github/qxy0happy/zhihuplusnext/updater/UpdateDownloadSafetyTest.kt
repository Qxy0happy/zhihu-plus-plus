/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.qxy0happy.zhihuplusnext.updater

import com.github.qxy0happy.zhihuplusnext.util.DisplayFailure
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.fail

class UpdateDownloadSafetyTest {
    private val officialAsset = GithubAsset(
        name = "zhihu++-next-full.apk",
        contentType = "application/octet-stream",
        browserDownloadUrl = "https://github.com/Qxy0happy/zhihu-plus-plus-next/releases/download/v2.0.0/zhihu%2B%2B-next-full.apk",
        size = 8,
        digest = "sha256:" + "0".repeat(64),
    )

    @Test
    fun assetFromAnotherRepositoryNeverStartsDownloading() = runTest {
        val untrusted = officialAsset.copy(browserDownloadUrl = officialAsset.browserDownloadUrl.replace("/Qxy0happy/", "/unrelated-owner/"))
        assertFailsWith<DisplayFailure> { GithubRelease(assets = listOf(untrusted)).requireAndroidAsset() }

        val upstream = officialAsset.copy(browserDownloadUrl = officialAsset.browserDownloadUrl.replace("/Qxy0happy/", "/zly2006/"))
        assertFailsWith<DisplayFailure> { GithubRelease(assets = listOf(upstream)).requireAndroidAsset() }

        val client = HttpClient(MockEngine) {
            engine { addHandler { fail("Untrusted asset made an HTTP request") } }
        }
        try {
            assertFailsWith<IllegalArgumentException> {
                downloadReleaseAsset(client, untrusted) { _, _ -> fail("Untrusted asset wrote bytes") }
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun assetWithoutDigestNeverStartsDownloading() = runTest {
        val unsigned = officialAsset.copy(digest = null)
        assertFailsWith<DisplayFailure> { GithubRelease(assets = listOf(unsigned)).requireAndroidAsset() }

        val client = HttpClient(MockEngine) {
            engine { addHandler { fail("Digest-less asset made an HTTP request") } }
        }
        try {
            assertFailsWith<IllegalArgumentException> {
                downloadReleaseAsset(client, unsigned) { _, _ -> fail("Digest-less asset wrote bytes") }
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun liteAssetCannotSatisfyFullUpdate() = runTest {
        val liteAsset = officialAsset.copy(
            name = "zhihu++-next-lite.apk",
            browserDownloadUrl = "https://github.com/Qxy0happy/zhihu-plus-plus-next/releases/download/v2.0.0/zhihu%2B%2B-next-lite.apk",
        )
        assertFailsWith<DisplayFailure> { GithubRelease(assets = listOf(liteAsset)).requireAndroidAsset() }
    }

    @Test
    fun quarkLinkInReleaseNotesCannotSatisfyUpdate() = runTest {
        val release = GithubRelease(body = "下载：https://pan.quark.cn/s/abc123")
        assertFailsWith<DisplayFailure> { release.requireAndroidAsset() }
    }

    @Test
    fun truncatedAssetCannotCompleteDownload() = runTest {
        val partial = "partial"
        val client = HttpClient(MockEngine) {
            engine {
                addHandler { respond(partial, headers = headersOf(HttpHeaders.ContentType, "application/octet-stream")) }
            }
        }
        try {
            var staged = 0
            assertFailsWith<IllegalStateException> {
                downloadReleaseAsset(client, officialAsset) { _, count -> staged += count }
            }
            assertEquals(partial.length, staged)
        } finally {
            client.close()
        }
    }

    @Test
    fun sha256MustMatchReleaseDigest() {
        val digestHex = "ab".repeat(32)
        val asset = officialAsset.copy(digest = "sha256:$digestHex")
        asset.verifySha256(digestHex)
        assertFailsWith<IllegalStateException> { asset.verifySha256("cd".repeat(32)) }
        assertFailsWith<IllegalStateException> { officialAsset.copy(digest = null).verifySha256(digestHex) }
    }
}
