# Zhihu++ Next · 注重隐私与无广告的知乎客户端

[![Release](https://img.shields.io/github/v/release/Qxy0happy/zhihu-plus-plus-next)](https://github.com/Qxy0happy/zhihu-plus-plus-next/releases)
[![License](https://img.shields.io/badge/license-AGPL--3.0--only-blue)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android-lightgrey)

Zhihu++ Next 由 Qxy0happy 维护，是基于 [Zhihu++](https://github.com/zly2006/zhihu-plus-plus) 的 Android 客户端。

去广告、去推广软文、去带货、去盐选专栏的 Android 知乎客户端。其他平台已停止支持，历史版本见 [Releases](https://github.com/Qxy0happy/zhihu-plus-plus-next/releases)。

Zhihu++ Next 的本地推荐算法把内容推荐完全放在本地进行，独立于知乎算法，可自由定制各种推荐权重，把选择权交回用户。支持手机端 / 网页端 / 混合等多种推荐方案，以及屏蔽词、AI 屏蔽回答、屏蔽用户、屏蔽话题、搜索筛选、AIGC 标记和内容创作。

本项目仍在持续完善，欢迎 PR。

## 目录

- [应用截图](#应用截图)
- [下载](#下载)
- [功能](#功能)
- [遥测](#遥测)
- [开发](#开发)
- [其他客户端](#其他客户端)
- [贡献者](#贡献者)

## 应用截图

| 首页 | 关注 | 日报 | 个人主页 | 文章 |
| --- | --- | --- | --- | --- |
| ![首页截图](fastlane/metadata/android/zh-CN/images/phoneScreenshots/1_home.jpg) | ![关注截图](fastlane/metadata/android/zh-CN/images/phoneScreenshots/2_follow.jpg) | ![日报截图](fastlane/metadata/android/zh-CN/images/phoneScreenshots/3_daily.jpg) | ![个人主页截图](fastlane/metadata/android/zh-CN/images/phoneScreenshots/4_people.jpg) | ![文章截图](fastlane/metadata/android/zh-CN/images/phoneScreenshots/5_article.jpg) |

<div style="  display: flex; flex-flow: column; max-width: 520px; margin: auto; align-items: center" align="center">
  <img height="320" alt="知乎++ Next 在老年机上都能流畅运行" src="https://github.com/user-attachments/assets/e85e899c-d899-4309-8382-2a2aee25a1f9" />
  <div>
    知乎++ Next 在老年机上都能流畅运行 photo by @zeky
  </div>
</div>

## 下载

告别知乎 110MB+ 的 Android 客户端，提供单一 Full APK。

- [正式版](https://github.com/Qxy0happy/zhihu-plus-plus-next/releases)
- [最新开发版（nightly）](https://github.com/Qxy0happy/zhihu-plus-plus-next/releases/tag/nightly)

> **从旧版本迁移**
>
> 本版本使用新的应用 ID `com.github.qxy0happy.zhihuplusnext`，无法覆盖安装或自动更新旧版本，旧应用数据不会自动迁移。首次使用请手动安装，并重新登录与配置。

| 平台 | 产物 | 状态 |
| --- | --- | --- |
| Android | Full APK | 稳定 |

其他平台（桌面 JVM、macOS、iOS 与 Web）已停止支持，历史版本可在 [Releases](https://github.com/Qxy0happy/zhihu-plus-plus-next/releases) 中查看。

> **关于 Lite 版**
>
> Lite 版已停止提供，新版本只发布 Full APK。Full 版使用 LiteRT 在端侧执行离线推理，支持基于 LLM embedding 的智能内容过滤（功能仍在持续演进）。
>
> 界面已统一为「天光阅览室」主题，可在外观设置中切换浅色、深色或跟随系统，并支持 AMOLED 纯黑。

## 功能

### 登录与账号

- 手机验证码登录
- 扫码在电脑端登录
- 手动设置 Cookie 登录

### 信息流与推荐

- 首页推荐支持 Web / 安卓 / 本地 / 混合模式
- 可切换**登录状态 / 非登录状态**下的推荐，防止信息茧房
- 关注页（推荐 / 动态，可显示动态来源）、热榜、知乎日报
- 搜索（热搜、历史、排序 / 类型 / 时间筛选）
- 智能内容过滤、质量过滤、反向屏蔽、过滤统计与屏蔽记录
- **屏蔽知乎盐选付费内容**

### 内容浏览

- 阅读回答、文章
- 问题详情页（排序、关注、日志、分享、评论）
- 想法（Pin）详情页（点赞、评论、分享、话题、投票）
- 收藏夹及收藏夹内容
- 「在电脑打开」：发送到私密收藏夹，用浏览器扩展直接打开最新一条（[说明](docs/open-on-pc.md)）
- 在用户主页内搜索 TA 的创作
- 历史记录（在线历史 + 本地历史，支持删除）
- 知乎官方认证徽章
- 应用内播放知乎视频

### 阅读

- 朗读内容（听文章 / 听回答）
- 回答页长按保存图片，**无水印**
- 回答切换手势（上下 / 左右）与「下一个回答」按钮
- 滚动隐藏系统状态栏（Android，向上滑动隐藏，向下滑动或回到顶部恢复，顶栏与正文位置保持不变）
- AI 总结内容
- **导出内容**（PDF / 图片 / Markdown / HTML），支持导出整个收藏夹
- 长按划线高亮与对选中内容发表句评
- 图片查看器支持 GIF 与多图滑动切换
- 数学公式渲染（LaTeX，内置 KaTeX 字体）
- 可调节正文段间距
- 可拖动滚动条，上划 / 下划自动隐藏操作按钮

### 内容创作

- 写回答、编辑已有回答、发布文章、发布想法（Pin）与发起提问，支持本地草稿保存
- Markdown 编辑、预览、插入图片与快捷格式工具栏

### 社区互动

- 个人主页（含关注订阅板块）、关注 / 特别关注 / 拉黑用户、屏蔽推荐
- 话题详情页（讨论 / 想法切换、排序、关注与发想法）
- 查看回答赞同者列表，以及关注的人赞同
- 评论区（含子评论、句评、转发、排序、点赞、表情显示，支持 `@` 提及、插入链接，以及发送照片、贴纸与语音评论）
- 通知（分类、红点设置、全部标记已读、自动标记已读、通知筛选与私信）
- 可记名标记疑似 AIGC 内容，并查看有效标记和投票人
- 表情包：经典表情 `[惊喜]` 强势回归

### 屏蔽系统

- 屏蔽词（支持正则表达式）
- NLP 屏蔽词（基于 LLM embedding 与向量相似度）
- 屏蔽用户（含评论、问题回答等场景）
- 屏蔽话题（含想法流）
- **导出 / 导入屏蔽词**，支持跨设备迁移
- 屏蔽历史记录

### 体验

- 基于 Kotlin Multiplatform 与 Compose Multiplatform 共享业务与界面，面向 Android 构建
- 统一的「天光阅览室」界面：深绿外壳、日光纸面、黄铜状态与衬线题头；支持浅色 / 深色 / 跟随系统与 AMOLED 纯黑
- WebDAV 同步备份与恢复屏蔽列表和应用设置
- 支持 zse96 v2 签名算法，可调用约 99% 的网页端 API
- 支持模拟安卓端 API 调用
- Deep Link 与剪贴板链接识别跳转
- 二维码扫码结果展示和复制，可提取网址、Wi-Fi 密码等
- 主界面横滑切换标签页、双击快速**点赞**或**打开评论区**、点击底部导航栏回到顶部 / 刷新
- 防沉迷提醒、翻页手势/快捷键与自定义初始页面

## 遥测

若您同意（可在设置中关闭），本应用会收集少量匿名数据用于统计使用量。拒绝遥测不影响任何功能。

- 应用启动次数
- 应用启动时间
- 您的 IP 地址
- 经 SHA256 匿名化后的知乎账号 ID（若已登录）

除此之外不会收集任何其他数据，包括但不限于浏览记录、推荐算法的输入输出、屏蔽词列表。

## 开发

- 协作约定与构建、验证边界见 [CLAUDE.md](CLAUDE.md)
- 构建环境、本地入口与测试职责见 [开发说明](docs/development.md)
- 平台能力与验收边界见 [平台能力](docs/platform-capabilities.md)

本地构建使用仓库根目录的 Kotlin Toolchain wrapper：

```bash
./kotlin build -m app -v debug
./kotlin test
```

## 其他客户端

如果对其他知乎客户端感兴趣，这些客户端都无需 root，也欢迎尝试：

- [Hydrogen](https://github.com/zhihulite/Hydrogen)
- [Zhihu--](https://github.com/huamurui/zhihu-minus-minus)
- [Zhihu++ Swift 版（iOS）](https://github.com/kangyun1994/zhihu-plus-plus-swift)
- [Zhihu++ HMOS（鸿蒙版）](https://github.com/zhuoyi233/zhihu-plus-plus-HMOS)

以上项目与知乎++ Next 没有隶属或背书关系。

## 贡献者

感谢所有为 Zhihu++ 及 Zhihu++ Next 做出贡献的开发者与用户，正是你们让这个项目持续变得更好。也感谢每一位使用、反馈和传播知乎++ Next 的用户，你们的支持是这个项目继续前进的动力。

[![Contributors](https://ghcontrib.pages.dev/image?repo=Qxy0happy/zhihu-plus-plus-next)](https://github.com/Qxy0happy/zhihu-plus-plus-next/graphs/contributors)
