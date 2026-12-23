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

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import com.github.qxy0happy.zhihuplusnext.i18n.ReaderStrings
import com.github.qxy0happy.zhihuplusnext.i18n.SettingsStrings
import com.github.qxy0happy.zhihuplusnext.platform.androidSettingsStore
import com.github.qxy0happy.zhihuplusnext.util.DisplayFailure
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.security.MessageDigest

object UpdateManager {
    private const val PREF_SKIPPED_VERSION = "skippedVersion"
    private const val PREF_LAST_UPDATE_CHECK = "lastUpdateCheck"

    private val updateState = MutableStateFlow<SystemUpdateState>(SystemUpdateState.NoUpdate)
    val state = updateState.asStateFlow()
    internal val download = SystemUpdateDownload(updateState, Dispatchers.IO)

    private fun getGitHubToken(context: Context): String? = androidSettingsStore(context).getStringOrNull("githubToken")?.takeIf { it.isNotBlank() }

    private fun Context.versionName(): String = runCatching {
        packageManager.getPackageInfo(packageName, 0).versionName
    }.getOrNull() ?: "0.0.0"

    private fun Context.updateApkFile() = File(applicationContext.cacheDir, "update.apk")

    fun skipVersion(context: Context, version: String) {
        val before = updateState.value
        if (before !is SystemUpdateState.UpdateAvailable) return
        androidSettingsStore(context).putString(PREF_SKIPPED_VERSION, version)
        updateState.compareAndSet(before, SystemUpdateState.NoUpdate)
    }

    private fun shouldPerformAutoCheck(context: Context): Boolean {
        val settings = androidSettingsStore(context)
        return (System.currentTimeMillis() - settings.getLong(PREF_LAST_UPDATE_CHECK, 0)) >= SYSTEM_UPDATE_AUTO_CHECK_INTERVAL_MILLIS
    }

    suspend fun autoCheckForUpdate(context: Context, engine: HttpClientEngine): Boolean {
        if (!androidSettingsStore(context).getBoolean(AUTO_CHECK_UPDATES_PREFERENCE_KEY, false)) return false
        if (!shouldPerformAutoCheck(context)) return false
        Log.i("UpdateManager", "Performing auto update check")
        runUpdateCheck(
            context,
            engine,
            auto = true,
        )
        return updateState.value is SystemUpdateState.UpdateAvailable
    }

    suspend fun checkForUpdate(context: Context, engine: HttpClientEngine) = runUpdateCheck(
        context,
        engine,
        auto = false,
    )

    private suspend fun runUpdateCheck(
        context: Context,
        engine: HttpClientEngine,
        auto: Boolean,
    ) {
        updateState.runUpdateCheck(auto) {
            val settings = androidSettingsStore(context)
            val skippedVersion = if (auto) settings.getStringOrNull(PREF_SKIPPED_VERSION) else null
            settings.putLong(PREF_LAST_UPDATE_CHECK, System.currentTimeMillis())
            val update = withUpdateHttpClient(engine) { client -> findUpdate(context, client) }
            when {
                update == null -> SystemUpdateState.Latest
                update.version == skippedVersion -> SystemUpdateState.NoUpdate
                else -> update
            }
        }
    }

    private suspend fun findUpdate(context: Context, client: HttpClient): SystemUpdateState.UpdateAvailable? {
        val currentVersion = SemanticVersion.fromString(context.versionName())
        val token = getGitHubToken(context)
        val release = fetchLatestZhihuRelease(client, token)
        val version = release.tagName.takeIf { it.isNotBlank() }?.let(SemanticVersion::fromString) ?: return null
        if (version <= currentVersion) return null
        return SystemUpdateState.UpdateAvailable(
            version = version.toString(),
            releaseNotes = release.body?.let(::extractGithubReleaseNotes),
            asset = release.requireAndroidAsset(),
        )
    }

    fun downloadUpdate(context: Context, engine: HttpClientEngine) {
        download.start { update ->
            val apkFile = context.updateApkFile()
            val tempFile = File(apkFile.parentFile, "${apkFile.name}.tmp")
            try {
                val hash = MessageDigest.getInstance("SHA-256")
                withUpdateHttpClient(engine) { client ->
                    tempFile.outputStream().use { output ->
                        downloadReleaseAsset(client, update.asset) { bytes, count ->
                            output.write(bytes, 0, count)
                            hash.update(bytes, 0, count)
                        }
                    }
                }
                update.asset.verifySha256(hash.digest().toHexString())
                currentCoroutineContext().ensureActive()
                validateUpdateApk(context, tempFile, update.version)
                currentCoroutineContext().ensureActive()
                if (!tempFile.renameTo(apkFile)) throw DisplayFailure("无法保存安装包") { ReaderStrings.apkSaveFailed }
            } finally {
                tempFile.delete()
            }
        }
    }

    fun installUpdate(context: Context) {
        val update = when (val state = updateState.value) {
            is SystemUpdateState.Downloaded -> state.update
            is SystemUpdateState.Error if (state.retryStep == UpdateStep.Install) -> state.update
            else -> null
        } ?: return
        val apkFile = context.updateApkFile()
        if (!apkFile.isFile) {
            updateState.value = SystemUpdateState.Error({ ReaderStrings.apkMissing }, UpdateStep.Download, update)
            return
        }
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", apkFile)
            context.startActivity(
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                },
            )
            updateState.value = SystemUpdateState.Downloaded(update)
        } catch (e: Exception) {
            Log.e("UpdateManager", "Failed to start installer", e)
            updateState.value = SystemUpdateState.Error({ describeUpdateFailure(e) }, UpdateStep.Install, update)
        }
    }

    private fun validateUpdateApk(context: Context, apkFile: File, expectedVersion: String) {
        val packageManager = context.packageManager
        val (archive, archiveSigners) = packageManager.loadArchivePackage(apkFile.absolutePath)
            ?: throw DisplayFailure("无法解析更新安装包") { SettingsStrings.updateFileInvalid }
        check(archive.packageName == context.packageName) { SettingsStrings.updateFileInvalid }
        val (installed, installedSigners) = packageManager.loadInstalledPackage(context.packageName)
        check(archiveSigners.isNotEmpty() && installedSigners.isNotEmpty()) { SettingsStrings.updateFileInvalid }
        if (archiveSigners != installedSigners) {
            throw DisplayFailure("更新包签名证书与当前应用不一致") { SettingsStrings.updateSignatureMismatch }
        }
        val archiveVersion = archive.versionName?.let { runCatching { SemanticVersion.fromString(it) }.getOrNull() }
        check(archiveVersion != null && archiveVersion.compareTo(expectedVersion) == 0) {
            SettingsStrings.updateFileInvalid
        }
        check(PackageInfoCompat.getLongVersionCode(archive) > PackageInfoCompat.getLongVersionCode(installed)) {
            SettingsStrings.updateFileInvalid
        }
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.loadArchivePackage(apkPath: String): Pair<PackageInfo, Set<String>>? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNING_CERTIFICATES)
            if (info != null) {
                val signers = info.collectSigners()
                if (signers.isNotEmpty()) return info to signers
            }
        }
        val legacy = getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNATURES) ?: return null
        return legacy to legacy.collectSigners()
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.loadInstalledPackage(packageName: String): Pair<PackageInfo, Set<String>> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            val signers = info.collectSigners()
            if (signers.isNotEmpty()) return info to signers
        }
        val legacy = getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
        return legacy to legacy.collectSigners()
    }

    @Suppress("DEPRECATION")
    private fun PackageInfo.collectSigners(): Set<String> = buildSet {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            signingInfo?.apkContentsSigners?.toDigestSet()?.let(::addAll)
        }
        signatures?.toDigestSet()?.let(::addAll)
    }

    private fun Array<out Signature>?.toDigestSet(): Set<String> =
        orEmpty().mapTo(mutableSetOf()) { certificate ->
            MessageDigest
                .getInstance("SHA-256")
                .digest(certificate.toByteArray())
                .toHexString()
        }
}
