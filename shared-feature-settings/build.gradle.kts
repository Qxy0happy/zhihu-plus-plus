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

// 仅供尚未迁移的 Gradle jvm 变体过渡使用；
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
                "com/github/zly2006/zhihu/account/JvmLoginTransition.kt",
                """
                package com.github.zly2006.zhihu.account

                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.ImageBitmap

                @Composable
                internal actual fun LoginMethodReady(method: LoginMethod): Boolean = false

                @Composable
                actual fun QrLoginPane() = Unit

                @Composable
                actual fun WebLoginPane() = Unit

                actual fun decodePhoneLoginCaptchaImage(content: String): ImageBitmap? = null

                internal actual val phoneLoginDeviceInfo: ZhihuPhoneLoginDeviceInfo
                    get() = error("JVM transition does not provide phone login device info")

                @Composable
                internal actual fun AccountQrConfirmationPane(url: String, owner: ZhihuAccountClient, modifier: Modifier) = Unit

                actual fun generateQrLoginBitmap(content: String): ImageBitmap =
                    error("JVM transition does not generate QR login bitmaps")

                @Composable
                actual fun LoginRiskControlPane(
                    url: String,
                    cookies: Map<String, String>,
                    onCookiesChanged: (Map<String, String>) -> Unit,
                    onCookieReaderReady: ((suspend () -> Map<String, String>)?) -> Unit,
                    onVerificationComplete: () -> Unit,
                ) = Unit
                """,
            )
            write(
                "com/github/zly2006/zhihu/notification/JvmSystemNotificationsTransition.kt",
                """
                package com.github.zly2006.zhihu.notification

                import androidx.compose.runtime.Composable

                @Composable
                actual fun rememberSystemNotificationControl(): SystemNotificationControl = UnsupportedSystemNotifications
                """,
            )
            write(
                "com/github/zly2006/zhihu/ui/JvmPlatformActionsTransition.kt",
                """
                package com.github.zly2006.zhihu.ui

                import androidx.compose.runtime.Composable

                @Composable
                actual fun rememberAccountQrScanAction(): () -> Unit = {}

                @Composable
                internal actual fun rememberBlocklistRuleExporter(): suspend () -> String =
                    { error("JVM transition does not export blocklist backups") }

                @Composable
                internal actual fun rememberPlatformClipboardReader(): suspend () -> String? = { null }

                @Composable
                actual fun PlatformNlpSettingsContent() = Unit
                """,
            )
            write(
                "com/github/zly2006/zhihu/ui/subscreens/JvmSettingsScreensTransition.kt",
                """
                package com.github.zly2006.zhihu.ui.subscreens

                import androidx.compose.runtime.Composable

                actual val isWebViewCustomFontSupported: Boolean = false

                @Composable
                actual fun WebViewCustomFontSettings(
                    customFontName: String?,
                    onCustomFontNameChange: (String?) -> Unit,
                ) = Unit

                @Composable
                actual fun rememberLicenseManifestReader(): suspend () -> String =
                    { error("JVM transition does not provide a license manifest") }
                """,
            )
        }
    }

kotlin {
    android {
        namespace = "com.github.zly2006.zhihu.feature.settings"
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared-ui-base"))
            implementation(project(":shared-ui-components"))
            implementation(project(":shared-domain"))
            implementation(project(":shared-editor"))
            implementation(project(":shared-reading"))
            implementation(project(":shared-runtime"))
            implementation(project(":shared-updater"))
            implementation(libs.jb.compose.runtime)
            implementation(libs.jb.compose.foundation)
            implementation(libs.material3)
            implementation(libs.jb.material.icons.extended)
            implementation(libs.jb.compose.ui)
            implementation(libs.jb.compose.components.resources)
            implementation(libs.coil.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.io.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ksoup)
            implementation(libs.markdown.parser)
            implementation(libs.markdown.renderer)
            implementation(libs.aboutlibraries.compose.m3)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.webkit)
            implementation(libs.androidx.work.runtime)
            implementation(libs.zxing.core)
        }
        findByName("androidHostTest")?.dependencies {
            implementation(project(":shared-local-db"))
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.sqlite.jvm.bundled)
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
    packageOfResClass = "zhihu.shared_feature_settings.generated.resources"
    customDirectory("commonMain", provider { layout.projectDirectory.dir("composeResources") })
}

tasks.matching { it.name == "compileKotlinJvm" }.configureEach {
    dependsOn(
        generateJvmTransition,
        "generateResourceAccessorsForJvmMain",
        "generateActualResourceCollectorsForJvmMain",
    )
}
