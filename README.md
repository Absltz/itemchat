# ItemChat

**English** · [简体中文](README.zh-CN.md)

Hover over an item or quest and **click the middle mouse button** to share it in Minecraft chat. Other players can hover over the item name to see its tooltip or click through to a recipe or quest.

By Abslt_

## Downloads

| Loader | Minecraft | Java | Version | Download |
| --- | --- | --- | --- | --- |
| Forge | 1.12.2 | 8 | 1.0.0 | [Download](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.12.2) |
| Forge | 1.16.5 | 8 | 1.0.0 | [Download](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.16.5) |
| Forge | 1.19.2 | 17 | 1.0.0 | [Download](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.19.2) |
| Fabric | 1.20.1 | 17 | 1.0.0 | [Download](https://github.com/Absltz/itemchat/releases/tag/fabric-1.0.0-mc1.20.1) |
| Forge | 1.20.1 | 17 | 1.3.1 | [Download](https://github.com/Absltz/itemchat/releases/tag/forge-1.3.1) |
| Fabric | 1.21.1 | 21 | 1.0.0 | [Download](https://github.com/Absltz/itemchat/releases/tag/fabric-1.0.0-mc1.21.1) |
| NeoForge | 1.21.1 | 21 | 1.2.3 | [Download](https://github.com/Absltz/itemchat/releases/tag/neoforge-1.2.3) |

## Installation

1. Download the JAR that matches your Minecraft version and mod loader.
2. Put it in your client's `mods` folder. For multiplayer, install it on the server as well.
3. If you're updating, remove the old ItemChat JAR so each instance has only one copy.

**Fabric requires Fabric API.** JEI and FTB Quests are optional. To share quests in multiplayer, install FTB Quests and its dependencies on both the client and the server.

## Sharing in chat

- **Inventory and containers** — Middle-click an item in your inventory, a chest, or another container. Hover over its name in chat to see the tooltip.
- **JEI** — Share items from the ingredient list, recipe screens, or bookmarks. Click the item name or `[Check]` in chat to see its recipes.
- **FTB Quests** — Middle-click a quest icon in the quest book. Click the quest name or `[Check Quest]` in chat to open it.

## Key bindings

Go to **Options → Controls → Key Binds → ItemChat → Share item or quest**. On Minecraft 1.12.2 and 1.16.5, look for **ItemChat** directly under **Controls**.

Press a key or mouse button to bind it, or press Esc to unbind it. On Forge and NeoForge, you can also hold Shift, Ctrl, or Alt while choosing a binding. Minecraft saves the setting automatically.

ItemChat includes English and Simplified Chinese translations.

## Building from source

Each version builds independently. Open the project directory for [Forge 1.12.2](itemchat-forge-1.12.2/README.md), [Forge 1.16.5](itemchat-forge-1.16.5/README.md), [Forge 1.19.2](itemchat-forge-1.19.2/README.md), [Fabric 1.20.1](itemchat-fabric-1.20.1/README.md), [Forge 1.20.1](itemchat-forge/README.md), [Fabric 1.21.1](itemchat-fabric-1.21.1/README.md), or [NeoForge 1.21.1](itemchat-neoforge/README.md).

Set `JAVA_HOME` to the JDK listed in the downloads table. For **Forge 1.12.2 and 1.16.5**, use JDK 17 to run Gradle and set `JAVA8_HOME` to JDK 8 for compilation and tests.

| Platform | Build command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat build` |
| macOS / Linux | `sh gradlew build` |

The built JAR is in `build/libs/`.

## License

All versions use [GPL-3.0](itemchat-fabric-1.20.1/LICENSE). Each project directory includes a copy of the license.
