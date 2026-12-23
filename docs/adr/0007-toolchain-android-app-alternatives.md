# Toolchain 0.15 Android 宿主的替代实现

[ADR 0006](0006-toolchain-only-android-migration.md) 要求 Android 宿主由 Kotlin Toolchain 的 `android/app` 与 `kmp/lib` 等价承接原 Gradle 胶水，无法等价承载时停止并带证据重新决策。迁移原型发现 Toolchain 0.15 尚不支持 `localeFilters`、`manifestPlaceholders`、编译型 Android `res` 生成和 connected 仪器测试入口，且 Release 默认行为与旧基线不同。维护者批准采用下述替代实现并继续迁移，不长期保留 Gradle；各项做法与保留的行为差异如下。

## 决策

1. **语言资源过滤**：Toolchain 0.15 无 `localeFilters`，不再从依赖库剥离多语言资源，APK 可能包含额外 locale。应用自身 en/zh 资源与运行时行为不变；待上游支持后重新评估资源过滤。
2. **构建元信息**：Toolchain 0.15 无 `manifestPlaceholders`，移除 manifest 中的 `${zhihuBuildType}`/`${zhihuGitHash}` meta-data。本地 Toolchain 插件 `zhihu-plus-plus-next-android-glue` 从 `app/module.yaml` 的 `versionName`/`versionCode` 与 git/环境哈希生成 APK 资产 `assets/zhihu-build-info.properties`；`AppBuildInfo.android.kt` 在运行期读取版本与 git 信息，并以 `ApplicationInfo.FLAG_DEBUGGABLE` 判断 buildType。版本仍只保存在 `app/module.yaml`。
3. **许可清单与共享资源**：Toolchain 0.15 不支持插件生成编译型 Android `res`，生成的许可清单与外部资源改走 APK assets。`shared-export/resources` 由本地插件复制到 `assets/`；许可清单改由不依赖 Gradle 的脚本 `tools/generate_android_licenses.py` 从 `./kotlin show dependencies -m app --exclude-tests` 的解析结果与 Toolchain Maven 缓存的 POM 生成，并合入 `app/tools/android_full_licenses.py` 的 Full 补充与 Rust 许可；`LicenseManifestReader.android.kt` 改读 `assets/aboutlibraries.json` 而非 `R.raw`。KMP 平台变体去重后约 293 库/47 许可，与旧 Gradle 基线 295 库的差异为省略 debug ui-tooling、去重 3 个平台变体并新增 3 个 Kotlin 运行时条目，许可文本一致；生成结果提交仓库，CI 用 `--check` 校验同步。
4. **R8 与资源收缩**：接受 Toolchain Release 默认启用 R8 与资源收缩（原 Full 基线实际通过 `beforeVariants` 关闭二者），继续使用 `app/proguard-rules.pro` 与 `resourcePackaging.excludes/merges`。这是行为差异，发布包体积与映射文件列为验收点。
5. **Rust/JNI 打包**：本地 Toolchain 插件任务用 `cargo-ndk` 构建 `rs-hf-tokenizer` 的 `arm64-v8a` 与 `x86_64` 原生库并写入 `app/jniLibs/`；`sentence_embeddings` 保持原包名、JNI API 与推理行为，作为 Android-only `kmp/lib` 模块保留。
6. **仪器测试**：Toolchain 0.15 不提供 connected/instrumented Android test APK 入口。使用不依赖 Gradle 的独立脚本，基于 Android SDK build-tools 的 `aapt2`/`javac`/`d8`/`apksigner` 打包 HFTokenizer 仪器测试 APK，并在获准模拟器上通过 `adb shell am instrument` 执行；保留现有 4 个测试方法与断言，CI 保留该 Android JNI 门禁。
7. **格式与文档检查**：本地 Toolchain 插件 `zhihu-plus-plus-next-quality` 调用 ktlint CLI 2.0.0，在 `.editorconfig` 规则下检查，替代 Gradle ktlint；现有文档链接检查脚本保留。
8. **图表传递依赖**：Toolchain 0.15 无传递依赖排除声明，`diagram-layout`、`diagram-parser`、`diagram-render` 及其 `-android` 变体经 HRM 传递进入 APK 与许可清单（旧 Gradle 曾在 RuntimeClasspath 排除）。应用仍按代码块显示 Mermaid，不启用图表渲染；接受体积增加，待上游支持后复核。
9. **签名块依赖清单**：Toolchain 0.15 的签名 Release APK 会在 APK 签名块写入依赖清单（`DependencyInfo`）且无法关闭；作为 F-Droid 等下游知悉的受控差异（开发文档 F-Droid 小节已说明）。

## Considered Options

- 等待 Toolchain 上游补齐能力并暂停迁移：迁移阻塞时间不可控，已确认的替代方案足以继续推进。
- 长期保留 Gradle 或双构建：与 [ADR 0006](0006-toolchain-only-android-migration.md) 的统一构建目标冲突，维护成本翻倍。
- 静默删除或削弱检查：会丢失语言资源约束、构建元信息、许可合规、JNI 测试门禁或格式检查，不可接受。
- 采用不记录的近似实现：未明示的行为差异会在发布和排障中成为隐性风险，必须记录并作为验收点。

## Consequences

- Android 迁移可继续推进并最终删除 Gradle；上述替代实现均为受控差异，不宣称与 Gradle 基线完全等价。许可清单内容等价、已知条目集合差异见上。
- 语言资源过滤、R8/资源收缩、许可清单同步、JNI 打包与格式检查的差异须在开发文档与发布验收中保留说明；图表模块保留与 `DependencyInfo` 同样作为 Toolchain 0.15 的受控差异，待上游支持后复核。
- Toolchain 上游补齐 `localeFilters`、`manifestPlaceholders`、res 生成、传递依赖排除或仪器测试入口后，复核并逐步回退替代实现。
- 不修改旧平台、远端发布资产与既有标签。
