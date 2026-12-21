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

package com.github.zly2006.zhihu.updater

import androidx.compose.runtime.Composable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface SystemUpdateState {
    data object NoUpdate : SystemUpdateState

    data object Checking : SystemUpdateState

    data object Latest : SystemUpdateState

    data class UpdateAvailable(
        val version: String,
        val isNightly: Boolean,
        val releaseNotes: String?,
        val downloadUrl: String,
        val cnDownloadUrl: String?,
        val opensExternally: Boolean,
        val asset: GithubAsset? = null,
        val releasePageUrl: String = RELEASES_PAGE_URL,
    ) : SystemUpdateState

    data class Downloading(
        val update: UpdateAvailable,
    ) : SystemUpdateState

    data class Downloaded(
        val update: UpdateAvailable,
        val filePath: String? = null,
        val delivered: Boolean = false,
    ) : SystemUpdateState

    data class Error(
        private val messageProvider: () -> String,
        val step: UpdateStep = UpdateStep.Check,
        val update: UpdateAvailable? = null,
        /** 重新检查失败时报告检查错误，仍可重试之前的下载或交付。 */
        val retryStep: UpdateStep = step,
    ) : SystemUpdateState {
        constructor(message: String, step: UpdateStep = UpdateStep.Check, update: UpdateAvailable? = null) :
            this({ message }, step, update)

        val message: String get() = messageProvider()
    }
}

@Composable
expect fun rememberSystemUpdateCanceller(): () -> Unit

val SystemUpdateState.pendingUpdate: SystemUpdateState.UpdateAvailable?
    get() = when (this) {
        is SystemUpdateState.UpdateAvailable -> this
        is SystemUpdateState.Downloading -> update
        is SystemUpdateState.Downloaded -> update
        is SystemUpdateState.Error -> update
        else -> null
    }

@Composable
expect fun rememberSystemUpdateState(): StateFlow<SystemUpdateState>

@Composable
expect fun rememberSystemUpdateChecker(auto: Boolean = false): suspend () -> Unit

@Composable
expect fun rememberSystemUpdateVersionSkipper(): (String) -> Unit

@Composable
expect fun rememberSystemUpdateDownloader(openDownloadPage: (String) -> Unit): suspend () -> Unit

@Composable
expect fun rememberDownloadedSystemUpdateInstaller(): suspend () -> Unit

expect fun resetSystemUpdateState()

expect fun setSystemUpdateError(message: String, step: UpdateStep)

expect val isApkUpdateInstallSupported: Boolean

const val RELEASES_PAGE_URL = "https://github.com/zly2006/zhihu-plus-plus/releases"

internal suspend fun MutableStateFlow<SystemUpdateState>.runUpdateCheck(
    auto: Boolean,
    check: suspend () -> SystemUpdateState,
) {
    val before = value
    if (before != SystemUpdateState.NoUpdate &&
        before != SystemUpdateState.Latest &&
        !(before is SystemUpdateState.Error && (!auto || before.update == null))
    ) {
        return
    }
    if (!compareAndSet(before, SystemUpdateState.Checking)) return
    try {
        compareAndSet(SystemUpdateState.Checking, check())
    } catch (error: CancellationException) {
        compareAndSet(SystemUpdateState.Checking, before)
        throw error
    } catch (error: Exception) {
        val previous = before as? SystemUpdateState.Error
        val failure = SystemUpdateState.Error(
            messageProvider = { describeUpdateFailure(error) },
            step = UpdateStep.Check,
            update = previous?.update,
            retryStep = previous?.retryStep ?: UpdateStep.Check,
        )
        compareAndSet(SystemUpdateState.Checking, failure)
    }
}
