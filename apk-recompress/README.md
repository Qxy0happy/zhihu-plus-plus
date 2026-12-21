# APK 资源重压缩工具

`apk-recompress` 用于重新压缩 APK 中的资源文件，以减小文件体积。它不属于应用当前的打包链路；当前应用打包由 Toolchain 配置（如 `app/module.yaml` 的 `resourcePackaging`）控制资源压缩与裁剪，不再依赖 Gradle。

如需单独使用，参数和压缩范围以 `src/main.rs` 为准。
