# ItemChat · Forge 1.12.2

**English** · [简体中文](./README.zh-CN.md)

Share items and quests in Minecraft chat. Created by Abslt_.

[Download ItemChat 1.0.0](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.12.2) · [Project overview](../README.md)

## Requirements

Use Minecraft 1.12.2 with Forge 14.23.5.2860 and Java 8.

| Optional mod | Tested version | Features |
| --- | --- | --- |
| JEI | 4.16.1.1013 | Share items from JEI and open recipes from chat |
| FTB Quests | 1202.9.0.15 | Share quests and open them from chat |

The loading tests also used FTBLib 5.4.7.2 and Item Filters 1.0.4.2.

## Installation

Place `itemchat-1.0.0-forge-1.12.2.jar` in your client's `mods` folder. For multiplayer, install it on the server as well. When updating, replace the old ItemChat JAR so each instance has only one copy.

JEI and FTB Quests are optional. To share quests in multiplayer, install FTB Quests and its dependencies on both the client and the server.

## Sharing in chat

- Middle-click an item in your inventory, a chest, or another container. Hover over its name in chat to see the tooltip.
- With JEI, you can also share items from the ingredient list, recipe screens, and bookmarks. Click the item name or `[Check]` in chat to see its recipes.
- With FTB Quests, middle-click a quest icon in the quest book. Click the quest name or `[Check Quest]` in chat to open it.

## Key bindings

Go to **Options → Controls → ItemChat → Share item or quest**. Choose a keyboard key or mouse button, or press Esc to unbind it. You can also hold Shift, Ctrl, or Alt to bind a key combination. Minecraft saves the setting automatically.

ItemChat includes English and Simplified Chinese translations.

## Building from source

Set `JAVA_HOME` to JDK 17 to run Gradle. Install JDK 8 for compilation and tests. If Gradle cannot find it, set `JAVA8_HOME` to the JDK 8 directory.

| Platform | Build command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat clean build` |
| macOS / Linux | `sh gradlew clean build` |

The build produces `build/libs/itemchat-1.0.0-forge-1.12.2.jar`.

## License

[GPL-3.0](LICENSE)
