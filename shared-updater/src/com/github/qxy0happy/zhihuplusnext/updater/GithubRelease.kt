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

import com.github.qxy0happy.zhihuplusnext.i18n.ReaderStrings
import com.github.qxy0happy.zhihuplusnext.i18n.SettingsStrings
import com.github.qxy0happy.zhihuplusnext.util.DisplayFailure
import com.github.qxy0happy.zhihuplusnext.util.raiseForStatus
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.decodeURLPart
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal const val UPDATE_REPOSITORY_OWNER = "Qxy0happy"
internal const val UPDATE_REPOSITORY_NAME = "zhihu-plus-plus-next"
internal const val ANDROID_UPDATE_ASSET_NAME = "zhihu++-next-full.apk"

const val ZHIHU_PLUS_PLUS_GITHUB_LATEST_RELEASE_URL =
    "https://api.github.com/repos/$UPDATE_REPOSITORY_OWNER/$UPDATE_REPOSITORY_NAME/releases/latest"

@Serializable
data class GithubRelease(
    @SerialName("tag_name") val tagName: String = "",
    val body: String? = null,
    val assets: List<GithubAsset> = emptyList(),
)

@Serializable
data class GithubAsset(
    val name: String,
    @SerialName("content_type") val contentType: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    val size: Long = 0,
    val digest: String? = null,
)

internal const val MAX_UPDATE_DOWNLOAD_BYTES = 2L * 1024 * 1024 * 1024
private val SHA256_DIGEST_REGEX = Regex("sha256:[0-9a-f]{64}")

private fun String.isReleasePathSegment(): Boolean =
    isNotBlank() && this != "." && this != ".." && '/' !in this && '\\' !in this

/** 制品只接受同一仓库且名称完全匹配的下载路径。 */
private fun isReleaseUrl(value: String, assetName: String): Boolean = runCatching {
    val url = Url(value)
    val segments = url.encodedPath.split('/').map { it.decodeURLPart() }
    url.protocol.name == "https" &&
        url.host == "github.com" &&
        url.port == 443 &&
        url.user == null &&
        url.password == null &&
        segments.size == 7 &&
        segments.take(4) == listOf("", UPDATE_REPOSITORY_OWNER, UPDATE_REPOSITORY_NAME, "releases") &&
        segments[5].isReleasePathSegment() &&
        url.fragment.isEmpty() &&
        segments[4] == "download" &&
        segments[6] == assetName &&
        assetName.isReleasePathSegment()
}.getOrDefault(false)

internal fun GithubAsset.isOfficialDownload(): Boolean = isReleaseUrl(browserDownloadUrl, name)

/** 更新资产只接受 Full APK，且必须带有效长度与 sha256 摘要。 */
internal fun GithubAsset.hasValidDownloadMetadata(): Boolean =
    name == ANDROID_UPDATE_ASSET_NAME &&
        isOfficialDownload() &&
        size in 1..MAX_UPDATE_DOWNLOAD_BYTES &&
        digest?.let(SHA256_DIGEST_REGEX::matches) == true

/** 下载完成后必须与发布声明的 sha256 完全匹配。 */
internal fun GithubAsset.verifySha256(actualSha256: String) {
    val expected = checkNotNull(digest) { SettingsStrings.updateFileInvalid }
    check(SHA256_DIGEST_REGEX.matches(expected) && expected == "sha256:$actualSha256") {
        SettingsStrings.updateFileInvalid
    }
}

fun extractGithubReleaseNotes(body: String): String = body
    .replace("\r\n", "\n")
    .substringAfter("## What's Changed\n")
    .substringBefore("\n**Full Changelog**:")
    .trimEnd('\n')

suspend fun fetchLatestZhihuRelease(
    client: HttpClient,
    githubToken: String?,
): GithubRelease = client
    .get(ZHIHU_PLUS_PLUS_GITHUB_LATEST_RELEASE_URL) {
        timeout { requestTimeoutMillis = 15_000 }
        githubToken?.let { token ->
            headers {
                append(HttpHeaders.Authorization, "Bearer $token")
            }
        }
    }.raiseForStatus()
    .body<GithubRelease>()

/** 发布必须包含本仓库正式版 Full APK，且不再接受外链或网盘兜底。 */
internal fun GithubRelease.requireAndroidAsset(): GithubAsset {
    val asset = assets.singleOrNull { it.name == ANDROID_UPDATE_ASSET_NAME }
        ?: throw DisplayFailure("发布中未找到 $ANDROID_UPDATE_ASSET_NAME") { ReaderStrings.releaseDownloadMissing }
    if (!asset.hasValidDownloadMetadata()) {
        throw DisplayFailure("发布资产下载信息无效") { SettingsStrings.updateFileInvalid }
    }
    return asset
}
