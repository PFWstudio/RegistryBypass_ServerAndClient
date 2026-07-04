# RegistrySyncPurifier (RSP)

**注册表同步净化器** — 让安装了模组的 Fabric 客户端能正常进入精简 Fabric 服务端。

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

## 问题背景

当客户端安装了服务端没有的模组（如 Eternal Nether、Terralith、Stellarity 等），连接精简 Fabric 服务端时会遇到：

`
java.lang.IllegalStateException: Missing element
ResourceKey[minecraft:jukebox_song / eternalnether:wither_waltz]
at DataComponentInitializers.build()
`

服务端同步注册表时缺少客户端模组添加的条目，导致 DataComponents 绑定失败。

## 工作原理

RSP 采用 **双 Mixin 组合策略**：

| Mixin | 目标类 | 作用 |
|---|---|---|
| MixinRegistrySyncManager | Fabric API RegistrySyncManager | 跳过注册表同步（服务端/客户端均可） |
| MixinRegistryDataCollector | RegistryDataCollector | 吞掉 updateComponents 异常，让连接继续 |
| MixinHolderReference | Holder | 组件未绑定时返回空 Map，防止 NPE |

## 安装

将 JAR 放入客户端的 mods/ 目录即可，**无需安装在服务端**。

> 如需同时保护服务端（防止其他模组客户端断线），也可放入服务端 mods/。

## 构建环境

- JDK 25，编译目标 --release 21
- Fabric Loom 1.10.5，Mojang 官方映射
- MixinExtras 0.5.4（Fabric Loader 0.19.3 运行时提供）

## 许可证

**GNU General Public License v3.0**

> Copyright (C) 2026 PFWstudio / Cunzheng1916
>
> This program is free software: you can redistribute it and/or modify
> it under the terms of the GNU General Public License.

详见 [LICENSE](./LICENSE)

## 作者

- **Cunzheng1916** — PFWstudio 团队
