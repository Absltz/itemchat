# ItemChat · Forge 1.19.2

**English** · [简体中文](README.zh-CN.md)

Share items and quests in Minecraft chat. Created by Abslt_.

[Download ItemChat 1.0.0](https://github.com/Absltz/itemchat/releases/tag/forge-1.0.0-mc1.19.2) · [Project overview](../README.md)

## Requirements

Use Minecraft 1.19.2 with Forge 43.2.14 and Java 17.

| Optional mod | Build version | Features |
| --- | --- | --- |
| JEI | 11.6.0.1018 | Share items from JEI and open recipes from chat |
| FTB Quests | 1902.5.7-build.326 | Share quests and open them from chat |

## Installation

Place `itemchat-1.0.0-forge-1.19.2.jar` in your client's `mods` folder. For multiplayer, install it on the server as well. When updating, replace the old ItemChat JAR so each instance has only one copy.

JEI and FTB Quests are optional. To share quests in multiplayer, install FTB Quests and its dependencies on both the client and the server.

## Sharing in chat

- Middle-click an item in your inventory, a chest, or another container. Hover over its name in chat to see the tooltip.
- With JEI, you can also share items from the ingredient list, recipe screens, and bookmarks. Click the item name or `[Check]` in chat to see its recipes.
- With FTB Quests, middle-click a quest icon in the quest book. Click the quest name or `[Check Quest]` in chat to open it.

## Key bindings

Go to **Options → Controls → Key Binds → ItemChat → Share item or quest**. Choose a keyboard key or mouse button, or press Esc to unbind it. You can also hold Shift, Ctrl, or Alt to bind a key combination. Minecraft saves the setting automatically.

ItemChat includes English and Simplified Chinese translations.

## Building from source

Set `JAVA_HOME` to JDK 17.

| Platform | Build command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat clean build` |
| macOS / Linux | `sh gradlew clean build` |

The build produces `build/libs/itemchat-1.0.0-forge-1.19.2.jar`.

Run `.\gradlew.bat test -PwithIntegrations` or `sh gradlew test -PwithIntegrations` to include JEI and FTB Quests on the test classpath.

## License

[GPL-3.0](LICENSE)
