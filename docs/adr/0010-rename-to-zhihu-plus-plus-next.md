# 更名为 Zhihu++ Next 并更换标识

仓库与 GitHub 仓库更名为 `Qxy0happy/zhihu-plus-plus-next`，应用显示名改为 `Zhihu++ Next` / `知乎++ Next`。应用归属改为 Qxy0happy 维护，公开说明基于知乎++（`zly2006/zhihu-plus-plus`）。

## 决策

- `applicationId`、Android namespace 与源码包根统一改为 `com.github.qxy0happy.zhihuplusnext`，保留原有子包结构；`app`、`shared*`、`plugins` 模块与测试源码随包迁移。
- 本地构建插件 ID 改为 `zhihu-plus-plus-next-android-glue`、`zhihu-plus-plus-next-app-strings`、`zhihu-plus-plus-next-quality`；Compose 资源包名改为 `com.github.qxy0happy.zhihuplusnext.shared_feature_settings.generated.resources` 与 `com.github.qxy0happy.zhihuplusnext.uicomponents.generated.resources`。
- 应用内更新源改为 `Qxy0happy/zhihu-plus-plus-next`，正式版更新资产名改为 `zhihu++-next-full.apk`，调试产物名改为 `zhihu++-next-debug.apk`；CI、脚本、测试与文档同步更新。
- 更换 applicationId 视为独立新应用发布：不实现旧包数据自动迁移，文档提示首次使用需重新安装、登录与配置；旧版本无法自动更新到新仓库。
- 所有用户可见的本应用名称、本地化文案、通知、导出署名与导出目录、README、fastlane 与浏览器扩展显示名改为 Next；明确指代上游项目的名称保持 `Zhihu++`。
- 以下兼容性内部标识保持不变：设置文件头 `#Zhihu++ typed settings 1`、收藏夹识别 description `com.github.zly2006.zhplus.openinbrowser`、通知通道 ID `zhihu_system_*`、HTTP User-Agent `Zhihu++/<version>`、徽章图标 URI `zhplus://...`。
- 源码许可证头保持原样并保留 zly2006 的版权声明；README、关于页（新增可点击的“基于 Zhihu++”上游链接）、登录提示与 GitHub 仓库描述注明由 Qxy0happy 维护、基于知乎++。保留 zly2006 的上游作者徽章，但标题固定为上游名称。
- 保留 Discord 与 Telegram 上游社区入口；`tools/update_community_credits.py` 的数据源保持 `zly2006/zhihu-plus-plus`。README 中本项目自身入口链接改到新仓库。

## Considered Options

- 保留旧 `applicationId` 与包名，只改显示名和链接：无法体现新的维护者与产品名；本次按明确决定采用全新包名。
- 自动迁移旧包私有数据：需要跨应用存储访问或额外迁移协议，且旧包已被新 applicationId 隔离；本次接受一次性手动重新配置。
- 同步更改兼容性内部标识：会破坏旧设置文件、Chrome 扩展、已有收藏夹、通知偏好与历史协议；本次保持兼容。
- 删除上游版权与作者信息或替换上游社区入口：违反 AGPL 的版权声明保留要求并切断上游归属；本次保留版权头、上游作者徽章、上游说明与社区入口，只把本应用作者改为 Qxy0happy。

## Consequences

- 已安装 `com.github.zly2006.zhplus` 的用户无法覆盖安装新包，也无法由旧版本自动更新；需要手动安装新应用，旧应用数据不会迁移。
- 旧版本客户端的更新校验固定指向旧仓库与旧资产名，无法接受新仓库的发布资产。
- 新包名前缀与构建插件、Compose 资源包名生效后，所有跨模块 import、ProGuard 规则、测试与构建脚本都使用新名称。
- 上游历史 issue 链接与版权声明继续使用 `zly2006/zhihu-plus-plus`；本项目自身入口链接使用 `Qxy0happy/zhihu-plus-plus-next`。
