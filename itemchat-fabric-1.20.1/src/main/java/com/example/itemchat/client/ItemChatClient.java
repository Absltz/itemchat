package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.ShareData;
import com.example.itemchat.mixin.ContainerAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class ItemChatClient implements ClientModInitializer {
    public static final String SHARE_KEY = "key.itemchat.share";
    private static KeyMapping share;

    @Override
    public void onInitializeClient() {
        share = KeyBindingHelper.registerKeyBinding(new KeyMapping(SHARE_KEY,
                InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE, "key.categories.itemchat"));
        KeyMapping.resetMapping();
        registerReceivers();
    }

    static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(ItemChat.OPEN_JEI, (client, handler, buf, response) -> {
            ResourceLocation id = buf.readResourceLocation();
            client.execute(() -> ClientPayloadHandler.openJei(id));
        });
        ClientPlayNetworking.registerGlobalReceiver(ItemChat.OPEN_QUEST, (client, handler, buf, response) -> {
            long id = buf.readLong();
            client.execute(() -> ClientPayloadHandler.openQuest(id));
        });
    }

    public static boolean mouse(long window, int button, int action) {
        if (!ShareInput.mouse(share, button, action)) return false;
        Screen screen = activeScreen(window);
        return screen != null && shareTarget(screen);
    }

    public static boolean keyboard(long window, int key, int scan, int action) {
        if (!ShareInput.keyboard(share, key, scan, action)) return false;
        Screen screen = activeScreen(window);
        if (screen == null || screen.getFocused() instanceof EditBox box && box.isFocused()) return false;
        if (loaded("jei") && JeiIntegration.hasKeyboardFocus()) return false;
        return shareTarget(screen);
    }

    private static Screen activeScreen(long window) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.getWindow().getWindow() == window && mc.getOverlay() == null
                ? mc.screen : null;
    }

    private static boolean shareTarget(Screen screen) {
        if (loaded("jei")) {
            ItemStack ingredient = JeiIntegration.getItemStackUnderMouse();
            if (!ingredient.isEmpty()) return sendItem(ingredient);
        }
        if (loaded("ftbquests")) {
            var quest = FtbQuestsIntegration.getQuestUnderMouse(screen);
            if (quest != null) {
                if (!canSend(ItemChat.SHARE_QUEST, "itemchat.msg.no_itemchat_quest")) return false;
                FriendlyByteBuf buf = PacketByteBufs.create();
                buf.writeLong(quest.questId());
                buf.writeUtf(ShareData.title(quest.title().getString()), ItemChat.MAX_TITLE);
                ClientPlayNetworking.send(ItemChat.SHARE_QUEST, buf);
                return true;
            }
        }
        if (screen instanceof ContainerAccessor container) {
            Slot slot = container.itemchatHoveredSlot();
            return slot != null && slot.hasItem() && sendItem(slot.getItem());
        }
        return false;
    }

    private static boolean sendItem(ItemStack stack) {
        if (stack.isEmpty() || !canSend(ItemChat.SHARE_ITEM, "itemchat.msg.no_itemchat_item")) return false;
        FriendlyByteBuf buf = PacketByteBufs.create();
        ItemStack preview = ShareData.preview(stack);
        buf.writeItem(preview);
        if (buf.readableBytes() > 30000) {
            preview.setTag(null);
            buf.clear();
            buf.writeItem(preview);
        }
        ClientPlayNetworking.send(ItemChat.SHARE_ITEM, buf);
        return true;
    }

    private static boolean canSend(ResourceLocation channel, String error) {
        if (ClientPlayNetworking.canSend(channel)) return true;
        Minecraft.getInstance().player.displayClientMessage(
                Component.translatable(error).withStyle(ChatFormatting.YELLOW), true);
        return false;
    }

    private static boolean loaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }
}
