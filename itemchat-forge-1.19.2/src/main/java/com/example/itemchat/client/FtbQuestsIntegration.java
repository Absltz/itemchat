package com.example.itemchat.client;

import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.gui.quests.QuestButton;
import dev.ftb.mods.ftbquests.gui.quests.QuestScreen;
import net.minecraft.client.gui.screens.Screen;

public final class FtbQuestsIntegration {
    private FtbQuestsIntegration() {}

    public static long getQuestIdUnderMouse(Screen screen) {
        if (!(screen instanceof IScreenWrapper wrapper) || !(wrapper.getGui() instanceof QuestScreen book)) {
            return 0L;
        }
        // QuestLinkButton also carries the destination quest in this FTB Quests version.
        for (Widget widget : book.questPanel.widgets) {
            if (widget instanceof QuestButton button && button.isMouseOver() && button.quest != null) {
                return button.quest.id;
            }
        }
        return 0L;
    }

    public static void openQuest(long questId) {
        ClientQuestFile.openBookToQuestObject(questId);
    }
}
