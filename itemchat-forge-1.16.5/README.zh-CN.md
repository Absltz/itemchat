# ItemChat · Forge 1.16.5

[English](README.md) · **简体中文**

在聊天中分享物品和任务。作者为 Abslt_。

[下载 ItemChat 1.0.0](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.16.5) · [项目总览](../README.zh-CN.md)

## 安装

使用 Minecraft 1.16.5、Forge 36.2.39 和 Java 8。将 `itemchat-1.0.0-forge-1.16.5.jar` 放入客户端和服务端的 `mods` 目录。单人游戏只需安装在客户端。

| 可选模组 | 适配版本 | 用途 |
| --- | --- | --- |
| JEI | 7.8.0.1013 | 分享列表、配方页或书签中的物品，点击聊天消息查看配方 |
| FTB Quests | 1605.3.7-build.165 | 分享任务，点击聊天消息定位任务 |

使用任务功能时，客户端和服务端还需安装 FTB Quests 及其依赖。

## 使用

将鼠标移到背包、箱子或 JEI 中的物品上，按鼠标中键分享。悬停聊天中的物品名可查看详情，点击物品名或 `[检查]` 查看配方。

在任务树上将鼠标移到任务图标上，按分享键发送任务。点击任务名或 `[检查任务]` 即可打开对应任务。

在「选项 → 控制 → ItemChat → 展示物品或任务」中修改按键，按 Esc 解绑。

## 构建

使用 JDK 17 启动 Gradle，并安装 JDK 8 用于编译和测试。若 Gradle 未自动识别 JDK 8，将环境变量 `JAVA8_HOME` 指向其安装目录。

在当前目录执行 `.\gradlew.bat clean build`，macOS 或 Linux 使用 `sh gradlew clean build`。成品位于 `build/libs/`。

使用 `.\gradlew.bat test -PwithIntegrations` 可在测试时加载 JEI 和 FTB Quests 的类。

## 许可证

[GPL-3.0](LICENSE)
