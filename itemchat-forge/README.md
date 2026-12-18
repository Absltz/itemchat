# ItemChat · Forge 1.20.1

**English** · [简体中文](./README.zh-CN.md)

Share items and quests in Minecraft chat. Created by Abslt_.

[Download ItemChat 1.3.1](https://github.com/Absltz/itemchat/releases/tag/forge-1.3.1) · [Project overview](../README.md) · [NeoForge 1.21.1](../itemchat-neoforge/README.md)

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4.10 (build version) |
| Java | 17 |
| JEI | 15.x (optional) |
| FTB Quests | 2001.x (optional) |

## Installation

Place the Forge 1.20.1 JAR in your client's `mods` folder. For multiplayer, install it on the server as well. When updating, replace the old ItemChat JAR so each instance has only one copy.

JEI and FTB Quests are optional. To share quests in multiplayer, install FTB Quests and its dependencies on both the client and the server.

## Sharing in chat

- Middle-click an item in your inventory, a chest, or another container. Hover over its name in chat to see the tooltip.
- With JEI, you can also share items from the ingredient list, recipe screens, and bookmarks. Click the item name or `[Check]` in chat to see its recipes.
- With FTB Quests, middle-click a quest icon in the quest book. Click the quest name or `[Check Quest]` in chat to open it.

## Key bindings

Go to **Options → Controls → Key Binds → ItemChat → Share item or quest**. Choose a keyboard key or mouse button, or press Esc to unbind it. You can also hold Shift, Ctrl, or Alt to bind a key combination. Minecraft saves the setting automatically.

ItemChat includes English and Simplified Chinese translations.

## Building from source

Set `JAVA_HOME` to JDK 17 and run the build from this directory.

| Platform | Build command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat build` |
| macOS / Linux | `sh gradlew build` |

The build produces `build/libs/itemchat-1.3.1-forge-1.20.1.jar`.

## License

[GPL-3.0](LICENSE)
