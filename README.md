# RegistrySyncPurifier (RSP)

**注册表同步净化器** — 让安装了模组的 Fabric 客户端能正常进入精简 Fabric 服务端。

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

## 问题背景

当客户端安装了服务端没有的模组（如 Eternal Nether、Terralith、Stellarity 等），连接精简 Fabric 服务端时会遇到：

``
java.lang.IllegalStateException: Missing element
ResourceKey[minecraft:jukebox_song / eternalnether:wither_waltz]
at DataComponentInitializers.build()
``

服务端同步注册表时缺少客户端模组添加的条目，导致 +"DataComponents"+@" 绑定失败。

## 工作原理

RSP 采用 **双 Mixin 组合策略**：

| Mixin | 目标类 | 作用 |
|---|---|---|
| +"MixinRegistrySyncManager"+@" | Fabric API +"RegistrySyncManager"+@" | 跳过注册表同步 |
| +"MixinRegistryDataCollector"+@" | +"RegistryDataCollector"+@" | 吞掉 +"updateComponents"+@" 异常 |
| +"MixinHolderReference"+@" | +"Holder$Reference"+@" | 组件未绑定时返回空 Map 防 NPE |

## 安装

将 JAR 放入客户端 **或** 服务端的 +"mods/"+@" 目录。

## 构建

``bash
./gradlew build
``

产出：+"uild/libs/RegistrySyncPurifier-1.0.0.jar"+@"

### 构建环境

- JDK 25，编译目标 +"--release 21"+@
- Fabric Loom 1.10.5，Mojang 官方映射
- MixinExtras 0.5.4（Fabric Loader 0.19.3 运行时提供）

## 跨版本兼容

以 MC 1.21.1 编译，兼容 MC 26.1：
- Mixin 使用 +"	argets = "MojangClassName"`"+@" 字符串指定目标
- +"cleanRefmap"+@" 任务清空 refmap
- 客户端 Mixin 使用 +"@WrapOperation"+@"

## 许可证

**GNU General Public License v3.0**

> Copyright (C) 2026 PFWstudio / Cunzheng1916
>
> This program is free software: you can redistribute it and/or modify
> it under the terms of the GNU General Public License.

详见 [LICENSE](./LICENSE)

## 作者

- **Cunzheng1916** — PFWstudio 团队
