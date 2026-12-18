# ItemChat · Fabric 1.20.1

[English](./README.md) · **简体中文**

在聊天里分享物品和任务。作者为 Abslt_。

[下载 ItemChat 1.0.0](https://github.com/Absltz/itemchat/releases/tag/fabric-1.0.0-mc1.20.1) · [项目总览](../README.zh-CN.md)

## 安装

使用 Java 17、Minecraft 1.20.1、Fabric Loader 和 Fabric API。把 `itemchat-1.0.0-fabric-1.20.1.jar` 放入游戏实例的 `mods` 目录。多人游戏需要在服务端和客户端安装。

JEI 和 FTB Quests 均为可选模组。使用任务分享时，客户端和服务端都需要 FTB Quests 及其依赖。

## 使用

- 将鼠标悬停在背包、容器或 JEI 列表、书签、配方页的物品上，按中键分享。悬停聊天中的物品名可查看详情，点击物品名或 `[检查]` 可在 JEI 中查看配方。
- 在任务树上将鼠标移到任务图标上，按中键分享。点击聊天中的任务名或 `[检查任务]` 可打开对应任务。
- 在「选项 → 控制 → 按键绑定 → ItemChat → 展示物品或任务」中改绑键盘键或鼠标键，按 Esc 解绑。

## 构建和测试

使用 JDK 17，在当前目录执行 `.\gradlew.bat clean build`。macOS 或 Linux 使用 `sh gradlew clean build`。成品位于 `build/libs/`。

运行 `.\gradlew.bat test -PwithIntegrations` 可以加载 JEI、FTB Quests 及其依赖进行测试。构建使用的版本见 [gradle.properties](gradle.properties)。

## 许可证

[GPL-3.0](LICENSE)
