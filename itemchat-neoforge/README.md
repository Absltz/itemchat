# ItemChat · NeoForge 1.21.1

**English** · [简体中文](./README.zh-CN.md)

Share items and quests in Minecraft chat. Created by Abslt_.

[Download ItemChat 1.2.3](https://github.com/Absltz/itemchat/releases/tag/neoforge-1.2.3) · [Project overview](../README.md) · [Forge 1.20.1](../itemchat-forge/README.md)

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.259 (build version) |
| Java | 21 |
| JEI | 19.x (optional) |
| FTB Quests | 2101.x (optional) |

## Installation

Place the NeoForge 1.21.1 JAR in your client's `mods` folder. For multiplayer, install it on the server as well. When updating, replace the old ItemChat JAR so each instance has only one copy.

JEI and FTB Quests are optional. To share quests in multiplayer, install FTB Quests and its dependencies on both the client and the server.

## Sharing in chat

- Middle-click an item in your inventory, a chest, or another container. Hover over its name in chat to see the tooltip.
- With JEI, you can also share items from the ingredient list, recipe screens, and bookmarks. Click the item name or `[Check]` in chat to see its recipes.
- With FTB Quests, middle-click a quest icon in the quest book. Click the quest name or `[Check Quest]` in chat to open it.

## Key bindings

Go to **Options → Controls → Key Binds → ItemChat → Share item or quest**. Choose a keyboard key or mouse button, or press Esc to unbind it. You can also hold Shift, Ctrl, or Alt to bind a key combination. Minecraft saves the setting automatically.

ItemChat includes English and Simplified Chinese translations.

## Building from source

Set `JAVA_HOME` to JDK 21 and run the build from this directory.

| Platform | Build command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat build` |
| macOS / Linux | `sh gradlew build` |

The build produces `build/libs/itemchat-1.2.3-neoforge-1.21.1.jar`.

## License

[GPL-3.0](LICENSE)
