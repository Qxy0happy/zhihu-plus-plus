---
name: "Zhihu++ Next — 天光阅览室"
description: "Android 知乎客户端的单一阅读室主题：深绿哑光书架、日光纸面、黄铜状态与衬线题头。"
colors:
  bookcase-green: "#0F3D34"
  bookcase-green-night: "#0C322B"
  reading-green: "#155C4B"
  reading-green-night: "#8FD3BE"
  brass: "#85561D"
  brass-night: "#E0B06A"
  brass-wash: "#ECDDC0"
  brass-wash-night: "#5A3F17"
  paper: "#F3F6F2"
  paper-night: "#0A1310"
  ink: "#1A2421"
  ink-night: "#E4EFEA"
  steel: "#52625C"
  steel-night: "#B2C4BC"
  hairline: "#CBD8D1"
  hairline-night: "#31413B"
  card-paper: "#FAFCF9"
  card-paper-night: "#0F1A16"
  raised-paper: "#E7EEEA"
  raised-paper-night: "#1A2B25"
  shell-ink: "#F3F7F3"
  shell-ink-night: "#E9F4EF"
  error: "#B3261E"
typography:
  display-large:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "40sp"
    fontWeight: 600
    lineHeight: "48sp"
    letterSpacing: "-0.02em"
  display-medium:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "34sp"
    fontWeight: 600
    lineHeight: "42sp"
    letterSpacing: "-0.02em"
  display-small:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "30sp"
    fontWeight: 600
    lineHeight: "38sp"
    letterSpacing: "-0.01em"
  headline-large:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "28sp"
    fontWeight: 600
    lineHeight: "36sp"
  headline-medium:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "24sp"
    fontWeight: 600
    lineHeight: "32sp"
  headline-small:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "22sp"
    fontWeight: 600
    lineHeight: "30sp"
  title-large:
    fontFamily: "Noto Serif SC, serif"
    fontSize: "22sp"
    fontWeight: 600
    lineHeight: "30sp"
    letterSpacing: "-0.01em"
  title-medium:
    fontFamily: "system-ui, sans-serif"
    fontSize: "16sp"
    fontWeight: 500
    lineHeight: "24sp"
  title-small:
    fontFamily: "system-ui, sans-serif"
    fontSize: "14sp"
    fontWeight: 500
    lineHeight: "20sp"
  body-large:
    fontFamily: "system-ui, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "26sp"
  body-medium:
    fontFamily: "system-ui, sans-serif"
    fontSize: "15sp"
    fontWeight: 400
    lineHeight: "25sp"
  body-small:
    fontFamily: "system-ui, sans-serif"
    fontSize: "13sp"
    fontWeight: 400
    lineHeight: "20sp"
  label-large:
    fontFamily: "system-ui, sans-serif"
    fontSize: "14sp"
    fontWeight: 500
    lineHeight: "20sp"
  label-medium:
    fontFamily: "system-ui, sans-serif"
    fontSize: "12sp"
    fontWeight: 500
    lineHeight: "18sp"
    letterSpacing: "0.02em"
    fontFeature: "tnum"
  label-small:
    fontFamily: "system-ui, sans-serif"
    fontSize: "11sp"
    fontWeight: 500
    lineHeight: "16sp"
    letterSpacing: "0.02em"
    fontFeature: "tnum"
rounded:
  small: "8px"
  compact: "10px"
  media: "12px"
  card: "16px"
  input: "18px"
  sheet: "28px"
  pill: "50%"
spacing:
  space-2: "2px"
  space-4: "4px"
  space-6: "6px"
  space-8: "8px"
  space-10: "10px"
  space-12: "12px"
  space-14: "14px"
  space-16: "16px"
  space-20: "20px"
  space-24: "24px"
  space-32: "32px"
  space-40: "40px"
  page-gutter: "16px"
  content-max-width: "560px"
  touch-target: "48px"
components:
  top-bar:
    backgroundColor: "{colors.bookcase-green}"
    textColor: "{colors.shell-ink}"
    padding: "8px 16px"
  recommendation-band:
    backgroundColor: "{colors.bookcase-green}"
    textColor: "{colors.shell-ink}"
    typography: "{typography.label-large}"
    rounded: "{rounded.compact}"
    height: "48px"
  recommendation-tab-active:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.brass}"
    typography: "{typography.label-large}"
    rounded: "{rounded.compact}"
  search-bar:
    backgroundColor: "{colors.raised-paper}"
    textColor: "{colors.steel}"
    typography: "{typography.body-large}"
    rounded: "{rounded.compact}"
    height: "48px"
    padding: "0 12px"
  feed-card:
    backgroundColor: "{colors.card-paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.card}"
    padding: "14px 8px"
  feed-card-title:
    textColor: "{colors.ink}"
    typography: "{typography.title-large}"
  feed-card-summary:
    textColor: "{colors.steel}"
    typography: "{typography.body-medium}"
  feed-card-metadata:
    textColor: "{colors.steel}"
    typography: "{typography.label-small}"
  bottom-bar-item:
    textColor: "{colors.reading-green}"
    typography: "{typography.label-medium}"
  empty-state:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.card}"
    padding: "32px"
  bookcase-header:
    backgroundColor: "{colors.bookcase-green}"
    textColor: "{colors.shell-ink}"
    padding: "8px 16px"
  reading-sheet:
    backgroundColor: "{colors.card-paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.card}"
    padding: "24px 20px 16px"
  reading-action-bar:
    backgroundColor: "{colors.card-paper}"
    textColor: "{colors.steel}"
    height: "52px"
  comment-drawer:
    backgroundColor: "{colors.card-paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sheet}"
---

# Design System: 天光阅览室 (Zhihu++ Next)

## Overview

**Creative North Star: "天光阅览室 (Daylight Reading Room)"**

Zhihu++ Next 是一间安静的阅览室：深绿哑光书架色（`#0F3D34` 浅色 / `#0C322B` 深色）承担主标签页顶栏、搜索页顶栏与阅读页顶栏的外壳，日光纸白（`#F3F6F2` / `#0A1310`）铺开信息流与阅读纸页，墨色（`#1A2421` / `#E4EFEA`）承载文字，黄铜（`#85561D` / `#E0B06A`）只在真实状态与关键动作上点亮。所有表面都是哑光实色，深度由一档纸面色与 0.5dp 细钢线建立，而不是投影、模糊或装饰渐变。

这是一个单一、统一的 Android 主题，不提供双皮肤、自定义主题色、模糊效果开关或 Apple 风格浮栏，也不以“高度可定制”为卖点。首页拒绝白底蓝胶囊搜索与液态玻璃式信息流：搜索框落在深绿外壳内，来源切换用四格“采光窗”呈现；搜索页、关注页、日报与热榜沿用同一外壳和分段带。阅读页把回答与文章放回一张 560dp 连续纸页，右缘黄铜书签带只显示进度，评论从 92% 高的纸面抽屉展开并保留深绿页签头。设置、个人主页与通知等分组页保持纸面页标题与分组卡。猫标、蓝色加号启动动画与应用图标属于产品品牌资产，不随主题改绘。

这套世界同样约束宽屏与旧设备：内容列夹在 560dp 中心列，不使用多栏或重阴影；字体只用两套声音（衬线题头、无衬线正文），在低端设备上也保持清晰与轻量。

**Key Characteristics:**
- 深绿哑光外壳（`primaryContainer`）覆盖主标签页顶栏、搜索页顶栏、阅读页顶栏与评论抽屉页签头，实色、无模糊、无滚动采样着色。
- 日光纸面信息流（`background`）上放扁平的卡片纸（`surfaceContainerLow`）卡片，16dp 圆角、0.5dp 细线描边、零投影。
- 阅读页以 560dp 连续纸页承载标题、作者、元数据与正文；右缘 8dp 黄铜书签带只显示进度，不承担拖动。
- 评论抽屉 92% 高、顶部 28dp 圆角、深绿页签头；评论列表是连续纸面行，不使用嵌套卡片。
- 主标签页、搜索页与评论抽屉共用「采光窗」分段带；黄铜（`secondary`）只用于真实状态、选中与关键动作。
- 题头用随包携带的 Noto Serif SC SemiBold（SIL OFL 1.1），正文与标签用系统无衬线，元数据启用等宽数字（`tnum`）。
- 触控目标至少 48dp；内容列上限 560dp；首页不设单一主操作，因此没有 release FAB；阅读页以底栏按需回归代替常驻主操作。

## Colors

深绿承担外壳与选择，日光纸白承载阅读，黄铜是唯一暖色信号，钢灰负责一切次要信息；错误色沿用 Material 错误语义。

### Primary

- **书架深绿 Bookcase Green**（`#0F3D34` 浅色 / `#0C322B` 深色；AMOLED 下保持 `#0C322B`）：主标签页顶栏、搜索页顶栏、阅读页顶栏、推荐来源带与评论抽屉页签头的连续外壳色（`primaryContainer`），其上文字使用外壳文字色 `#F3F7F3` / `#E9F4EF`。
- **阅读绿 Reading Green**（`#155C4B` 浅色 / `#8FD3BE` 深色）：主操作与选中态（`primary`），用于底栏选中图标与文字、可点击强调文本；浅色 `onPrimary` 为 `#F5FBF8`，深色 `onPrimary` 为 `#07382E`。
- **反相浅绿**（`#8FD3BE` 浅色 / `#155C4B` 深色）：`inversePrimary`，反相表面上的强调。

### Secondary (Brass)

- **黄铜 Brass**（`#85561D` 浅色 / `#E0B06A` 深色）：`secondary`，只用于当前推荐来源文字、选中与关键动作、阅读进度书签带，不做装饰。
- **黄铜浸染 Brass Wash**（`#ECDDC0` 浅色 / `#5A3F17` 深色）：`secondaryContainer`，深色模式下点亮当前推荐来源面板与分段带选中格，以及空状态图标的圆底。
- **黄铜墨 Brass Ink**（`#3E2A0B` 浅色 / `#F7DFB8` 深色）：`onSecondaryContainer`，黄铜浸染底上的文字与图标。

### Neutral

- **日光纸 Paper**（`#F3F6F2` 浅色 / `#0A1310` 深色）：`background` 与 `surface`，信息流与搜索页底色；AMOLED 深色下背景、表面与最低容器改为纯黑 `#000000`，容器高点依次为 `#050A08`、`#07100D`、`#0C1713`、`#11201A`。
- **墨 Ink**（`#1A2421` 浅色 / `#E4EFEA` 深色）：`onBackground` / `onSurface`，题头、正文与作者名。
- **钢灰 Steel**（`#52625C` 浅色 / `#B2C4BC` 深色）：`onSurfaceVariant`，摘要、元数据、未选中导航项与图标。
- **卡片纸 Card Paper**（`#FAFCF9` 浅色 / `#0F1A16` 深色）：`surfaceContainerLow`，信息流卡片、阅读纸页与评论抽屉底色，可与 `containerTint` 合成。
- **抬升纸 Raised Paper**（`#E7EEEA` 浅色 / `#1A2B25` 深色）：`surfaceContainerHigh`，搜索框、评论输入栏与浮动底栏容器。
- **细钢线 Hairline**（`#CBD8D1` 浅色 / `#31413B` 深色）：`outlineVariant`，0.5dp 卡片、纸页、搜索框、分段带与评论行描边；更强边界用 `outline`（`#7F8F89` / `#8A9B94`）。
- **外壳文字 Shell Ink**（`#F3F7F3` 浅色 / `#E9F4EF` 深色）：`onPrimaryContainer`，深绿外壳上的标题、搜索提示、分段标签与图标。
- **错误 Error**（`#B3261E` 浅色 / `#F2B8B5` 深色）：只用于真实错误；错误容器为 `#F9DEDC` / `#8C1D18`。

### Named Rules

**The Bookcase Shell Rule.** 主标签页顶栏、搜索页顶栏、阅读页顶栏、推荐来源带与评论抽屉页签头共用同一块哑光深绿外壳（`primaryContainer`），其上只用外壳文字色（`onPrimaryContainer`）与半透明变体；外壳永远实色，不采样滚动内容，不使用玻璃、模糊、渐变或随滚动变色。

**The Brass Is a Signal Rule.** 黄铜（`secondary`）只表示真实状态与关键动作：当前推荐来源、选中项、主要操作与阅读进度。非当前来源用外壳文字色降透明度（可用 0.78，禁用 0.55），次要信息用钢灰；黄铜不做装饰、不做整块强调、不给非状态图标着色。

## Typography

**Display / Body / Label-Mono Fonts:** 题头与标题使用随包携带的思源宋体简体 SemiBold（Noto Serif SC SemiBold，`noto_serif_sc_semibold.otf`，SIL OFL 1.1），正文与标签使用系统无衬线（sans-serif），元数据标签启用等宽数字（`tnum`）。衬线只出现在 display、headline 与 titleLarge 三档题头，形成清晰的“题头—正文”两声部；随包字体只有一个 SemiBold 字重，不合成额外粗细。

### Hierarchy

- **Display**（Noto Serif SC SemiBold；40/48、34/42、30/38sp；字距 -0.02/-0.02/-0.01em）：用于大型展示页与大号数字；阅读页回答/文章题头使用 displaySmall（30/38sp）。
- **Headline**（Noto Serif SC SemiBold；28/36、24/32、22/30sp）：页面级标题；`AppPageHeader` 使用 headlineMedium（24sp）；个人主页姓名使用 headlineMedium。
- **Title**（titleLarge 22/30sp 衬线 SemiBold，字距 -0.01em；titleMedium 16/24sp、titleSmall 14/20sp 无衬线 Medium）：信息流题头、日报故事题头与评论抽屉标题用 titleLarge；阅读页作者行与卡片标题使用 titleMedium；无衬线 title 档用于普通容器标题。
- **Body**（无衬线常规；bodyLarge 16/26sp、bodyMedium 15/25sp、bodySmall 13/20sp）：摘要用 bodyMedium，搜索提示与正文用 bodyLarge，辅助说明与日报提示用 bodySmall。
- **Label**（无衬线 Medium；labelLarge 14/20sp、labelMedium 12/18sp、labelSmall 11/16sp；后两者字距 +0.02em 且启用 `tnum`）：作者名用 labelMedium，来源/时间/赞同等数字元数据用 labelSmall；采光窗分段标签、搜索筛选与分段控件标签用 labelLarge。

信息流题头随阅读字号设置（`fontSizePercent`）等比缩放字号与行高；摘要以 15sp 为基准按 `fontSizePercent` 缩放字号，行高再乘 `lineHeightPercent`（默认 160% → 24sp），最多 4 行并以省略号截断；元数据不随阅读字号放大。阅读页题头固定 displaySmall，正文由 Markdown 渲染器按阅读字号与行高设置缩放；日报故事题头按 fontSizePercent 缩放。

### Named Rules

**The Two-Voice Rule.** 题头用 Noto Serif SC SemiBold，正文、按钮与标签用系统无衬线，数字元数据用等宽数字（`tnum`）。不把无衬线题头或无衬线正文换成衬线，不给衬线字合成假粗体；信息流题头不超过 titleLarge（22sp），阅读页题头使用 displaySmall（30sp）是唯一例外。

## Layout

所有主标签页（首页、关注、热榜、日报）的顶栏与信息流、搜索页、阅读页纸页与评论抽屉都夹在 560dp 中心列（`ContentMaxWidth`）；设置页分组内容上限 720dp，公告上限 480dp；宽屏两侧露出纸面底色，不新增多栏或侧栏。

- **首屏顺序：** 深绿顶栏（48dp 高搜索框 + 34dp 头像按钮）→ 48dp 高四格推荐来源带 → 信息流卡片列表；顶栏承担系统状态栏 inset，列表底部让出底栏与系统安全区。关注页、日报与热榜使用同一深绿书架顶栏（或配采光窗分段带），仅当前顶层页面设置状态栏图标明暗。
- **留白节奏：** 页面左右 16dp（`PageHorizontalPadding`）；卡片左右外边距 12dp、上下 8dp；卡片内部左右 8dp、上下 14dp；题头与摘要间距 6dp；摘要与缩略图间距 10dp；元数据行内间距 2dp；间距刻度取 2/4/6/8/10/12/14/16/20/24/32/40dp，不使用刻度外的任意值。
- **采光窗分段带：** 首页推荐来源、搜索页签、关注页签与评论页签共用等宽分格带，最小高度 48dp 并满足 48dp 触控目标；分格之间与整条外框使用 0.5dp 半透明外壳文字色；访客态整条禁用并降低未选中文字透明度，选中标签保持可读。
- **搜索页：** 深绿顶栏内依次是 48dp 返回按钮、48dp 搜索框（10dp 圆角、抬升纸底、0.5dp 细线、24dp 搜索图标）与搜索提交按钮；提交后“采光窗”搜索页签留在同一外壳内；结果区使用纸面背景、信息流卡片、筛选卡与居中空状态。
- **阅读页：** 56dp 深绿顶栏承担状态栏 inset，含返回、正文搜索与更多；其下是 560dp 连续纸页，左右外边距 12dp、16dp 圆角、20dp 水平内边距与 24/16dp 垂直内边距；题头 displaySmall 后接 32dp 头像作者行与元数据；右缘 8dp 黄铜书签带显示当前进度；底栏按需回归。评论抽屉高 92%、宽度上限 560dp、顶部 28dp 圆角，列表为连续纸面行。
- **宽屏与长文：** 首页、主标签页、搜索页、阅读页与评论抽屉列上限 560dp，公告上限 480dp，设置页分组内容上限 720dp；不依赖断点切换布局，只靠最大宽度收束。
- **触控：** 最小触控目标 48dp（`TouchTarget`），图标按钮最小 40dp；头像 34dp、作者行 32dp 头像、阅读页作者行 32dp 头像；图标尺寸 16/18/24/32dp。
- **底部空间：** 标准 Material 底栏贴底并处理底部安全区；首页没有单一主操作，因此不设 release FAB，翻页与刷新由可拖动的浮动控件承担（若平台启用）。阅读页底栏处理水平与底部安全区，并让出朗读条高度。

## Elevation & Depth

首页、搜索、阅读、评论抽屉与卡片完全扁平：`ElevationNone = 0.dp`，无投影、无模糊、无玻璃。深度由三层明度（纸面背景 → 卡片纸/抬升纸 → 深绿外壳）与 0.5dp 细钢线建立，而不是阴影；深色模式沿用同一套明度阶梯，AMOLED 只把最低的纸面层压到纯黑。阅读纸页、阅读顶栏、底部操作栏、书签带与评论抽屉均不叠加投影。

**Shadow Vocabulary**
- 首页、搜索、阅读与设置表面：无 `box-shadow`；卡片、纸页、顶栏与抽屉依靠色调差和 0.5dp `outlineVariant` 描边分层。
- 浮动控件是唯一例外：翻页控件使用 4dp、选择工具条使用 6dp 的 Material elevation（`shadowElevation`）；它们不构成纸面内容的阴影体系。浮动底栏为抬升纸底 + 0.5dp 细线的全圆胶囊，无投影。
- 模态遮罩使用 `scrim` `#000000`（评论抽屉 32% 黑）；底部弹层与评论抽屉用色调表面，不用环境阴影。

### Named Rules

**The Hairline Stack Rule.** 抬升一层只做两件事：换一档纸面色（背景 → `surfaceContainerLow` → `surfaceContainerHigh`）并加 0.5dp `outlineVariant` 细线。不叠加投影、毛玻璃、模糊或渐变来区分层次。

## Shapes

圆角克制，随组件体量分层，所有边框统一为 0.5dp（`Hairline`）实线：卡片与阅读纸页 16dp，缩略图与媒体 12dp，紧凑条（搜索框、采光窗分段带）10dp，小元素与九宫格图 8dp，输入框 18dp，底部弹层与评论抽屉 28dp；头像与浮动底栏胶囊保持圆形（50%）。

分割线模式的信息流列表与评论列表使用直角与全宽 0.5dp 分割线，不保留圆角。所有形状都是实色填充 + 细线描边，不使用单侧强调条、斜切、描边虚线或装饰性边框。

## Components

**书架外壳顶栏 (Bookcase Header).** `AppBookcaseHeader` 提供统一的深绿书架外壳：`primaryContainer` 整块背景延伸进状态栏，内容列限宽 560dp 并居中，文字与图标只用 `onPrimaryContainer` 及其透明度变体。首页、搜索页、关注页、热榜、日报与阅读页共用这一外壳；外壳永远实色，不采样滚动内容，不做模糊或渐变。只有当前顶层页面设置状态栏图标明暗，切页时由新页面接管。

**主标签页顶栏 (Main Tab Header).** 首页顶栏是一行 48dp 搜索框与 34dp 头像按钮（间距 8dp，左右 16dp、上下 8dp），头像为空时显示 24dp 人形图标，有未读时右上角叠加错误色 `#B3261E` 徽标。关注页在外壳内放三格采光窗分段带；日报在外壳内放 titleLarge 衬线标题、labelMedium 日期与 48dp 日期按钮；热榜在外壳内放 titleLarge 标题与 labelMedium 说明。所有动作满足 48dp 触控目标。

**采光窗分段带 (Segment Band).** `AppSegmentBand` 承载首页四格推荐来源、搜索页签、关注页签与评论页签：最小高度 48dp，10dp 圆角，外框与分格线为 0.5dp 半透明外壳文字色（0.22）。选中格在浅色下用纸白 `surface` 底 + 黄铜 `secondary` 文字，深色下用黄铜浸染 `secondaryContainer` 底 + `onSecondaryContainer` 文字；选中标签 SemiBold，其余 Medium。非当前标签用外壳文字色 0.78；整条禁用时未选中 0.55 并阻断点击，选中标签仍保持可读；每格是 `Role.Tab`，最多两行省略。

**搜索页 (Search).** 深绿外壳内依次是 48dp 返回按钮、48dp 搜索框与搜索提交按钮；提交后“采光窗”页签留在同一外壳内。搜索框圆角 10dp、`surfaceContainerHigh` 填充加 0.5dp `outlineVariant` 描边，左侧 24dp 搜索图标与 12dp 间距，提示文字 bodyLarge 钢灰。结果区用纸面背景：综合结果复用信息流卡片，筛选入口是 16dp 圆角卡片，人物与话题复用连续纸面行；空落地页居中显示 32dp 搜索图标与 bodyMedium 提示。

**信息流卡片 (Feed Card).** 圆角 16dp 的卡片纸（`surfaceContainerLow` 与 `containerTint` 合成），0.5dp `outlineVariant` 描边、`elevation = 0.dp`，左右外边距 12dp、上下 8dp，内部左右 8dp、上下 14dp。题头用 titleLarge 衬线、墨色，最多按阅读设置缩放；摘要用 bodyMedium、钢灰、最多 4 行，右侧允许 104×72dp 圆角 12dp 缩略图；九宫格图片间距 4dp、单图占 1/3 宽，超出 9 张时右下角叠 55% 黑底 `+N`；底部元数据行包含 24dp 圆形头像、labelMedium 作者名、labelSmall 钢灰元数据与更多菜单按钮，其中作者行在可跳转时保持 48dp 最小触控高度。整卡可点击进入内容、长按打开预览。分割线模式退化为直角条目 + 0.5dp 底部分割线。

**日报故事卡片 (Daily Story Card).** 沿用信息流卡片的 16dp 圆角纸面与 0.5dp 描边；题头用 titleLarge 衬线并按 fontSizePercent 缩放字号与行高，提示行用 bodySmall 钢灰；右侧允许 80dp 方形圆角 12dp 缩略图，间距 10dp。

**阅读页 (Reading Page).** 顶部 56dp 深绿书架外壳含返回、正文搜索与更多；随滚动退场并隐藏状态栏时仍保留外壳 inset，状态栏图标按外壳/纸面切换。正文是一张 560dp 连续纸页：左右外边距 12dp、16dp 圆角、`surfaceContainerLow` 底、0.5dp `outlineVariant` 描边、20dp 水平内边距与 24/16dp 垂直内边距，不使用卡片嵌套或装饰渐变。纸页首屏依次为 displaySmall 衬线题头（带 heading 语义，可点击打开问题）、32dp 头像作者行（titleMedium 作者名、footnote2 简介、48dp 关注按钮）、0.5dp 分隔线、labelMedium 钢灰元数据、正文开头。底栏按需出现，宽屏与横屏保持居中 560dp。

**黄铜书签带 (Reading Bookmark Ribbon).** 固定在阅读纸页右缘的 8dp 轨道内：1dp 半透明细钢线轨道 + 4dp 黄铜 `secondary` 书签带，尾端带 4dp 缺口，最小可见长度 12dp，按 `scrollState.value / maxValue` 增长。它只显示进度，不响应点击或拖动，不进入无障碍语义；浅色用 `#85561D`，深色用 `#E0B06A`。

**底部操作栏 (Reading Action Dock).** 固定底栏最小 52dp，`surfaceContainerLow` 底 + 0.5dp `outlineVariant` 顶线，内容居中限宽 560dp，左右 16dp 留白；赞同、评论、收藏、反对均保持 48dp 触控目标，选中赞同用 `primary` 填充，计数用无衬线及等宽数字。浮动模式为抬升纸底 + 0.5dp 细线的全圆胶囊，不叠加投影；朗读进行时在其上方显示停止按钮。

**评论抽屉 (Comment Drawer).** 从底部展开的纸面抽屉高 92%、宽度上限 560dp、顶部 28dp 圆角，遮罩为 32% 黑；最多保留顶部 8% 背景。页签头使用 `primaryContainer` 深绿外壳：titleLarge 衬线标题（heading 语义）、labelMedium 已加载数量（0.78 外壳文字）、48dp 排序与关闭按钮；存在按句/转发页签时使用采光窗分段带。列表底色为 `surfaceContainerLow`，评论为连续纸面行（强制 `LocalFeedItemSurfaceCards = false`），行间 0.5dp 细钢线，不嵌套卡片；输入栏使用 `surfaceContainer` 底 + 0.5dp 顶线，草稿与 IME 避让保持原行为。

**评论行 (Comment Row).** 36dp 头像列与正文起点固定对齐；作者名 16sp 无衬线粗体并可跳转主页，副标/引用/时间用钢灰；引用句是 `surfaceContainerHigh` 底 + 0.5dp 细线 + 8dp 圆角，不做单侧强调条；点赞与回复使用连接胶囊按钮，选中点赞用 `primary`，其余用 `surfaceContainerHigh`。评论图片按媒体 12dp 圆角排列，不放进嵌套卡片。

**底栏 (Bottom Bar).** 标准 Material 短导航栏，贴底并处理水平与底部安全区；选中项图标与文字用 `primary`（阅读绿），指示器为 12% 透明度的 `primary`，未选中项用 `onSurfaceVariant`（钢灰）。每项标签用 labelMedium，图标 24dp，整项满足 48dp 触控目标。浮动胶囊底栏只用于其它表面，首页保持标准底栏。

**空状态 (Empty State).** 居中纵向排列，左右上下留白 32dp：64dp 圆形底（`secondaryContainer`）内放 24dp 图标（`onSecondaryContainer`），下方 12dp 间距接 titleLarge 题头（带 heading 语义），说明用 bodyMedium 钢灰（间距 4dp），可选动作再隔 16dp。图标底只在该空状态使用圆形，不借用到列表行。

**页面标题 (Page Header).** 左右 16dp、顶部 16dp、底部 8dp；标题用 headlineMedium SemiBold 墨色并带 heading 语义，副标题用 bodyLarge 钢灰，与标题间距 4dp；右侧动作按钮间距 12dp。标题显隐使用淡入 + 垂直展开过渡。设置、个人主页与通知等分组页沿用纸面页标题与分组卡，不使用深绿外壳。

## Do's and Don'ts

### Do:

- **Do** 用 `primaryContainer` 深绿作为主标签页、搜索页、阅读页顶栏与评论抽屉页签头的连续外壳，其上文字只用 `onPrimaryContainer` 及其透明度变体；只有当前顶层页面设置状态栏图标明暗。
- **Do** 用共享的「采光窗」分段带承载首页推荐来源、搜索页签、关注页签与评论页签，保持 48dp 触控目标与可读的选中/禁用对比。
- **Do** 用 16dp 圆角、`surfaceContainerLow` 卡片纸与 0.5dp `outlineVariant` 描边做信息流卡片，并设 `elevation = 0.dp`。
- **Do** 把信息流题头留给 Noto Serif SC SemiBold（titleLarge 22/30sp），摘要与标签用系统无衬线，数字元数据用 `labelSmall` 加 `tnum`；阅读页题头使用 displaySmall 30/38sp。
- **Do** 用 560dp 连续纸页承载阅读正文，用 8dp 黄铜书签带只读展示进度，并用 92% 高、28dp 顶部圆角的纸面抽屉展开评论；设置、个人主页与通知等分组页保持纸面页标题与分组卡。
- **Do** 把首页、主标签页、搜索页、阅读页与评论抽屉列限制在 560dp 居中、页面左右留白 16dp，并保证所有可点击元素至少 48dp。
- **Do** 只在当前推荐来源、选中项、阅读进度与关键动作上使用黄铜 `secondary` / `secondaryContainer`。
- **Do** 按 `fontSizePercent` 与 `lineHeightPercent` 缩放信息流题头和摘要，保留摘要 4 行截断与标题行高同比缩放；阅读页正文跟随阅读字号与行高设置。
- **Do** 在 AMOLED 深色下把背景、表面与最低容器压到 `#000000`，其余层级沿用深色阶梯。

### Don't:

- **Don't** 在首页、搜索、阅读或评论表面使用液态玻璃、背景模糊、装饰渐变、投影或随滚动采样的着色外壳。
- **Don't** 恢复白底蓝胶囊搜索框，或恢复第二套皮肤切换、自定义主题色、模糊效果开关与 Apple 风格浮栏。
- **Don't** 用黄铜做装饰、整块强调或给非状态图标着色；非当前标签用外壳文字色降低透明度（0.78 / 禁用 0.55）。
- **Don't** 在阅读页与评论抽屉嵌套卡片、加单侧强调条或书签带拖动手势，破坏连续纸面与只读进度。
- **Don't** 在首页添加 release FAB 或高饱和彩色卡片底，也不在阅读页恢复常驻主操作。
- **Don't** 把 Miuix 双皮肤分支、旧皮肤 token（`LocalAppSkinTokens`）或玻璃辅助函数写进新界面。
- **Don't** 改绘猫标、蓝色加号启动动画或应用图标来匹配主题。
