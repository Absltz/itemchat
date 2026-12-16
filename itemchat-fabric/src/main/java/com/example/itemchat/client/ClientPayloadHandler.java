package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ClientPayloadHandler {

    private static final String JEI_MOD_ID = "jei";
    private static final String FTB_QUESTS_MOD_ID = "ftbquests";

    private ClientPayloadHandler() {
    }

    public static void openJei(ResourceLocation itemId) {
        Item item = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
        if (item == null) {
            notifyPlayer(ItemChat.tr("itemchat.msg.unknown_item", "未知物品：%s", itemId), ChatFormatting.RED);
            return;
        }
        if (!FabricLoader.getInstance().isModLoaded(JEI_MOD_ID)) {
            notifyPlayer(ItemChat.tr("itemchat.msg.no_jei", "未检测到 JEI，无法查看物品配方。"), ChatFormatting.YELLOW);
            return;
        }

        closeChatScreen();
        JeiIntegration.showRecipes(new ItemStack(item));
    }

    public static void openQuest(long questId) {
        if (!FabricLoader.getInstance().isModLoaded(FTB_QUESTS_MOD_ID)) {
            notifyPlayer(ItemChat.tr("itemchat.msg.no_ftbquests_client", "未检测到 FTB 任务，无法查看该任务。"),
                    ChatFormatting.YELLOW);
            return;
        }

        closeChatScreen();
        FtbQuestsIntegration.openQuest(questId);
    }

    private static void closeChatScreen() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ChatScreen) {
            minecraft.setScreen(null);
        }
    }

    private static void notifyPlayer(Component text, ChatFormatting color) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(text.copy().withStyle(color), false);
        }
    }
}
