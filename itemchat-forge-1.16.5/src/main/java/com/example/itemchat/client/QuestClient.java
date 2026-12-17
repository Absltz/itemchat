package com.example.itemchat.client;

import com.example.itemchat.Messages;
import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.gui.quests.QuestButton;
import dev.ftb.mods.ftbquests.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Quest;
import net.minecraft.client.gui.screen.Screen;

final class QuestClient {
    private QuestClient() {}

    static Messages.ShareQuest hovered(Screen screen) {
        if (!(screen instanceof IScreenWrapper)) return null;
        Object gui = ((IScreenWrapper) screen).getGui();
        if (!(gui instanceof QuestScreen)) return null;
        QuestScreen book = (QuestScreen) gui;
        for (Widget widget : book.questPanel.widgets) {
            if (widget instanceof QuestButton && widget.isMouseOver()) {
                Quest quest = ((QuestButton) widget).quest;
                if (quest != null && quest.id != 0) {
                    return new Messages.ShareQuest(quest.id, quest.getTitle().getString());
                }
            }
        }
        return null;
    }

    static void open(long id) {
        ClientQuestFile file = ClientQuestFile.INSTANCE;
        if (!ClientQuestFile.exists() || file.questScreen == null || file.getQuest(id) == null) {
            ClientActions.warn("itemchat.msg.quest_not_found", Long.toHexString(id));
            return;
        }
        if ((file.disableGui && !file.canEdit()) || file.self.isLocked()) {
            file.openQuestGui();
            return;
        }
        file.questScreen.open(file.getQuest(id), true);
    }
}
