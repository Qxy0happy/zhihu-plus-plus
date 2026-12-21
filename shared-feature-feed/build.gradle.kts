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

kotlin {
    android { namespace = "com.github.zly2006.zhihu.feature.feed" }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared-ui-base"))
            implementation(project(":shared-reading"))
            implementation(project(":shared-runtime"))
            implementation(project(":shared-updater"))
            implementation(libs.jb.compose.runtime)
            implementation(libs.jb.compose.foundation)
            implementation(libs.material3)
            implementation(libs.jb.material.icons.extended)
            implementation(libs.jb.compose.ui)
            implementation(libs.coil.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.io.core)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
        }
        val jvmMain = findByName("jvmMain") ?: error("Gradle transition convention must register jvmMain")
        // 保留 Compose resources 为 jvm 过渡变体生成的资源访问器与收集器。
        jvmMain.kotlin.srcDir(layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin/jvmMainResourceAccessors"))
        jvmMain.kotlin.srcDir(layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin/jvmMainResourceCollectors"))
    }
}

tasks.matching { it.name == "compileKotlinJvm" }.configureEach {
    dependsOn(
        "generateResourceAccessorsForJvmMain",
        "generateActualResourceCollectorsForJvmMain",
    )
}
