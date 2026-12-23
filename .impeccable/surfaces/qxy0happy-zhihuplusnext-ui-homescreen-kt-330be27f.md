---
version: 1
slug: "qxy0happy-zhihuplusnext-ui-homescreen-kt-330be27f"
primary_target: "shared-feature-feed/src/com/github/qxy0happy/zhihuplusnext/ui/HomeScreen.kt"
related_targets: ["shared-ui-components/src/com/github/qxy0happy/zhihuplusnext/ui/components/FeedCardContent.kt","shared-design-system/src/com/github/qxy0happy/zhihuplusnext/theme/AppSkinTokens.kt"]
---

# Home feed — 天光阅览室

- **Scope:** 首页信息流（Home / Follow / HotList / Daily 共用的顶栏、信息流卡片、底栏与浮动控件）；首轮先落地首页与共享主题/卡片。
- **Mode:** operate
- **Audience:** 希望去广告、注重隐私、需要本地掌控推荐与屏蔽的知乎活跃用户。
- **Job:** 快速扫读信息流、判断内容价值、进入阅读，并直观看见当前推荐来源。
- **Proof:** 首屏直接显示推荐来源分格与清楚的文字层级；滚动内容保持正文清晰、元数据紧凑。
- **Constraints:** 仅 Android；遵循系统返回、edge-to-edge、窗口 insets、48dp 触控目标；保留猫标、蓝色加号启动动画与应用图标；收口双皮肤为一套新 UI；用户要求不要液态玻璃，重点考虑质感与协调性，不需要花哨功能。
- **Open decisions:** 设置页、阅读页与评论等后续表面按同一世界扩展；字体资源在构建时确认。

## Direction contract

- **THESIS:** 天光阅览室：用深绿哑光书架色、黄铜台灯与冷白日光建立一间安静、清晰的阅读室，拒绝现有白底蓝胶囊搜索与玻璃模糊的通用信息流。
- **OWN-WORLD:** Committed 深绿 (#0F3D34) 顶栏与主色、日光纸白 (#F4F7F3)、墨色 (#1A2421)、黄铜 (#B7792F) 状态与选中、钢灰 (#5C6B66) 元数据；哑光实色、细钢线、衬线题头配无衬线正文、12–16dp 卡片圆角；不用液态玻璃、模糊、装饰渐变或单侧强调条。
- **STORY:** 读者一眼看清当前推荐来源与内容层级，信任干净的本地信息流，并能无噪声地进入阅读或过滤设置。
- **FIRST VIEWPORT:** 标准 Android 顶栏（搜索 + 头像）置于深绿壳上；其下四格“采光窗”切换本地 / 混合 / Web / 安卓并显示当前来源；日光白信息流以 22sp 衬线题头、15sp 无衬线摘要、紧凑等宽数字元数据排列；标准底栏与 FAB。
- **FORM:** grounded direction 7 of 7; seed:be25c6b353429c5d
- **FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
