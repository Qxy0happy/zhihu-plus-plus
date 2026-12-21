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

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    id("zhihu.android-kmp-library")
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose)
    id("zhihu.formatting")
}

// 仅供尚未迁移的 Gradle jvm 变体（shared-feature-settings jvmTest）过渡使用；
// Toolchain 模块只包含 Android 源集，此实现不进入仓库源码。
val jvmTransitionDirectory = layout.buildDirectory.dir("generated/jvmTransition")
val generateJvmTransition =
    tasks.register("generateJvmTransition") {
        val outputDirectory = jvmTransitionDirectory
        outputs.dir(outputDirectory)
        doLast {
            val root = outputDirectory.get().asFile

            fun write(
                relativePath: String,
                content: String,
            ) {
                val file = root.resolve(relativePath)
                file.parentFile.mkdirs()
                file.writeText(content.trimIndent() + "\n")
            }
            write(
                "com/github/zly2006/zhihu/markdown/JvmMarkdownMathTransition.kt",
                """
                package com.github.zly2006.zhihu.markdown

                import androidx.compose.runtime.Composable
                import com.hrm.latex.renderer.model.LatexFontFamilies
                import com.hrm.markdown.parser.ast.Document

                @Composable
                actual fun rememberDefaultMarkdownMath(document: Document): MarkdownMath = MarkdownMath()

                internal actual suspend fun loadMarkdownMathFonts(): LatexFontFamilies =
                    error("JVM transition does not load KaTeX fonts")
                """,
            )
            write(
                "com/github/zly2006/zhihu/ui/JvmCommentTextPlatformTransition.kt",
                """
                package com.github.zly2006.zhihu.ui

                import androidx.compose.foundation.text.InlineTextContent
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.ImageBitmap

                @Composable
                actual fun rememberCommentEmojiInlineContent(emojiKeys: Set<String>): Map<String, InlineTextContent> = emptyMap()

                @Composable
                actual fun rememberCommentEmojis(): List<CommentEmoji> = emptyList()

                actual fun commentEmojiInlineKey(placeholder: String): String? = null

                @Composable
                actual fun rememberCommentEmojiBitmaps(inlineKeys: Set<String>): Map<String, ImageBitmap> = emptyMap()

                actual fun Modifier.commentSelectionWorkaround(): Modifier = this
                """,
            )
            write(
                "com/github/zly2006/zhihu/ui/JvmReaderUiTransition.kt",
                """
                package com.github.zly2006.zhihu.ui

                import androidx.compose.foundation.ScrollState
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import com.github.zly2006.zhihu.navigation.Article

                @Composable
                actual fun rememberArticleBrowserOpener(): (Article) -> Unit = {}

                @Composable
                actual fun ArticleWebViewContent(
                    article: Article,
                    html: String,
                    title: String,
                    scrollState: ScrollState,
                    rememberedScrollY: Int,
                    rememberedScrollYSync: Boolean,
                    onRememberedScrollYSyncChange: (Boolean) -> Unit,
                    onImageLoadFailed: () -> Unit,
                    onDoubleTap: () -> Unit,
                ) = Unit

                actual fun Modifier.articleMarkdownSelectionWorkaround(): Modifier = this

                @Composable
                actual fun ZhihuHtmlWebViewContent(html: String) = Unit

                actual val isLegacyWebViewSupported: Boolean = false

                @Composable
                actual fun QuestionDetailWebViewContent(
                    questionId: Long,
                    html: String,
                ) = Unit

                actual fun Modifier.questionSelectionWorkaround(): Modifier = this

                @Composable
                actual fun ArticleImmersiveModeEffect(immersive: Boolean) = Unit

                @Composable
                actual fun LeaveImmersiveModeCleanup() = Unit
                """,
            )
        }
    }

kotlin {
    android {
        namespace = "com.github.zly2006.zhihu.uibase"

        androidResources {
            enable = false
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared-ui-components"))
            implementation(project(":shared-reading"))
            implementation(project(":shared-runtime"))
            implementation(libs.jb.compose.runtime)
            implementation(libs.jb.compose.foundation)
            implementation(libs.material3)
            implementation(libs.jb.material.icons.extended)
            implementation(libs.jb.compose.ui)
            implementation(libs.jb.compose.components.resources)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.core)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ksoup)
            implementation(libs.markdown.renderer)
            implementation(libs.kotlinx.io.core)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.coil.gif)
            implementation(libs.coil.network.ktor3.android)
        }
        val jvmMain = findByName("jvmMain") ?: error("Gradle transition convention must register jvmMain")
        jvmMain.kotlin.setSrcDirs(emptyList<Any>())
        jvmMain.kotlin.srcDir(jvmTransitionDirectory)
        // 保留 Compose resources 为 jvm 过渡变体生成的资源访问器与收集器。
        jvmMain.kotlin.srcDir(layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin/jvmMainResourceAccessors"))
        jvmMain.kotlin.srcDir(layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin/jvmMainResourceCollectors"))
    }
}

tasks.matching { it.name == "compileKotlinJvm" }.configureEach {
    dependsOn(
        generateJvmTransition,
        "generateResourceAccessorsForJvmMain",
        "generateActualResourceCollectorsForJvmMain",
    )
}
