package com.example.itemchat.client;

import dev.ftb.mods.ftblibrary.ui.IScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPositionableButton;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Movable;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestLink;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public final class FtbQuestsIntegration {

    private FtbQuestsIntegration() {
    }

    public record QuestUnderMouse(long questId, Component title) {
    }

    @Nullable
    private static QuestScreen asQuestScreen(Screen screen) {
        if (screen instanceof IScreenWrapper wrapper && wrapper.getGui() instanceof QuestScreen questScreen) {
            return questScreen;
        }
        return null;
    }

    @Nullable
    public static QuestUnderMouse getQuestUnderMouse(Screen screen) {
        QuestScreen questScreen = asQuestScreen(screen);
        if (questScreen == null) {
            return null;
        }

        Widget hovered = questScreen.questPanel.getWidgets().stream()
                .filter(QuestPositionableButton.class::isInstance)
                .filter(Widget::isMouseOver)
                .findFirst()
                .orElse(null);
        if (hovered == null) {
            return null;
        }

        Movable movable = ((QuestPositionableButton) hovered).moveAndDeleteFocus();
        if (!(movable instanceof Quest) && !(movable instanceof QuestLink)) {
            return null;
        }
        if (movable.getMovableID() == 0L) {
            return null;
        }

        return new QuestUnderMouse(movable.getMovableID(), hovered.getTitle().copy());
    }

    public static void openQuest(long questId) {
        ClientQuestFile.openBookToQuestObject(questId);
    }
}
