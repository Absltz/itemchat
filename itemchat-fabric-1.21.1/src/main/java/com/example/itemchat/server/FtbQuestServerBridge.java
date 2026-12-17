package com.example.itemchat.server;

import com.example.itemchat.ItemChat;
import dev.ftb.mods.ftbquests.api.FTBQuestsAPI;
import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestLink;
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
        BaseQuestFile file = serverQuestFile();
        return file != null && resolveQuest(file, questId) != null;
    }

    static void broadcast(ServerPlayer sender, long questId, String clientTitle) {
        MinecraftServer server = sender.getServer();
        if (server == null) {
            return;
        }

        BaseQuestFile file = serverQuestFile();
        if (file == null) {
            return;
        }

        Quest quest = resolveQuest(file, questId);
        if (quest == null) {
            sender.sendSystemMessage(ItemChat.tr("itemchat.msg.quest_not_found",
                            "找不到这条 FTB 任务：%s", QuestObjectBase.getCodeString(questId))
                    .withStyle(ChatFormatting.RED));
            return;
        }

        String code = quest.getCodeString();
        ClickEvent openQuest = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/itemchat quest " + code);

        MutableComponent questLabel = clientTitle.isBlank() ? quest.getTitle().copy() : Component.literal(clientTitle);
        questLabel.withStyle(style -> style
                .withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        ItemChat.tr("itemchat.chat.quest_label.hover", "点击在 FTB 任务中查看这条任务")))
                .withClickEvent(openQuest));

        MutableComponent checkButton = ItemChat.tr("itemchat.chat.check_quest", "[检查任务]").withStyle(style -> style
                .withColor(TextColor.fromLegacyFormat(ChatFormatting.YELLOW))
                .withBold(true)
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        ItemChat.tr("itemchat.chat.check_quest.hover", "点击打开 FTB 任务书并定位到这条任务")))
                .withClickEvent(openQuest));

        MutableComponent message = ItemChat.tr("itemchat.chat.share_quest",
                "[任务] %1$s 展示了 %2$s %3$s",
                Component.literal(sender.getName().getString()).withStyle(ChatFormatting.AQUA),
                questLabel,
                checkButton);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
        }
    }

    private static Quest resolveQuest(BaseQuestFile file, long id) {
        QuestObject object = file.get(id);
        if (object instanceof Quest quest) {
            return quest;
        }
        if (object instanceof QuestLink link) {
            return link.getQuest().orElse(null);
        }
        return null;
    }

    private static BaseQuestFile serverQuestFile() {
        return FTBQuestsAPI.api().getQuestFile(false);
    }
}
