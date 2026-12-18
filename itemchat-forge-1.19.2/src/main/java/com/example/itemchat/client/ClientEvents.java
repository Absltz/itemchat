package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.net.ItemChatNetwork;
import com.example.itemchat.net.ShareItemPacket;
import com.example.itemchat.net.ShareQuestPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ItemChat.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {

    private static final String JEI_MOD_ID = "jei";
    private static final String FTB_QUESTS_MOD_ID = "ftbquests";
    private static InputConstants.Key heldShareKey = InputConstants.UNKNOWN;

    private ClientEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseButtonPre(InputEvent.MouseButton.Pre event) {
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        if (!ClientKeyMappings.SHARE.isActiveAndMatches(
                InputConstants.Type.MOUSE.getOrCreate(event.getButton()))) {
            return;
        }

        if (tryShareUnderMouse(Minecraft.getInstance().screen)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        InputConstants.Key key = InputConstants.getKey(event.getKeyCode(), event.getScanCode());
        if (!ClientKeyMappings.SHARE.isActiveAndMatches(key)) {
            return;
        }
        Screen screen = event.getScreen();
        if (screen.getFocused() instanceof EditBox editBox && editBox.isFocused()) {
            return;
        }
        if (ModList.get().isLoaded(JEI_MOD_ID) && JeiIntegration.hasKeyboardFocus()) {
            return;
        }

        if (key.equals(heldShareKey)) {
            event.setCanceled(true);
            return;
        }
        if (tryShareUnderMouse(screen)) {
            heldShareKey = key;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void onKeyReleased(ScreenEvent.KeyReleased.Pre event) {
        if (heldShareKey.equals(InputConstants.getKey(event.getKeyCode(), event.getScanCode()))) {
            heldShareKey = InputConstants.UNKNOWN;
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Pre event) {
        heldShareKey = InputConstants.UNKNOWN;
    }

    private static boolean tryShareUnderMouse(Screen screen) {
        if (screen == null || Minecraft.getInstance().player == null) {
            return false;
        }

        if (ModList.get().isLoaded(JEI_MOD_ID)) {
            ItemStack jeiStack = JeiIntegration.getItemStackUnderMouse();
            if (!jeiStack.isEmpty()) {
                shareItem(jeiStack);
                return true;
            }
        }

        if (ModList.get().isLoaded(FTB_QUESTS_MOD_ID)) {
            long questId = FtbQuestsIntegration.getQuestIdUnderMouse(screen);
            if (questId != 0L) {
                shareQuest(questId);
                return true;
            }
        }

        if (screen instanceof AbstractContainerScreen<?> containerScreen) {
            Slot slot = containerScreen.getSlotUnderMouse();
            if (slot == null || !slot.hasItem()) {
                return false;
            }
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) {
                return false;
            }
            shareItem(stack);
            return true;
        }
        return false;
    }

    private static void shareItem(ItemStack stack) {
        if (!isServerChannelPresent()) {
            notifySelf(ItemChat.tr("itemchat.msg.no_itemchat_item"));
            return;
        }
        ItemChatNetwork.sendToServer(new ShareItemPacket(stack));
    }

    private static void shareQuest(long questId) {
        if (!isServerChannelPresent()) {
            notifySelf(ItemChat.tr("itemchat.msg.no_itemchat_quest"));
            return;
        }
        ItemChatNetwork.sendToServer(new ShareQuestPacket(questId));
    }

    private static boolean isServerChannelPresent() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return connection != null && (connection.getConnection().isMemoryConnection()
                || ItemChatNetwork.CHANNEL.isRemotePresent(connection.getConnection()));
    }

    private static void notifySelf(Component text) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(text.copy().withStyle(ChatFormatting.YELLOW), true);
        }
    }
}
