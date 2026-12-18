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
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class ClientPayloadHandler {

    private static final String JEI_MOD_ID = "jei";
    private static final String FTB_QUESTS_MOD_ID = "ftbquests";

    private ClientPayloadHandler() {
    }

    public static void openJei(ResourceLocation itemId) {
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) {
            notifyPlayer(ItemChat.tr("itemchat.msg.unknown_item", itemId), ChatFormatting.RED);
            return;
        }
        if (!ModList.get().isLoaded(JEI_MOD_ID)) {
            notifyPlayer(ItemChat.tr("itemchat.msg.no_jei"), ChatFormatting.YELLOW);
            return;
        }

        closeChatScreen();
        JeiIntegration.showRecipes(new ItemStack(item));
    }

    public static void openQuest(long questId) {
        if (!ModList.get().isLoaded(FTB_QUESTS_MOD_ID)) {
            notifyPlayer(ItemChat.tr("itemchat.msg.no_ftbquests_client"),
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
