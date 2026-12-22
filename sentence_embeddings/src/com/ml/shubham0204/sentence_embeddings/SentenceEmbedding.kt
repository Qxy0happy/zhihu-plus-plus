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

// 与 JNI tokenizer 保留同一原包名，避免改变现有调用方和原生 ABI。
@file:Suppress("ktlint:standard:package-name")

package com.ml.shubham0204.sentence_embeddings

import android.content.Context
import android.util.Log
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel
import com.google.ai.edge.litert.Environment
import com.google.ai.edge.litert.TensorBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SentenceEmbedding {
    private lateinit var hfTokenizer: HFTokenizer
    private lateinit var environment: Environment
    private lateinit var model: CompiledModel
    private var inputBuffers: List<TensorBuffer> = emptyList()
    private var outputBuffers: List<TensorBuffer> = emptyList()
    private var closed = false

    val isModelReady: Boolean
        get() = !closed && this::model.isInitialized && this::hfTokenizer.isInitialized

    suspend fun init(
        context: Context,
        modelFilepath: String,
        tokenizerBytes: ByteArray,
    ) = withContext(Dispatchers.IO) {
        hfTokenizer = HFTokenizer(tokenizerBytes)
        try {
            environment = Environment.create(context)
            model = createModel(modelFilepath)
            inputBuffers = model.createInputBuffers()
            outputBuffers = model.createOutputBuffers()
            check(inputBuffers.size == INPUT_COUNT) { "Expected $INPUT_COUNT model inputs" }
            check(outputBuffers.size == OUTPUT_COUNT) { "Expected $OUTPUT_COUNT model output" }
        } catch (error: Throwable) {
            try {
                close()
            } catch (closeError: Throwable) {
                error.addSuppressed(closeError)
            }
            throw error
        }
    }

    private fun createModel(modelFilepath: String): CompiledModel {
        val gpuAvailable = runCatching {
            environment.getAvailableAccelerators().contains(Accelerator.GPU)
        }.getOrDefault(false)
        if (gpuAvailable) {
            try {
                return CompiledModel.create(
                    modelFilepath,
                    CompiledModel.Options(Accelerator.GPU, Accelerator.CPU),
                    environment,
                )
            } catch (error: Exception) {
                Log.w(TAG, "LiteRT GPU initialization failed; falling back to CPU", error)
            }
        }
        return CompiledModel.create(modelFilepath, CompiledModel.Options(Accelerator.CPU), environment)
    }

    suspend fun encode(sentence: String): FloatArray =
        withContext(Dispatchers.IO) {
            check(isModelReady) { "Sentence embedding model is not ready" }
            val tokenized = hfTokenizer.tokenize(sentence)
            val ids = IntArray(SEQ_LEN)
            val attentionMask = IntArray(SEQ_LEN)
            val tokenTypeIds = IntArray(SEQ_LEN)
            val copyIdsLength = minOf(tokenized.ids.size, SEQ_LEN)
            for (index in 0 until copyIdsLength) {
                ids[index] = tokenized.ids[index].toInt()
            }
            if (tokenized.ids.size > SEQ_LEN) {
                ids[SEQ_LEN - 1] = SEP_TOKEN_ID
                attentionMask.fill(1)
            } else {
                for (index in 0 until copyIdsLength) {
                    attentionMask[index] = tokenized.attentionMask[index].toInt()
                }
            }
            val copyTypeLength = minOf(tokenized.tokenTypeIds.size, SEQ_LEN)
            for (index in 0 until copyTypeLength) {
                tokenTypeIds[index] = tokenized.tokenTypeIds[index].toInt()
            }
            inputBuffers[0].writeInt(ids)
            inputBuffers[1].writeInt(attentionMask)
            inputBuffers[2].writeInt(tokenTypeIds)
            model.run(inputBuffers, outputBuffers)
            outputBuffers[0].readFloat()
        }

    @Synchronized
    fun close() {
        if (closed) return
        closed = true
        try {
            inputBuffers.forEach { buffer -> closeQuietly { buffer.close() } }
            outputBuffers.forEach { buffer -> closeQuietly { buffer.close() } }
            if (this::model.isInitialized) closeQuietly { model.close() }
            if (this::environment.isInitialized) closeQuietly { environment.close() }
        } finally {
            if (this::hfTokenizer.isInitialized) hfTokenizer.close()
        }
    }

    private inline fun closeQuietly(action: () -> Unit) {
        try {
            action()
        } catch (_: Exception) {
        }
    }

    private companion object {
        const val TAG = "SentenceEmbedding"
        const val SEQ_LEN = 512
        const val INPUT_COUNT = 3
        const val OUTPUT_COUNT = 1
        const val SEP_TOKEN_ID = 102
    }
}
