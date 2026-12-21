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
    alias(libs.plugins.kotlin.plugin.serialization)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.ksp)
    id("zhihu.formatting")
}

// 仅供尚未迁移的 Gradle jvm 变体（shared-runtime 与 shared-feature-settings jvmTest）过渡使用；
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
                "com/github/zly2006/zhihu/data/RoomDriverConfig.jvm.kt",
                """
                package com.github.zly2006.zhihu.data

                import androidx.room3.RoomDatabase
                import androidx.sqlite.driver.bundled.BundledSQLiteDriver

                internal actual fun <T : RoomDatabase> RoomDatabase.Builder<T>.applyPlatformDriver(): RoomDatabase.Builder<T> =
                    setDriver(BundledSQLiteDriver())
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/viewmodel/filter/JvmContentFilterDatabase.kt",
                """
                package com.github.zly2006.zhihu.viewmodel.filter

                import androidx.room3.Room
                import java.io.File

                fun openContentFilterDatabase(databaseFile: File): ContentFilterDatabase = buildContentFilterDatabase(
                    Room.databaseBuilder<RoomContentFilterDatabase>(name = databaseFile.absolutePath),
                )
                """.trimIndent() + "\n",
            )
            write(
                "com/github/zly2006/zhihu/viewmodel/local/LocalContentDatabase.jvm.kt",
                """
                package com.github.zly2006.zhihu.viewmodel.local

                import androidx.room3.Room
                import java.io.File

                fun openLocalContentDatabase(databaseFile: File): LocalContentDatabase = buildLocalContentDatabase(
                    Room.databaseBuilder<RoomLocalContentDatabase>(name = databaseFile.absolutePath),
                )
                """.trimIndent() + "\n",
            )
        }
    }

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

kotlin {
    android {
        namespace = "com.github.zly2006.zhihu.shared.localdb"
        minSdk = 27
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":shared-storage-api"))
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.room.runtime)
            implementation(libs.sqlite.async)
        }
        androidMain.dependencies {
            implementation(libs.sqlite.framework)
        }
        val jvmMain = findByName("jvmMain") ?: error("Gradle transition convention must register jvmMain")
        jvmMain.run {
            // Android Context 工厂依赖 room-runtime 的 Android 变体；过渡 jvm 变体只提供文件路径入口。
            kotlin.exclude(
                "**/RoomDriverConfig.android.kt",
                "**/AndroidContentFilterDatabase.kt",
                "**/AndroidLocalContentDatabase.kt",
            )
            kotlin.srcDir(generateJvmTransition)
            dependencies {
                implementation(libs.sqlite.bundled)
            }
        }
    }
}

dependencies {
    add("kspAndroid", libs.room.compiler)
    add("kspJvm", libs.room.compiler)
}
