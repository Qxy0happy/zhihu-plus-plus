# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

主要用户是希望去广告、注重隐私、需要本地掌控推荐与屏蔽的知乎活跃用户。他们在日常使用知乎时，希望获得不受广告、推广软文、带货和盐选付费内容干扰的阅读与互动体验，同时能够自己决定推荐权重与可见内容。

未确认其他主要用户群体。

## Product Purpose

Zhihu++ Next 是 Qxy0happy 维护的、基于知乎++（zly2006/zhihu-plus-plus）的 Android 第三方知乎客户端。产品把内容推荐完全放在本地计算，独立于知乎算法，并提供屏蔽词、NLP 语义屏蔽、屏蔽用户与话题等能力，把内容选择权交回用户；同时保留阅读、评论、通知、创作、导出、收藏夹、历史与 WebDAV 同步等完整客户端功能。

未确认显式的成功指标；公开承诺是项目持续完善、欢迎 PR，并在低端与旧设备上流畅运行。

## Positioning

在保留完整知乎客户端能力的前提下，推荐计算与内容屏蔽由用户在本地掌控，并过滤广告、推广软文、带货与盐选付费内容。

## Operating Context

- 日常在 Android 手机上使用知乎，覆盖低端与旧设备；项目明确承诺在老年机等旧设备上也能流畅运行。
- 登录方式包括手机验证码、扫码在电脑端登录和手动 Cookie 登录。
- 首页推荐可在 Web / 安卓 / 本地 / 混合模式之间切换，并可切换登录状态与非登录状态下的推荐。
- 本地推荐与 NLP 屏蔽依赖端侧推理（LiteRT 句向量模型），不依赖云端推荐服务。
- 使用 WebDAV 同步备份与恢复屏蔽列表和应用设置；配合浏览器扩展实现「在电脑打开」。
- 开源协作：仓库公开、欢迎 PR；产品事实与需求以维护者 Qxy0happy 的明确方案为准。

## Capabilities and Constraints

- 仅支持 Android：桌面 JVM、macOS、iOS 与 Web 已停止支持；只发布单一 Full APK，Lite 版已停止提供。
- 技术栈为 Kotlin Multiplatform 与 Compose Multiplatform，共享业务与界面，面向 Android 构建；应用 ID 为 `com.github.qxy0happy.zhihuplusnext`。
- 现有能力覆盖信息流与推荐、搜索、内容阅读（含图片查看与数学公式渲染）、朗读与 AI 总结、导出（PDF / 图片 / Markdown / HTML）、内容创作与 Markdown 编辑、评论与通知、个人主页与社区互动、屏蔽系统、AIGC 标记、历史记录、WebDAV 同步与应用内更新等；完整清单见 `README.md`。
- 外观收口为单一「天光阅览室」主题，保留浅色 / 深色 / 跟随系统与 AMOLED 纯黑；双皮肤切换与自定义主题色入口已移除，产品目标不是以“高度可定制”为卖点。
- 已确认的产品取向：不需要高度可定制，要的是一套优秀的 UI。
- 隐私约束：过滤广告、推广软文、带货与盐选专栏；除可在设置中关闭的少量匿名遥测（应用启动次数、启动时间、IP 地址、匿名化后的知乎账号 ID）外，不收集浏览记录、推荐算法输入输出或屏蔽词列表。
- 协议支持 zse96 v2 签名算法，可调用约 99% 的网页端 API，并支持模拟安卓端 API；既有兼容性内部标识需要保持，具体决定见 `docs/adr/0010-rename-to-zhihu-plus-plus-next.md`。
- 术语采用 `GLOSSARY.md`（宿主、共享模块、应用内更新）；UI 与协作边界见 `CLAUDE.md` 与 `docs/ai-ui-design-guide.md`。

## Brand Commitments

- 产品名称：Zhihu++ Next / 知乎++ Next。
- 基于知乎++（zly2006/zhihu-plus-plus），保留上游署名与 AGPLv3 许可；由 Qxy0happy 维护，并在公开说明中注明与上游的关系。
- 应用 ID：`com.github.qxy0happy.zhihuplusnext`；应用内更新源为 `Qxy0happy/zhihu-plus-plus-next`。
- 既有品牌资产：猫标、蓝色加号启动动画、应用图标（`app/ic_launcher-playstore.png` 与 `app/src/main/res/`）。
- 保留上游社区入口（Discord、Telegram）与上游作者徽章。

## Evidence on Hand

- `README.md`：产品定位、功能清单、应用截图链接与遥测说明。
- `fastlane/metadata/android/zh-CN/` 与 `fastlane/metadata/android/en-US/`：商店标题、简介、完整描述与图标。
- `docs/adr/0005-android-only-support.md`、`docs/adr/0010-rename-to-zhihu-plus-plus-next.md`：平台范围与更名决策。
- `docs/ai-ui-design-guide.md`、`docs/development.md`、`CLAUDE.md`、`GLOSSARY.md`：UI 行为边界、构建与协作约定、术语。
- `app/ic_launcher-playstore.png`、`app/src/main/res/`：应用图标与 Android 资源。
- 没有本地用户调研数据、用户量、性能基准或商业数据；不要编造此类证据。

## Product Principles

1. 用户掌控推荐与内容可见性：推荐和过滤在本地完成，权重与屏蔽规则由用户控制，不依赖知乎算法。
2. 无广告与隐私优先：过滤广告、推广软文、带货与盐选付费内容；不收集浏览记录、推荐算法输入输出或屏蔽词列表，遥测仅限可关闭的少量匿名统计。
3. 完整功能不缩水：保留阅读、互动、创作、导出与同步等完整客户端能力。
4. UI 质量优先于可定制广度：不追求高度可定制本身，目标是一套优秀的 UI。
5. 低端与旧设备可用：在旧设备上保持流畅，关注性能与资源占用。
