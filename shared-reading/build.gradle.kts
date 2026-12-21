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

// 仅供尚未迁移的 Gradle jvm 变体（shared-ui-components/shared-feature-settings jvmTest）过渡使用；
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
                "com/github/zly2006/zhihu/reading/ReadingPlayerCompat.kt",
                """
                package com.github.zly2006.zhihu.reading

                import androidx.compose.runtime.Composable

                @Composable
                actual fun rememberReadingPlayerController(): ReadingPlayerController? = null

                actual val isReadingPlayerSupported: Boolean = false

                @Composable
                actual fun ReadingPlayerHost(content: @Composable () -> Unit) = content()
                """.trimIndent() + "\n",
            )
        }
    }

kotlin {
    android { namespace = "com.github.zly2006.zhihu.sharedreading" }
    sourceSets {
        commonMain.dependencies {
            api(project(":shared-domain"))
            implementation(project(":shared-runtime"))
            implementation(libs.jb.compose.runtime)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.ktor.client.core)
            implementation(libs.ksoup)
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
