package com.example.itemchat;

import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObjectBase;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Util;
import net.minecraft.util.text.TranslationTextComponent;

final class QuestBridge {
    private QuestBridge() {}

    private static Quest find(ServerPlayerEntity player, long id) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        Quest quest = file == null || id == 0 ? null : file.getQuest(id);
        if (quest == null) {
            player.sendMessage(new TranslationTextComponent("itemchat.msg.quest_not_found",
                    QuestObjectBase.getCodeString(id)), Util.NIL_UUID);
        }
        return quest;
    }

    static void share(ServerPlayerEntity player, long id, String title) {
        Quest quest = find(player, id);
        if (quest != null) {
            Sharing.quest(player, quest.getCodeString(),
                    title.trim().isEmpty() ? quest.getTitle().getString() : title);
        }
    }

    static int open(ServerPlayerEntity player, String code) {
        Quest quest = find(player, QuestObjectBase.parseCodeString(code));
        return quest == null ? 0 : Messages.send(player, new Messages.OpenQuest(quest.id));
    }
}
