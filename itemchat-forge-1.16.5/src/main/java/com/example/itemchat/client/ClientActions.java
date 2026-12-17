package com.example.itemchat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class ClientActions {
    private ClientActions() {}

    public static void recipe(ResourceLocation id) {
        if (!ModList.get().isLoaded("jei")) {
            warn("itemchat.msg.no_jei");
            return;
        }
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || !ForgeRegistries.ITEMS.containsKey(id)) {
            warn("itemchat.msg.unknown_item", id);
            return;
        }
        closeChat();
        JeiPluginBridge.show(new ItemStack(item));
    }

    public static void quest(long id) {
        if (!ModList.get().isLoaded("ftbquests")) {
            warn("itemchat.msg.no_ftbquests_client");
            return;
        }
        closeChat();
        QuestClient.open(id);
    }

    private static void closeChat() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ChatScreen) mc.setScreen(null);
    }

    static void warn(String key, Object... args) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(new TranslationTextComponent(key, args).withStyle(TextFormatting.YELLOW), true);
        }
    }
}
