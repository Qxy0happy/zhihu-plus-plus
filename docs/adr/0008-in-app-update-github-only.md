# 应用内更新只信任本仓库 GitHub Releases

应用内更新以本仓库 `Qxy0happy/zhihu-plus-plus-next` 的 GitHub Releases 为唯一更新源，只保留正式版通道，不再查询 `redenmc.com` 元数据、不解析夸克网盘链接，也不提供国内镜像或外部打开按钮。下载后强制校验发布摘要中的 SHA-256、APK 包名、内嵌 `versionName` 与发布 tag 一致、`versionCode` 高于已安装版本，以及 APK 签名证书与当前应用一致；任一项不满足都拒绝安装，签名不一致时提示手动迁移。自动检查保持默认关闭，只提示不自动下载。本仓库使用独立 fork 签名证书，不承诺与 `zly2006/zhihu-plus-plus` 旧安装无缝覆盖升级。

## Considered Options

- 保留 `redenmc.com` 元数据优先、`cn_download_url` 镜像按钮与夸克网盘回退：国内连接 GitHub 的可用性更好，但第三方元数据与多条下载渠道扩大信任边界，与只从 GitHub Release 下载并在本地校验的目标冲突，故删除。
- 保留 Nightly 通道：`nightly` 预发布以 `999.0.0-nightly` 始终高于正式版，需要长期维护更新通道与版本语义分支；本次只保留正式版，Nightly release 仍可由 CI 发布供手动下载。
- 只校验包名与可选 SHA-256：实现简单并兼容旧发布，但无法阻止非本应用签名的 APK 被交给系统安装器；现有发布均已带摘要，改为强制要求摘要与签名证书匹配。
- 改用上游相同签名以无缝接替旧安装：需要持有上游签名密钥；当前 fork 以独立证书发布，无法覆盖安装上游签名应用，接受一次性手动迁移，不尝试绕过平台签名规则。
- 重写下载与安装流程：现有状态机、取消与系统安装器交付已满足需求，本次只收敛来源、校验与失效分支。

## Consequences

- 可访问 GitHub 的用户可以直接在应用内下载更新；无法稳定访问 GitHub 时只能通过 GitHub Token 缓解 API 限流，下载连通性不再有应用内镜像兜底。
- 已安装上游签名版本的用户不能用本仓库 APK 覆盖安装；卸载旧版会清除应用数据，需在迁移前自行备份。其它签名构建（包括 F-Droid 签名）同样会被证书校验拒绝并提示。
- 更换 applicationId 后，旧版无法升级到新应用，旧数据也不迁移；需手动安装并重新登录与配置（见 [ADR 0010](0010-rename-to-zhihu-plus-plus-next.md)）。
- 缺少 `zhihu++-next-full.apk`、缺少 sha256 摘要或元数据无效的发布无法更新；发布 tag 与 APK 内嵌版本不一致的构建会被拒绝。
- Nightly release 仍可由 CI 产生，但应用不再检查 Nightly 更新；相关设置与失效的跨平台分支一并删除。
