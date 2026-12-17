package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ItemChat.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ShareKey {
    static final KeyBinding SHARE = new KeyBinding("key.itemchat.share", KeyConflictContext.GUI,
            InputMappings.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE, "key.categories.itemchat");

    private ShareKey() {}

    @SubscribeEvent
    public static void register(FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(SHARE);
    }
}
