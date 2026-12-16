package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.ShareData;
import com.example.itemchat.mixin.ContainerAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.lwjgl.glfw.GLFW.*;

class ItemChatTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void loadsClientMixins() throws Exception {
        assertTrue(ContainerAccessor.class.isAssignableFrom(AbstractContainerScreen.class));
        Class.forName(MouseHandler.class.getName());
        Class.forName(KeyboardHandler.class.getName());
    }

    @Test void registersBothEndsOfTheProtocol() {
        new ItemChat().onInitialize();
        ItemChatClient.registerReceivers();
        assertTrue(ServerPlayNetworking.getGlobalReceivers().contains(ItemChat.SHARE_ITEM));
        assertTrue(ServerPlayNetworking.getGlobalReceivers().contains(ItemChat.SHARE_QUEST));
        assertTrue(ClientPlayNetworking.getGlobalReceivers().contains(ItemChat.OPEN_JEI));
        assertTrue(ClientPlayNetworking.getGlobalReceivers().contains(ItemChat.OPEN_QUEST));
    }

    @Test void optionalDependencies() throws Exception {
        FabricLoader loader = FabricLoader.getInstance();
        boolean enabled = Boolean.getBoolean("itemchat.integrations");
        assertEquals(enabled, loader.isModLoaded("jei"));
        assertEquals(enabled, loader.isModLoaded("ftbquests"));
        if (enabled) {
            Class<?> plugin = Class.forName("mezz.jei.api.IModPlugin");
            var entries = loader.getEntrypointContainers("jei_mod_plugin", plugin);
            assertTrue(entries.stream().anyMatch(e -> e.getProvider().getMetadata().getId().equals("itemchat")
                    && plugin.isInstance(e.getEntrypoint())));
            Class.forName("com.example.itemchat.client.FtbQuestsIntegration");
        }
    }

    @Test void rebindAndUnbind() {
        KeyMapping key = new KeyMapping("itemchat.test", InputConstants.Type.MOUSE, 2, "key.categories.itemchat");
        assertTrue(ShareInput.mouse(key, 2, GLFW_PRESS));
        assertFalse(ShareInput.mouse(key, 2, GLFW_RELEASE));
        key.setKey(InputConstants.Type.MOUSE.getOrCreate(4));
        assertFalse(ShareInput.mouse(key, 2, GLFW_PRESS));
        assertTrue(ShareInput.mouse(key, 4, GLFW_PRESS));
        key.setKey(InputConstants.Type.KEYSYM.getOrCreate(GLFW_KEY_H));
        assertFalse(ShareInput.mouse(key, 4, GLFW_PRESS));
        assertTrue(ShareInput.keyboard(key, GLFW_KEY_H, 35, GLFW_PRESS));
        assertFalse(ShareInput.keyboard(key, GLFW_KEY_H, 35, GLFW_REPEAT));
        assertFalse(ShareInput.keyboard(key, GLFW_KEY_H, 35, GLFW_RELEASE));
        key.setKey(InputConstants.UNKNOWN);
        assertFalse(ShareInput.mouse(key, 2, GLFW_PRESS));
        assertFalse(ShareInput.keyboard(key, GLFW_KEY_H, 35, GLFW_PRESS));
    }

    @Test void pickBlockStillWorksOutsideScreens() {
        KeyMapping pick = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
        KeyMapping share = new KeyMapping(ItemChatClient.SHARE_KEY, InputConstants.Type.MOUSE, 2,
                "key.categories.itemchat");
        KeyMapping.resetMapping();
        KeyMapping.click(InputConstants.Type.MOUSE.getOrCreate(2));
        assertTrue(pick.consumeClick());
        assertFalse(share.consumeClick());
    }

    @Test void keepsNamesAndCounts() {
        ItemStack stack = new ItemStack(Items.DIAMOND, 12);
        stack.setHoverName(Component.literal("钻石"));
        ItemStack preview = ShareData.preview(stack);
        assertEquals("钻石", preview.getHoverName().getString());
        assertEquals(12, preview.getCount());
        assertNotSame(stack, preview);
    }

    @Test void skipsHugeTagsWithoutModifyingSource() {
        ItemStack stack = new ItemStack(Items.STONE);
        stack.getOrCreateTag().putString("big", "x".repeat(13000));
        assertNull(ShareData.preview(stack).getTag());
        assertTrue(stack.hasTag());
    }

    @Test void limitsQuestTitle() {
        assertEquals("任务", ShareData.title("任务"));
        assertEquals("", ShareData.title("a".repeat(ItemChat.MAX_TITLE + 1)));
    }
}
