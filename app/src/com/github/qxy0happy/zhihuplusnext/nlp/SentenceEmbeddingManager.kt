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

package com.github.qxy0happy.zhihuplusnext.nlp

import android.annotation.SuppressLint
import android.content.Context
import com.github.qxy0happy.zhihuplusnext.i18n.AndroidNlpStrings
import com.github.qxy0happy.zhihuplusnext.util.DisplayFailure
import com.ml.shubham0204.sentence_embeddings.SentenceEmbedding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

@SuppressLint("StaticFieldLeak")
object SentenceEmbeddingManager {
    private const val MODEL_FILE_NAME = "text2vec-base-chinese-fp16w-512.tflite"
    private const val TOKENIZER_FILE_NAME = "tokenizer.json"
    private const val MODEL_URL =
        "https://huggingface.co/qxy0universe/text2vec-base-chinese-lite-rt/resolve/" +
            "0f5b5545f8c7c438bd1d9467bc9addcaf2701b0e/$MODEL_FILE_NAME"
    private const val TOKENIZER_URL =
        "https://huggingface.co/shibing624/text2vec-base-chinese/resolve/" +
            "8acc1289891d75f6b665ad623359798b55f86adb/onnx/$TOKENIZER_FILE_NAME"
    private const val MODEL_BYTES = 204_931_408L
    private const val MODEL_SHA256 = "ab9cabf063d12f3dd59559edc0c99c413e2b77bb0575822ed7d0d9807d2a716a"
    private const val TOKENIZER_BYTES = 439_124L
    private const val TOKENIZER_SHA256 = "7dfbf1966ebf99d471c3796e9b457329d2b2182b817e144f1e904b957745c839"

    private val mutex = Mutex()
    private val _state = MutableStateFlow<ModelState>(ModelState.Uninitialized)
    val state: StateFlow<ModelState> = _state.asStateFlow()

    @Volatile
    private var defaultContext: Context? = null

    @Volatile
    private var embedding: SentenceEmbedding? = null

    fun setDefaultContext(context: Context) {
        defaultContext = context.applicationContext
    }

    suspend fun ensureModel(context: Context? = null): SentenceEmbedding {
        embedding?.let { return it }
        val resolvedContext = context?.applicationContext ?: defaultContext ?: throw DisplayFailure("SentenceEmbeddingManager default context not set") {
            AndroidNlpStrings.modelContextMissing
        }
        return mutex.withLock {
            embedding?.let { return it }
            _state.value = ModelState.Loading
            val model = SentenceEmbedding()
            try {
                val downloadedFiles = ModelManager.downloadModel(
                    resolvedContext,
                    "text2vec-base-chinese",
                    listOf(
                        ModelManager.RemoteFile(
                            MODEL_URL,
                            MODEL_FILE_NAME,
                            MODEL_BYTES,
                            MODEL_SHA256,
                        ),
                        ModelManager.RemoteFile(
                            TOKENIZER_URL,
                            TOKENIZER_FILE_NAME,
                            TOKENIZER_BYTES,
                            TOKENIZER_SHA256,
                        ),
                    ),
                ) { progress ->
                    _state.value = ModelState.Downloading(progress)
                }

                _state.value = ModelState.Loading

                val modelFile = downloadedFiles[MODEL_FILE_NAME] ?: throw DisplayFailure("Model file not found") {
                    AndroidNlpStrings.requiredModelFileMissing(MODEL_FILE_NAME)
                }
                val tokenizerFile = downloadedFiles[TOKENIZER_FILE_NAME] ?: throw DisplayFailure("Tokenizer file not found") {
                    AndroidNlpStrings.requiredModelFileMissing(TOKENIZER_FILE_NAME)
                }

                model.init(
                    context = resolvedContext,
                    modelFilepath = modelFile.absolutePath,
                    tokenizerBytes = tokenizerFile.readBytes(),
                )
                modelFile.parentFile?.let { directory ->
                    File(directory, "model_O4.onnx").delete()
                    File(directory, "model_O4.onnx.tmp").delete()
                }
                embedding = model
                _state.value = ModelState.Ready
                model
            } catch (e: Exception) {
                try {
                    model.close()
                } catch (closeError: Exception) {
                    e.addSuppressed(closeError)
                }
                embedding = null
                _state.value = if (e is CancellationException) ModelState.Uninitialized else ModelState.Error(e)
                throw e
            }
        }
    }

    suspend fun encode(text: String, context: Context? = null): FloatArray? {
        if (mutex.isLocked && embedding == null) return null // 模型正在加载，返回 null 表示无法编码
        val model = ensureModel(context)
        return mutex.withLock {
            if (embedding !== model) return@withLock null
            model.encode(text)
        }
    }

    suspend fun unload() {
        mutex.withLock {
            embedding?.close()
            embedding = null
            _state.value = ModelState.Uninitialized
        }
    }
}
