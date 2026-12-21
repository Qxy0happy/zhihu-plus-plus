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
    alias(libs.plugins.kotlin.plugin.serialization)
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
                "com/github/zly2006/zhihu/theme/JvmThemeTransition.kt",
                """
                package com.github.zly2006.zhihu.theme

                import androidx.compose.runtime.Composable
                import androidx.compose.ui.graphics.Color

                @Composable
                internal actual fun PlatformLanguageContent(languageTag: String, content: @Composable () -> Unit) {
                    content()
                }

                @Composable
                actual fun platformDynamicThemeSeedColor(): Color? = null

                @Composable
                actual fun PlatformSystemBarEffect(darkTheme: Boolean) = Unit
                """,
            )
            write(
                "com/github/zly2006/zhihu/ui/components/JvmComponentsTransition.kt",
                """
                package com.github.zly2006.zhihu.ui.components

                import androidx.compose.material3.ExperimentalMaterial3Api
                import androidx.compose.material3.ModalBottomSheetProperties
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.Shape
                import androidx.compose.ui.window.PopupProperties
                import com.github.zly2006.zhihu.account.ZHIHU_DESKTOP_USER_AGENT
                import com.github.zly2006.zhihu.navigation.NavDestination
                import com.github.zly2006.zhihu.nlp.KeywordWithWeight

                @OptIn(ExperimentalMaterial3Api::class)
                @Composable
                internal actual fun MacosModalBottomSheetDialog(
                    onDismissRequest: () -> Unit,
                    properties: ModalBottomSheetProperties,
                    content: @Composable () -> Unit,
                ) = Unit

                actual suspend fun extractFeedKeywords(
                    title: String,
                    excerpt: String?,
                ): List<KeywordWithWeight> = emptyList()

                @Composable
                internal actual fun MiuixFeedCard(
                    modifier: Modifier,
                    onClick: (() -> Unit)?,
                    onLongClick: (() -> Unit)?,
                    onClickLabel: String?,
                    onLongClickLabel: String?,
                    containerTint: Color,
                    content: @Composable () -> Unit,
                ) = content()

                @Composable
                actual fun platformPrefersRefreshButton(): Boolean = false

                @Composable
                internal actual fun MiuixDraggableRefreshButton(
                    onClick: () -> Unit,
                    modifier: Modifier,
                    opacityFraction: Float,
                    compact: Boolean,
                    shape: Shape?,
                    content: @Composable () -> Unit,
                ) = content()

                @Composable
                internal actual fun MiuixPageTurnSurface(
                    modifier: Modifier,
                    opacityFraction: Float,
                    content: @Composable () -> Unit,
                ) = content()

                @Composable
                internal actual fun platformAllowsListFloatingControls(tabletSized: Boolean): Boolean = tabletSized

                internal actual val hrmSelectionToolbarPopupProperties = PopupProperties()

                @Composable
                actual fun rememberShareActionExecutor(): ShareActionExecutor = object : ShareActionExecutor {
                    override fun invoke(action: ShareAction, content: NavDestination, shareText: String) = Unit
                }

                @Composable
                internal actual fun rememberWebPageBrowser(initialUrl: String): WebPageBrowser? = null

                class TransitionDesktopDocument(val documentURI: String? = null)

                class TransitionDesktopEngine {
                    val document: TransitionDesktopDocument? = null
                    val location: String? = null

                    fun executeScript(script: String): Any? = null
                }

                @Composable
                fun DesktopWebviewComp(
                    url: String?,
                    modifier: Modifier = Modifier,
                    userAgent: String = ZHIHU_DESKTOP_USER_AGENT,
                    initialCookies: Map<String, String> = emptyMap(),
                    onPageFinished: (url: String?) -> Unit = {},
                    onCookiesChanged: (Map<String, String>) -> Unit = {},
                    onNavigation: (String) -> Unit = {},
                    onDocumentReady: (TransitionDesktopEngine, (() -> Unit) -> Unit) -> Unit = { _, _ -> },
                ) = Unit
                """,
            )
            write(
                "com/github/zly2006/zhihu/ui/platform/JvmPlatformTransition.kt",
                """
                package com.github.zly2006.zhihu.ui.platform

                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import com.github.zly2006.zhihu.account.ZhihuAccountClient
                import com.github.zly2006.zhihu.platform.ExternalUrlOpener
                import com.github.zly2006.zhihu.platform.ImageGalleryOpener
                import com.github.zly2006.zhihu.platform.PlainTextClipboard
                import com.github.zly2006.zhihu.platform.SystemUrlOpener
                import com.github.zly2006.zhihu.platform.ZhihuWebUrlOpener

                @Composable
                actual fun isSoftwareKeyboardVisible(): Boolean = false

                actual fun Modifier.exportTestTagsForUiAutomation(): Modifier = this

                @Composable
                actual fun PlatformBackHandler(
                    enabled: Boolean,
                    onBack: () -> Unit,
                ) = Unit

                @Composable
                actual fun PlatformPredictiveBackHandler(
                    enabled: Boolean,
                    onProgress: (Float) -> Unit,
                    onCancel: () -> Unit,
                    onBack: () -> Unit,
                ) = Unit

                @Composable
                actual fun rememberImageSaver(accountClient: ZhihuAccountClient): ImageSaver = object : ImageSaver {
                    override fun invoke(url: String) = Unit
                }

                @Composable
                actual fun rememberImageSharer(accountClient: ZhihuAccountClient): ImageSharer = object : ImageSharer {
                    override fun invoke(url: String) = Unit
                }

                @Composable
                actual fun rememberImageGalleryOpener(): ImageGalleryOpener = object : ImageGalleryOpener {
                    override fun invoke(urls: List<String>, initialIndex: Int) = Unit
                }

                @Composable
                actual fun rememberExternalUrlOpener(): ExternalUrlOpener = object : ExternalUrlOpener {
                    override fun invoke(url: String) = Unit
                }

                @Composable
                actual fun rememberSystemUrlOpener(): SystemUrlOpener = object : SystemUrlOpener {
                    override fun invoke(url: String) = Unit
                }

                @Composable
                actual fun rememberZhihuWebUrlOpener(): ZhihuWebUrlOpener = object : ZhihuWebUrlOpener {
                    override fun invoke(url: String) = Unit
                }

                @Composable
                actual fun rememberPlainTextClipboard(): PlainTextClipboard = object : PlainTextClipboard {
                    override fun invoke(label: String, text: String) = Unit
                }
                """,
            )
        }
    }

kotlin {
    android {
        namespace = "com.github.zly2006.zhihu.uicomponents"
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared-design-system"))
            api(project(":shared-domain"))
            implementation(project(":shared-runtime"))
            api(libs.jb.compose.runtime)
            api(libs.jetbrains.lifecycle.common)
            api(libs.jetbrains.lifecycle.viewmodel.core)
            implementation(libs.jb.compose.foundation)
            implementation(libs.material3)
            implementation(libs.jb.material.icons.extended)
            api(libs.jb.compose.ui)
            implementation(libs.jb.compose.components.resources)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.core)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.androidx.navigationevent.compose)
            api(libs.miuix.nav)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ksoup)
            implementation(libs.markdown.renderer)
            implementation(libs.miuix.blur)
            implementation(libs.miuix.material)
            implementation(libs.miuix.core)
            implementation(libs.miuix.ui)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.webkit)
            implementation(libs.telephoto.zoomable.image.coil3)
            implementation(libs.ksoup)
        }
        val jvmMain = findByName("jvmMain") ?: error("Gradle transition convention must register jvmMain")
        jvmMain.kotlin.setSrcDirs(emptyList<Any>())
        jvmMain.kotlin.srcDir(jvmTransitionDirectory)
        // 保留 Compose resources 为 jvm 过渡变体生成的资源访问器与收集器。
        jvmMain.kotlin.srcDir(layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin/jvmMainResourceAccessors"))
        jvmMain.kotlin.srcDir(layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin/jvmMainResourceCollectors"))
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "zhihu.uicomponents.generated.resources"
    customDirectory("commonMain", provider { layout.projectDirectory.dir("composeResources") })
}

tasks.matching { it.name == "compileKotlinJvm" }.configureEach {
    dependsOn(
        generateJvmTransition,
        "generateResourceAccessorsForJvmMain",
        "generateActualResourceCollectorsForJvmMain",
    )
}
