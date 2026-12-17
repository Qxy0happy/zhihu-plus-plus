# Zhihu++

知乎++ 是面向 Android 的知乎客户端。本文件固定讨论产品行为、平台与协作时使用的术语。

## Language

**宿主**:
承载共享业务与界面、完成 Android 平台装配与交付的应用模块。
_Avoid_: 端（单独指一个应用模块时）

**共享模块**:
以 Kotlin Multiplatform 实现、只面向 Android、在 Android 宿主内被功能模块复用的库模块，承载共享业务、界面与平台契约。
_Avoid_: common 模块（指代业务模块时）
