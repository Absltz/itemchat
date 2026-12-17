package com.example.itemchat;

import com.example.itemchat.server.ShareServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public final class ItemChat implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(ShareData.ShareItem.TYPE, ShareData.ShareItem.CODEC);
        PayloadTypeRegistry.playC2S().register(ShareData.ShareQuest.TYPE, ShareData.ShareQuest.CODEC);
        PayloadTypeRegistry.playS2C().register(ShareData.OpenJei.TYPE, ShareData.OpenJei.CODEC);
        PayloadTypeRegistry.playS2C().register(ShareData.OpenQuest.TYPE, ShareData.OpenQuest.CODEC);
        ShareServer.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("itemchat", path);
    }

    public static MutableComponent tr(String key, String fallback, Object... args) {
        return Component.translatableWithFallback(key, fallback, args);
    }
}
