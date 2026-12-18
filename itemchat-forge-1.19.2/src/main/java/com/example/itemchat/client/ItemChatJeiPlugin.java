package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public final class ItemChatJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ItemChat.id("jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        JeiIntegration.setRuntime(jeiRuntime);
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiIntegration.clearRuntime();
    }
}
