# 仅支持 Android 并移除其他平台

> 注：应用 ID 与发布资产名已由 [ADR 0010](0010-rename-to-zhihu-plus-plus-next.md) 更改。

仓库原为覆盖 Android、桌面 JVM、macOS 原生、iOS 与 Web 的跨平台客户端，并维护 Full/Lite 包型与多平台共享源码。决定只保留 Android 支持：其他五个平台宿主（`desktopApp`、`macosApp`、`macosUiDebug`、`iosApp`、`webApp`）及仅服务非 Android 的共享平台源码、构建、CI 与文档从主分支删除，删除前在版本历史打归档标记；Android 只保留 Full 单一构建，移除 Lite 与包型差异，应用 ID 保持 `com.github.zly2006.zhplus`，发布资产名 `zhihu++-full.apk` 保留以兼容既有 Full 客户端自更新。与 Android 功能相关的 `misc/chrome-open-on-pc`、`aigc-vote-server`、`fastlane/metadata/android`、`apk-recompress`、`rs-zse-sign`、`tools/` 保留；仅服务非 Android 的 `misc/chrome-zhihu-ad-filter`、`misc/zhihu-web-bridge`、`misc/emojis` 与 `misc/emoji_mapping.json` 移除。README 与文档改为 Android-only 并注明旧平台停止支持与历史版本入口；CI 保留仍适用的 Android 构建、测试、格式、Rust/JNI 与文档链接检查。端侧离线推理链路本轮保持不变，更换推理后端另立任务。

## Considered Options

- 在仓库内保留非 Android 源码或 `legacy/` 目录并继续构建：长期承担无法等价维护的死代码；历史留档由版本历史与删除前归档满足。
- 保留独立 legacy 分支或仓库保存可构建快照：额外分支同步与维护成本，删除前归档标记已足够恢复。
- 保留 Lite 包型：Full/Lite 的构建变体和能力分支长期保留，与 Android-only 后消除无意义差异相冲突。
- 发布资产改名为 `zhihu++-android.apk`：旧 Full 客户端按 `zhihu++-full.apk` 精确匹配更新资产，改名会中断已有安装的自更新。
- 同时更换端侧推理后端：平台删除与运行时/模型迁移耦合，风险扩大，拆分为后续设计。

## Consequences

- 旧平台代码只能从归档标记或版本历史恢复，主分支不再构建这些平台，其他平台用户不再获得更新。
- Android app 移除 flavor 与 Lite 分支，相关构建、CI 工作流、脚本与文档缩减为 Android；既有发布资产与标签保持不变。
- 共享模块的跨平台源集与平台专属 actual 被删除或移出主分支；后续构建迁移见 ADR 0006。
