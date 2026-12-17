package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.ShareData;
import com.example.itemchat.mixin.ContainerAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.lwjgl.glfw.GLFW.*;

class ItemChatTest {
    private static RegistryAccess registries;

    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    @Test void loadsClientMixins() throws Exception {
        assertTrue(ContainerAccessor.class.isAssignableFrom(AbstractContainerScreen.class));
        Class.forName(MouseHandler.class.getName());
        Class.forName(KeyboardHandler.class.getName());
    }

    @Test void registersBothEndsOfTheProtocol() {
        new ItemChat().onInitialize();
        ItemChatClient.registerReceivers();
        assertTrue(ServerPlayNetworking.getGlobalReceivers().contains(ShareData.ShareItem.TYPE.id()));
        assertTrue(ServerPlayNetworking.getGlobalReceivers().contains(ShareData.ShareQuest.TYPE.id()));
        assertTrue(ClientPlayNetworking.getGlobalReceivers().contains(ShareData.OpenJei.TYPE.id()));
        assertTrue(ClientPlayNetworking.getGlobalReceivers().contains(ShareData.OpenQuest.TYPE.id()));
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
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("钻石"));
        ItemStack preview = roundTrip(ShareData.ShareItem.CODEC, new ShareData.ShareItem(stack)).stack();
        assertEquals("钻石", preview.getHoverName().getString());
        assertEquals(12, preview.getCount());
        assertNotSame(stack, preview);
    }

    @Test void skipsHugeTagsWithoutModifyingSource() {
        ItemStack stack = new ItemStack(Items.STONE);
        CompoundTag tag = new CompoundTag();
        tag.putString("big", "x".repeat(13000));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        ItemStack preview = roundTrip(ShareData.ShareItem.CODEC, new ShareData.ShareItem(stack)).stack();
        assertTrue(preview.is(Items.STONE));
        assertFalse(preview.has(DataComponents.CUSTOM_DATA));
        assertTrue(stack.has(DataComponents.CUSTOM_DATA));
    }

    @Test void reducesPreviewWhenUtf8ExceedsPacketLimit() {
        ItemStack stack = new ItemStack(Items.STONE, 5);
        CompoundTag tag = new CompoundTag();
        tag.putString("big", "石".repeat(10500));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        assertTrue(ShareData.preview(stack, registries).has(DataComponents.CUSTOM_DATA));
        ItemStack preview = roundTrip(ShareData.ShareItem.CODEC, new ShareData.ShareItem(stack)).stack();
        assertTrue(preview.is(Items.STONE));
        assertEquals(5, preview.getCount());
        assertFalse(preview.has(DataComponents.CUSTOM_DATA));
        assertTrue(stack.has(DataComponents.CUSTOM_DATA));
    }

    @Test void limitsQuestTitle() {
        assertEquals("", new ShareData.ShareQuest(1L, "a".repeat(ShareData.MAX_TITLE + 1)).title());
    }

    @Test void roundTripsQuestAndClickTargets() {
        long id = 0xFEDCBA9876543210L;
        var quest = new ShareData.ShareQuest(id, "任务");
        assertEquals(quest, roundTrip(ShareData.ShareQuest.CODEC, quest));
        var open = new ShareData.OpenQuest(id);
        assertEquals(open, roundTrip(ShareData.OpenQuest.CODEC, open));
        var jei = new ShareData.OpenJei(BuiltInRegistries.ITEM.getKey(Items.DIAMOND));
        assertEquals(jei, roundTrip(ShareData.OpenJei.CODEC, jei));
    }

    private static <T> T roundTrip(StreamCodec<RegistryFriendlyByteBuf, T> codec, T payload) {
        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        try {
            codec.encode(buf, payload);
            T result = codec.decode(buf);
            assertFalse(buf.isReadable());
            return result;
        } finally {
            buf.release();
        }
    }
}
