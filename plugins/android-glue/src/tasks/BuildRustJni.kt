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

package com.github.zly2006.zhihu.toolchain.androidglue.tasks

import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

private val androidTargets =
    linkedMapOf(
        "aarch64-linux-android" to "arm64-v8a",
        "x86_64-linux-android" to "x86_64",
    )

/** 主机 `RUSTFLAGS` 可能带 `-C target-cpu=native`，对 Android 交叉编译无效且会导致 rustc 崩溃。 */
private fun removeNativeCpu(environment: MutableMap<String, String>) {
    val flags = environment["RUSTFLAGS"] ?: return
    val filtered =
        flags
            .replace(Regex("""-C\s*target-cpu=native(?=\s|$)"""), "")
            .replace(Regex("""-Ctarget-cpu=native(?=\s|$)"""), "")
            .trim()
    if (filtered.isEmpty()) {
        environment.remove("RUSTFLAGS")
    } else {
        environment["RUSTFLAGS"] = filtered
    }
}

private fun buildEnvironment(ndkVersion: String): Map<String, String> {
    val environment = System.getenv().toMutableMap()
    removeNativeCpu(environment)
    val cargoBin = Path.of(System.getProperty("user.home"), ".cargo", "bin").toString()
    val pathEntries = environment["PATH"].orEmpty().split(File.pathSeparator).filter { it.isNotBlank() }
    if (pathEntries.none { Path.of(it).normalize() == Path.of(cargoBin).normalize() }) {
        environment["PATH"] = (listOf(cargoBin) + pathEntries).joinToString(File.pathSeparator)
    }

    fun nonBlank(key: String): String? = environment[key]?.takeIf { it.isNotBlank() }

    val ndk =
        nonBlank("ANDROID_NDK_HOME")
            ?: nonBlank("ANDROID_NDK_ROOT")
            ?: run {
                val sdk =
                    nonBlank("ANDROID_HOME")
                        ?: nonBlank("ANDROID_SDK_ROOT")
                        ?: error("Android SDK not found: set ANDROID_HOME or ANDROID_SDK_ROOT, or ANDROID_NDK_HOME")
                val candidate = Path.of(sdk, "ndk", ndkVersion)
                require(Files.isDirectory(candidate)) { "Android NDK $ndkVersion not found at $candidate" }
                candidate.toString()
            }
    require(Files.isDirectory(Path.of(ndk))) { "Android NDK directory does not exist: $ndk" }
    environment["ANDROID_NDK_HOME"] = ndk
    environment["ANDROID_NDK_ROOT"] = ndk
    return environment
}

/** 构建 `rs-hf-tokenizer` 的两个 Android ABI 原生库并复制到模块 `jniLibs/`。 */
@TaskAction
fun buildRustJni(
    @Input rustSrcDir: Path,
    @Input cargoToml: Path,
    @Input cargoLock: Path,
    rustProjectDir: String,
    ndkVersion: String,
    @Output jniLibsDir: Path,
    @Output markerDir: Path,
) {
    require(Files.isDirectory(rustSrcDir)) { "Rust source directory does not exist: $rustSrcDir" }
    require(Files.isRegularFile(cargoToml)) { "Rust manifest does not exist: $cargoToml" }
    require(Files.isRegularFile(cargoLock)) { "Rust lockfile does not exist: $cargoLock" }
    val environment = buildEnvironment(ndkVersion)
    val projectDir = File(rustProjectDir)
    require(projectDir.isDirectory) { "Rust project directory does not exist: $rustProjectDir" }
    val rustRoot = projectDir.toPath()

    for ((target, abi) in androidTargets) {
        val command =
            listOf(
                "cargo",
                "ndk",
                "--target",
                target,
                "--platform",
                "24",
                "build",
                "--release",
                "--locked",
            )
        val process =
            ProcessBuilder(command)
                .directory(projectDir)
                .redirectErrorStream(true)
                .apply {
                    environment().clear()
                    environment().putAll(environment)
                }.start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            error("${command.joinToString(" ")} failed with exit code $exitCode:\n$output")
        }
        val source = rustRoot.resolve("target/$target/release/libhftokenizer.so")
        require(Files.isRegularFile(source) && Files.size(source) > 0) {
            "Native library missing or empty: $source"
        }
        val destination = jniLibsDir.resolve(abi).resolve("libhftokenizer.so")
        Files.createDirectories(destination.parent)
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING)
        println("Copied $source -> $destination (${Files.size(destination)} bytes)")
    }
    Files.createDirectories(markerDir)
    println("Built Rust JNI libraries for ${androidTargets.values.joinToString()} in $jniLibsDir")
}
