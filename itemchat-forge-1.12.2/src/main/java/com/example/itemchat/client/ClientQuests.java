package com.example.itemchat.client;

import com.feed_the_beast.ftblib.lib.gui.GuiBase;
import com.feed_the_beast.ftblib.lib.gui.IGuiWrapper;
import com.feed_the_beast.ftbquests.client.ClientQuestFile;
import com.feed_the_beast.ftbquests.gui.tree.ButtonQuest;
import com.feed_the_beast.ftbquests.gui.tree.GuiQuestTree;
import com.feed_the_beast.ftbquests.quest.Quest;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

final class ClientQuests {
    static int hovered(GuiScreen screen) {
        if (!(screen instanceof IGuiWrapper)) return 0;
        GuiBase gui = ((IGuiWrapper) screen).getGui();
        if (!(gui instanceof GuiQuestTree)) return 0;
        ButtonQuest button = ((GuiQuestTree) gui).questPanel.mouseOverQuest;
        return button != null && button.isMouseOver() && button.quest != null ? button.quest.id : 0;
    }

    static String title(int id) {
        ClientQuestFile file = ClientQuestFile.INSTANCE;
        Quest quest = file == null ? null : file.getQuest(id);
        return quest == null ? Integer.toHexString(id) : quest.getTitle();
    }

    static boolean open(int id) {
        ClientQuestFile file = ClientQuestFile.INSTANCE;
        Quest quest = file == null ? null : file.getQuest(id);
        if (quest == null) return false;
        if (!ClientQuestFile.existsWithTeam() || (file.disableGui && !file.editingMode)) {
            file.openQuestGui(Minecraft.getMinecraft().player);
            return true;
        }
        if (file.questTreeGui == null) file.refreshGui();
        if (file.questTreeGui == null) return false;
        file.questTreeGui.open(quest, true);
        return true;
    }
}
