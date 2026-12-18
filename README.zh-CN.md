# ItemChat

[English](README.md) · **简体中文**

将鼠标移到物品或任务上，**按鼠标中键**即可分享到 Minecraft 聊天栏。其他玩家可以悬停查看物品详情，也可以点击消息查看配方或打开任务。

作者为 Abslt_。

## 下载

| 加载器 | Minecraft | Java | 版本 | 下载 |
| --- | --- | --- | --- | --- |
| Forge | 1.12.2 | 8 | 1.0.0 | [下载](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.12.2) |
| Forge | 1.16.5 | 8 | 1.0.0 | [下载](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.16.5) |
| Forge | 1.19.2 | 17 | 1.0.0 | [下载](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.19.2) |
| Fabric | 1.20.1 | 17 | 1.0.0 | [下载](https://github.com/Absltz/itemchat/releases/tag/fabric-1.0.0-mc1.20.1) |
| Forge | 1.20.1 | 17 | 1.3.1 | [下载](https://github.com/Absltz/itemchat/releases/tag/forge-1.3.1) |
| Fabric | 1.21.1 | 21 | 1.0.0 | [下载](https://github.com/Absltz/itemchat/releases/tag/fabric-1.0.0-mc1.21.1) |
| NeoForge | 1.21.1 | 21 | 1.2.3 | [下载](https://github.com/Absltz/itemchat/releases/tag/neoforge-1.2.3) |

## 安装

1. 根据 Minecraft 版本和模组加载器下载对应的 jar 文件。
2. 将文件放入客户端的 `mods` 目录。多人游戏还需在服务端安装。
3. 更新时请移除旧版 ItemChat，每个实例只保留一份。

**Fabric 版需要 Fabric API。** JEI 和 FTB Quests 均为可选模组。多人游戏中使用任务分享功能时，客户端和服务端都需要安装 FTB Quests 及其依赖。

## 在聊天中分享

- **背包与容器** — 用中键点击背包、箱子或其他容器中的物品即可分享。将鼠标悬停在聊天中的物品名上可查看详情。
- **JEI** — 可以分享物品列表、配方界面和书签中的物品。点击聊天中的物品名或 `[检查]` 可查看配方。
- **FTB Quests** — 用中键点击任务书中的任务图标即可分享。点击聊天中的任务名或 `[检查任务]` 可打开对应任务。

## 按键设置

在「选项 → 控制 → 按键绑定 → ItemChat → 展示物品或任务」中修改分享键。Minecraft 1.12.2 和 1.16.5 版可直接在「控制」中找到 ItemChat。

支持鼠标键和键盘键，按 Esc 可解绑。Forge 和 NeoForge 版还可按住 Shift、Ctrl 或 Alt 设置组合键。游戏会自动保存设置。

ItemChat 内置简体中文和英文。

## 从源码构建

各工程可独立构建。根据游戏版本和加载器，进入以下工程目录之一。

 [Forge 1.12.2](itemchat-forge-1.12.2/README.zh-CN.md)、[Forge 1.16.5](itemchat-forge-1.16.5/README.zh-CN.md)、[Forge 1.19.2](itemchat-forge-1.19.2/README.zh-CN.md)、[Fabric 1.20.1](itemchat-fabric-1.20.1/README.zh-CN.md)、[Forge 1.20.1](itemchat-forge/README.zh-CN.md)、[Fabric 1.21.1](itemchat-fabric-1.21.1/README.zh-CN.md) 或 [NeoForge 1.21.1](itemchat-neoforge/README.zh-CN.md)。

将 `JAVA_HOME` 指向下载表中对应版本的 JDK。**Forge 1.12.2 和 1.16.5** 版需将 `JAVA_HOME` 指向 JDK 17 来运行 Gradle，并将 `JAVA8_HOME` 指向 JDK 8 来编译和测试。

| 平台 | 构建命令 |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat build` |
| macOS / Linux | `sh gradlew build` |

构建产物位于 `build/libs/` 目录。

## 许可证

各版本均采用 [GPL-3.0](itemchat-fabric-1.20.1/LICENSE) 许可证，各工程目录下均有完整条款。
