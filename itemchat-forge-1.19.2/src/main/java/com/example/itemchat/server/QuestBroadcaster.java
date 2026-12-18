package com.example.itemchat.server;

import com.example.itemchat.ItemChat;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

public final class QuestBroadcaster {

    private static final String FTB_QUESTS_MOD_ID = "ftbquests";

    private QuestBroadcaster() {
    }

    public static void broadcast(ServerPlayer sender, long questId) {
        if (questId == 0L) {
            return;
        }

        if (!ModList.get().isLoaded(FTB_QUESTS_MOD_ID)) {
            sender.sendSystemMessage(ItemChat.tr("itemchat.msg.no_ftbquests")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        FtbQuestServerBridge.broadcast(sender, questId);
    }
}
