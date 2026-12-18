package com.example.itemchat;

import com.example.itemchat.server.ShareServer;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public final class ItemChat implements ModInitializer {
    public static final ResourceLocation SHARE_ITEM = id("share_item");
    public static final ResourceLocation SHARE_QUEST = id("share_quest");
    public static final ResourceLocation OPEN_JEI = id("open_jei");
    public static final ResourceLocation OPEN_QUEST = id("open_quest");
    public static final int MAX_TITLE = 200;

    @Override
    public void onInitialize() {
        ShareServer.register();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation("itemchat", path);
    }

    public static MutableComponent tr(String key, String fallback, Object... args) {
        return Component.translatableWithFallback(key, fallback, args);
    }
}
