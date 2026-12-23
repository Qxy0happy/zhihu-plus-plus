# Android 句向量库

本模块是 Android-only `kmp/lib` 模块，包含基于 Rust 的 HuggingFace tokenizer 和基于 LiteRT 的句向量推理能力，供 Zhihu++ Next 使用；不单独产出 AAR。代码来源为 Shubham Panchal 的 [Sentence-Embeddings-Android](https://github.com/shubham0204/Sentence-Embeddings-Android)，保留原包名与 JNI API。

## 模型契约

推理使用 LiteRT 2.5.0（CPU 与 GPU 加速库）。模型为固定 512 序列的 `.tflite`：输入为 int32 `[1, 512]` 的 input_ids、attention_mask 与 token_type_ids，输出为 float32 `[1, 768]` 的 mean-pooled、L2-normalized 句向量；短序列在模块内补零，超长序列保留前 511 个 token 并以 `[SEP]` 截断。优先使用 GPU，环境不支持或 GPU 初始化失败时回退 CPU。模型文件、tokenizer 与校验值由 `SentenceEmbeddingManager` 固定版本管理。

## 开发依赖

- Kotlin Toolchain wrapper（仓库根目录 `./kotlin`）与 Android SDK；
- Android NDK，版本以 `plugins/android-glue` 插件设置中的 `ndkVersion` 为准，通过 SDK Manager 安装；
- [Rust 工具链](https://rustup.rs/)；
- cargo-ndk：`cargo install cargo-ndk`。

### Android Rust 目标

`plugins/android-glue` 的 `BuildRustJni` 任务只包含 `aarch64-linux-android`，生成 `arm64-v8a` 原生库。安装对应目标：

```bash
rustup target add aarch64-linux-android
```

## 构建

在项目根目录执行：

```bash
./kotlin build -m sentence_embeddings
```

该命令只编译模块的 Kotlin 代码，不生成或打包 Rust 原生库。原生库由应用构建（`./kotlin build -m app`）中的 `zhihu-plus-plus-next-android-glue` 插件编译 `rs-hf-tokenizer` 并写入 `app/jniLibs/` 后随 APK 打包。

## 故障排查

仅构建本模块时不会调用 NDK 或 Rust 工具链。构建包含原生库的应用时，找不到 NDK 请确认已安装插件设置的版本；需要显式指定时，将 `ANDROID_NDK_HOME` 或 `ANDROID_NDK_ROOT` 设为该 NDK 的安装目录，否则使用 `ANDROID_HOME` 下对应版本。缺少 Rust 目标或 cargo-ndk 时，按上面的开发依赖补齐。

## 许可

本模块的来源署名与 Apache-2.0 许可见 [LICENSE](LICENSE)。
