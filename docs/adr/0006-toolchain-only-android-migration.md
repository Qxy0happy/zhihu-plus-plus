# Android-only 仓库统一迁移到 Kotlin Toolchain

在只保留 Android 后继续以 Kotlin Toolchain 替换 Gradle：最终所有模块都由 Toolchain 构建，不再保留 Gradle 构建文件或长期双构建。由于 Toolchain 0.15 没有 `android/lib` 产品类型，原 `shared-*` 模块以 `kmp/lib` + `platforms: [android]` 迁入 Toolchain 源目录布局（`src/`、`src@android/`、测试目录），`app` 使用 `android/app`；原 Gradle 胶水（文案生成、许可清单、Rust/JNI 构建、格式检查等）由本地 Toolchain 插件、独立脚本或 CI 步骤等价承接。迁移分阶段并先做原型验证：先完成 Android-only 收敛，再迁共享模块，最后迁 `app` 与胶水并删除 Gradle；若原型确认某能力无法等价承载，停止并带证据重新决策，不擅自保留双构建。

## Considered Options

- 放弃迁移并保留 Gradle：放弃统一构建工具的目标，或继续维护双构建。
- 共享模块改为纯 Android library（`com.android.library`）：Toolchain 0.15 无 `android/lib`，只能留在 Gradle，与统一 Toolchain 冲突。
- 一次性完成平台删减、模块重构与 app 迁移：原型未知项与全仓改动同时暴露，分阶段更容易独立验收。
- 按原 ADR 0004 让 Android app 暂留 Gradle、只迁共享模块：平台收窄后不再有多宿主约束，且 Toolchain `android/app` 已能构建 Android 应用，继续双构建没有收益。

## Consequences

- 共享模块保留 KMP 产品类型但仅声明 Android 平台；单平台 expect/actual 的清理可在后续按需进行。
- 迁移完成前 Gradle 与 Toolchain 共存；完成后删除 Gradle wrapper、`build-logic`、`settings.gradle.kts` 等，Android 构建、发布与检查入口统一为 `./kotlin`。
- 当前 `sentence_embeddings` / `rs-hf-tokenizer` 的推理行为与依赖保持不变，其迁移后的模块归属与打包方式通过原型确定。
- 本地 Toolchain 插件与脚本需要补齐验证，确保现有 Android 行为、许可与资源、测试门禁保持等价。
- 原型确认的 Toolchain 0.15 Android 宿主能力缺口与替代实现见 [ADR 0007](0007-toolchain-android-app-alternatives.md)。
