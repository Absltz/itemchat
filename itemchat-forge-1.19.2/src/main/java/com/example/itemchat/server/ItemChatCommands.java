package com.example.itemchat.server;

import com.example.itemchat.ItemChat;
import com.example.itemchat.net.ItemChatNetwork;
import com.example.itemchat.net.OpenJeiPacket;
import com.example.itemchat.net.OpenQuestPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ItemChat.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ItemChatCommands {

    private static final String FTB_QUESTS_MOD_ID = "ftbquests";

    private ItemChatCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("itemchat")
                .then(Commands.literal("jei")
                        .then(Commands.argument("item", ResourceLocationArgument.id())
                                .executes(context -> openInJei(context.getSource(),
                                        ResourceLocationArgument.getId(context, "item")))))
                .then(Commands.literal("quest")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(context -> openInFtbQuest(context.getSource(),
                                        StringArgumentType.getString(context, "id"))))));
    }

    private static int openInJei(CommandSourceStack source, ResourceLocation itemId) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        ItemChatNetwork.sendToPlayer(player, new OpenJeiPacket(itemId));
        return 1;
    }

    private static int openInFtbQuest(CommandSourceStack source, String code) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            return 0;
        }

        if (!ModList.get().isLoaded(FTB_QUESTS_MOD_ID)) {
            source.sendFailure(ItemChat.tr("itemchat.msg.no_ftbquests").withStyle(ChatFormatting.RED));
            return 0;
        }

        long questId = FtbQuestServerBridge.parseId(code);
        if (questId == 0L || !FtbQuestServerBridge.questExists(questId)) {
            source.sendFailure(ItemChat.tr("itemchat.msg.quest_not_found", code).withStyle(ChatFormatting.RED));
            return 0;
        }

        ItemChatNetwork.sendToPlayer(player, new OpenQuestPacket(questId));
        return 1;
    }
}
