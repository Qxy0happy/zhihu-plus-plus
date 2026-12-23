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

package com.github.qxy0happy.zhihuplusnext.export

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.github.qxy0happy.zhihuplusnext.account.ZhihuAccountClient
import com.github.qxy0happy.zhihuplusnext.account.ZhihuLoginRequiredException
import com.github.qxy0happy.zhihuplusnext.data.DataHolder
import com.github.qxy0happy.zhihuplusnext.data.navDestination
import com.github.qxy0happy.zhihuplusnext.i18n.DomainStrings
import com.github.qxy0happy.zhihuplusnext.navigation.Article
import com.github.qxy0happy.zhihuplusnext.runtime.account.rememberZhihuAccountStore
import com.github.qxy0happy.zhihuplusnext.runtime.platform.androidUserMessageSink
import com.github.qxy0happy.zhihuplusnext.util.HttpStatusException
import com.github.qxy0happy.zhihuplusnext.util.buildArticleExportFileName
import com.github.qxy0happy.zhihuplusnext.util.buildOfflineArticleExportHtml
import com.github.qxy0happy.zhihuplusnext.viewmodel.CollectionExportEnvironment
import com.github.qxy0happy.zhihuplusnext.viewmodel.CollectionHtmlExportProgress
import com.github.qxy0happy.zhihuplusnext.viewmodel.CollectionHtmlExportResult
import com.github.qxy0happy.zhihuplusnext.viewmodel.CollectionItem
import com.github.qxy0happy.zhihuplusnext.viewmodel.getOrFetchContentDetail
import com.github.qxy0happy.zhihuplusnext.viewmodel.zhihuFetchFailureMessage
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
actual fun rememberCollectionExportEnvironment(): CollectionExportEnvironment {
    val context = LocalContext.current
    val owner = rememberZhihuAccountStore().client
    return remember(owner, context) { AndroidCollectionExportEnvironment(context, owner) }
}

private class AndroidCollectionExportEnvironment(
    private val context: Context,
    override val accountClient: ZhihuAccountClient,
) : CollectionExportEnvironment {
    private val userMessageSink by lazy { androidUserMessageSink(context) }

    override suspend fun handleFetchFailure(tag: String?, error: Exception) {
        Log.e(tag ?: "CollectionExport", "Failed to fetch export content", error)
        if (error is ZhihuLoginRequiredException || (error is HttpStatusException && error.status.value in setOf(401, 403))) return
        userMessageSink.showShortMessage(DomainStrings.loadFailed(zhihuFetchFailureMessage(error)))
    }

    override suspend fun exportCollectionItemsToHtmlZip(
        collectionTitle: String,
        items: List<CollectionItem>,
        includeImages: Boolean,
        onProgress: suspend (CollectionHtmlExportProgress) -> Unit,
    ): CollectionHtmlExportResult {
        val outputDir = context.getExternalFilesDir(null)
            ?: throw IllegalStateException(DomainStrings.externalStorageUnavailable)
        val exportHttpClient = httpClient()
        val result = withContext(Dispatchers.IO) {
            exportCollectionItemsToZip(
                collectionTitle = collectionTitle,
                items = items,
                cacheDir = context.cacheDir,
                outputDir = outputDir,
                displayTitle = { item ->
                    item.content.title.ifBlank { item.content.description() }
                },
                resolveItem = { item ->
                    resolveCollectionItemForHtmlExport(
                        item = item,
                        exportHttpClient = exportHttpClient,
                        includeImages = includeImages,
                    )
                },
                onProgress = { progress ->
                    withContext(Dispatchers.Main) {
                        onProgress(
                            CollectionHtmlExportProgress(
                                totalCount = progress.totalCount,
                                processedCount = progress.processedCount,
                                successCount = progress.successCount,
                                skippedCount = progress.skippedCount,
                                failedCount = progress.failedCount,
                                currentTitle = progress.currentTitle,
                            ),
                        )
                    }
                },
            )
        }
        return CollectionHtmlExportResult(
            totalCount = result.totalCount,
            successCount = result.successCount,
            skippedCount = result.skippedCount,
            failedCount = result.failedCount,
            zipFilePath = result.zipFile?.absolutePath,
        )
    }

    override suspend fun handleCollectionExportFailure(error: Exception) {
        Log.e("CollectionContentViewModel", "Failed to export collection HTML zip", error)
        userMessageSink.showShortMessage(DomainStrings.exportErrorDetail(error.message.orEmpty()))
    }

    private suspend fun resolveCollectionItemForHtmlExport(
        item: CollectionItem,
        exportHttpClient: HttpClient,
        includeImages: Boolean,
    ): ResolvedCollectionHtmlExportItem? {
        val navDestination = item.content.navDestination as? Article ?: return null
        val content = getOrFetchContentDetail(navDestination)
            ?: throw IllegalStateException(DomainStrings.itemDetailError(item.content.title))
        if (content !is DataHolder.Answer && content !is DataHolder.Article) {
            return null
        }

        return ResolvedCollectionHtmlExportItem(
            htmlFileName = buildArticleExportFileName(content, "html"),
            htmlContent = buildOfflineArticleExportHtml(
                loadAssetText = context::readAndroidExportAsset,
                content = content,
                includeAppAttribution = true,
                httpClient = exportHttpClient,
                includeImages = includeImages,
            ),
        )
    }
}
