package com.example.itemchat;

import com.example.itemchat.net.ItemChatNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;

@Mod(ItemChat.MOD_ID)
public final class ItemChat {

    public static final String MOD_ID = "itemchat";

    public ItemChat() {
        ItemChatNetwork.register();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static MutableComponent tr(String key, Object... args) {
        return Component.translatable(key, args);
    }
}
