package com.example.itemchat.server;

import com.example.itemchat.ItemChat;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.QuestObjectBase;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

final class FtbQuestServerBridge {

    private FtbQuestServerBridge() {
    }

    static long parseId(String code) {
        return QuestObjectBase.parseCodeString(code);
    }

    static boolean questExists(long questId) {
        ServerQuestFile file = serverQuestFile();
        return file != null && file.get(questId) instanceof Quest;
    }

    static void broadcast(ServerPlayer sender, long questId) {
        MinecraftServer server = sender.getServer();
        if (server == null) {
            return;
        }

        ServerQuestFile file = serverQuestFile();
        if (file == null) {
            return;
        }

        Quest quest = questById(file, questId);
        if (quest == null) {
            sender.sendSystemMessage(ItemChat.tr("itemchat.msg.quest_not_found", QuestObjectBase.getCodeString(questId))
                    .withStyle(ChatFormatting.RED));
            return;
        }

        String code = QuestObjectBase.getCodeString(questId);
        ClickEvent openQuest = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/itemchat quest " + code);

        MutableComponent questLabel = quest.getTitle().copy().withStyle(style -> style
                .withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        ItemChat.tr("itemchat.chat.quest_label.hover")))
                .withClickEvent(openQuest));

        MutableComponent checkButton = ItemChat.tr("itemchat.chat.check_quest").withStyle(style -> style
                .withColor(TextColor.fromLegacyFormat(ChatFormatting.YELLOW))
                .withBold(true)
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        ItemChat.tr("itemchat.chat.check_quest.hover")))
                .withClickEvent(openQuest));

        MutableComponent message = ItemChat.tr("itemchat.chat.share_quest",
                Component.literal(sender.getName().getString()).withStyle(ChatFormatting.AQUA),
                questLabel,
                checkButton);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
        }
    }

    private static Quest questById(ServerQuestFile file, long questId) {
        QuestObject object = file.get(questId);
        return object instanceof Quest quest ? quest : null;
    }

    private static ServerQuestFile serverQuestFile() {
        return ServerQuestFile.INSTANCE;
    }
}
