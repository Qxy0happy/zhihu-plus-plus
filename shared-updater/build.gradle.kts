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
                file.writeText(content)
            }
            write(
                "com/github/zly2006/zhihu/updater/SystemUpdaterCompat.kt",
                """
                package com.github.zly2006.zhihu.updater

                import androidx.compose.runtime.Composable
                import kotlinx.coroutines.flow.MutableStateFlow
                import kotlinx.coroutines.flow.StateFlow

                private val transitionSystemUpdateState = MutableStateFlow<SystemUpdateState>(SystemUpdateState.NoUpdate)

                @Composable
                actual fun rememberWebAppCacheAction(): suspend (WebAppCacheAction) -> Unit = { error("Web cache is unavailable") }

                @Composable
                actual fun rememberSystemUpdateCanceller(): () -> Unit = {}

                @Composable
                actual fun rememberSystemUpdateState(): StateFlow<SystemUpdateState> = transitionSystemUpdateState

                @Composable
                actual fun rememberSystemUpdateChecker(auto: Boolean): suspend () -> Unit = {}

                @Composable
                actual fun rememberSystemUpdateVersionSkipper(): (String) -> Unit = {}

                @Composable
                actual fun rememberSystemUpdateDownloader(openDownloadPage: (String) -> Unit): suspend () -> Unit = {}

                @Composable
                actual fun rememberDownloadedSystemUpdateInstaller(): suspend () -> Unit = {}

                actual fun resetSystemUpdateState() = Unit

                actual fun setSystemUpdateError(message: String, step: UpdateStep) = Unit

                actual val isApkUpdateInstallSupported: Boolean = false
                """.trimIndent() + "\n",
            )
        }
    }

kotlin {
    android { namespace = "com.github.zly2006.zhihu.updater" }
    sourceSets {
        commonMain.dependencies {
            api(project(":shared-domain"))
            implementation(project(":shared-runtime"))
            implementation(libs.jb.compose.runtime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.io.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        androidMain.dependencies {
            implementation(libs.jb.compose.ui)
            implementation(libs.androidx.core.ktx)
        }
        val jvmMain = findByName("jvmMain") ?: error("Gradle transition convention must register jvmMain")
        jvmMain.kotlin.setSrcDirs(emptyList<Any>())
        jvmMain.kotlin.srcDir(jvmTransitionDirectory)
    }
}

tasks.matching { it.name == "compileKotlinJvm" }.configureEach { dependsOn(generateJvmTransition) }
