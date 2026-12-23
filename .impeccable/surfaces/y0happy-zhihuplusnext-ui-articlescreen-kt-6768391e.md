---
version: 1
slug: "y0happy-zhihuplusnext-ui-articlescreen-kt-6768391e"
primary_target: "shared-feature-content/src/com/github/qxy0happy/zhihuplusnext/ui/ArticleScreen.kt"
related_targets: ["shared-feature-content/src/com/github/qxy0happy/zhihuplusnext/ui/ArticleMainContent.kt","shared-feature-content/src/com/github/qxy0happy/zhihuplusnext/ui/ArticleMainHeader.kt","shared-feature-content/src/com/github/qxy0happy/zhihuplusnext/ui/ArticleActionBar.kt","shared-feature-comments/src/com/github/qxy0happy/zhihuplusnext/ui/CommentScreen.kt","shared-feature-comments/src/com/github/qxy0happy/zhihuplusnext/ui/components/CommentScreenComponent.kt"]
---

# Reading page — 书页长读

- **Scope:** `ArticleScreen` 的回答与文章详情，以及共享评论面板（`CommentScreen` / `CommentScreenComponent`）；不重做问题页、想法、专栏、收藏夹或其他页面。
- **Mode:** read
- **Audience:** 日常在 Android 手机上阅读知乎回答与文章的活跃用户，也覆盖希望本地掌控内容可见性的读者。
- **Job:** 连续、安静地读完一篇回答或文章；需要时查看作者、元数据与互动入口，并展开评论。
- **Proof:** 首屏在顶栏之后直接出现衬线标题、作者行、元数据与正文开头；滚动时深绿顶栏退场，只剩纸面正文与右缘黄铜书签带；评论以独立纸面抽屉展开，保留深绿页签头与 92% 高度。
- **Constraints:** Android / Kotlin Multiplatform Compose；Material 3 结构与系统返回；edge-to-edge 与窗口 insets；48dp 触控目标；正文限宽 560dp；低端设备流畅；保留标题/底栏自动隐藏、翻页、回答横纵切换、评论草稿与 IME 避让；书签带只显示进度、不新增拖动手势；不使用玻璃、模糊、装饰渐变或投影。产品只保留「天光阅览室」单一主题，兼容浅色、深色与 AMOLED 纯黑。
- **Open decisions:** 阅读页与评论抽屉在宽屏上按 560dp 居中列处理；评论条目不使用嵌套卡片，统一为连续纸面行。

## Direction contract

- **THESIS:** 书页长读：把回答与文章放回一间日光阅览室里的一张连续纸页上，用深绿外壳、纸面正文与黄铜书签带建立阅读节奏，拒绝通用的卡片堆叠、白底蓝胶囊与玻璃工具栏。
- **OWN-WORLD:** 深绿书架外壳 `#0F3D34` / `#0C322B`；日光纸底 `#F3F6F2` / `#0A1310`；纸页 `#FAFCF9` / `#0F1A16`；墨色 `#1A2421` / `#E4EFEA`；钢灰 `#52625C` / `#B2C4BC`；黄铜 `#85561D` / `#E0B06A` 只用于书签带、进度与关键状态；0.5dp 细钢线；衬线题头配无衬线正文；哑光实色，无玻璃、模糊、装饰渐变或投影。
- **STORY:** 读者从深绿顶栏落到一张开场即见标题与作者行的纸页上，连续向下阅读；顶栏与底栏退场后，纸面与黄铜书签带接管节奏；需要互动时底栏回归，需要评论时纸面抽屉从底部展开并保留深绿页签头。
- **FIRST VIEWPORT:** 顶部为深绿紧凑顶栏（返回、搜索、更多）并承担状态栏 inset；其下是一张居中纸页，顶部依次是衬线标题、作者行、元数据与正文开头；右缘黄铜书签带显示当前阅读进度；底栏按需出现。
- **FORM:** grounded direction 7 of 7; seed:b78fdd96dfc4839c
- **FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
