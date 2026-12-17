package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.Messages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.client.util.InputMappings;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ItemChat.ID, value = Dist.CLIENT)
public final class ClientEvents {
    private static InputMappings.Input held = InputMappings.UNKNOWN;

    private ClientEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mouse(GuiScreenEvent.MouseClickedEvent.Pre event) {
        InputMappings.Input button = InputMappings.Type.MOUSE.getOrCreate(event.getButton());
        if (ShareKey.SHARE.isActiveAndMatches(button) && share(event.getGui())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void press(GuiScreenEvent.KeyboardKeyPressedEvent.Pre event) {
        InputMappings.Input key = InputMappings.getKey(event.getKeyCode(), event.getScanCode());
        if (key.equals(InputMappings.UNKNOWN) || !ShareKey.SHARE.isActiveAndMatches(key)) return;
        Screen screen = event.getGui();
        if (screen.getFocused() instanceof TextFieldWidget && ((TextFieldWidget) screen.getFocused()).isFocused()) return;
        if (ModList.get().isLoaded("jei") && JeiPluginBridge.typing()) return;
        if (key.equals(held) || share(screen)) {
            held = key;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void release(GuiScreenEvent.KeyboardKeyReleasedEvent.Pre event) {
        if (held.equals(InputMappings.getKey(event.getKeyCode(), event.getScanCode()))) held = InputMappings.UNKNOWN;
    }

    @SubscribeEvent
    public static void init(GuiScreenEvent.InitGuiEvent.Pre event) {
        held = InputMappings.UNKNOWN;
    }

    private static boolean share(Screen screen) {
        if (Minecraft.getInstance().player == null) return false;
        if (ModList.get().isLoaded("jei")) {
            ItemStack stack = JeiPluginBridge.hovered();
            if (!stack.isEmpty()) return send(new Messages.ShareItem(stack));
        }
        if (ModList.get().isLoaded("ftbquests")) {
            Messages.ShareQuest quest = QuestClient.hovered(screen);
            if (quest != null) return send(quest);
        }
        if (screen instanceof ContainerScreen<?>) {
            Slot slot = ((ContainerScreen<?>) screen).getSlotUnderMouse();
            if (slot != null && slot.hasItem()) return send(new Messages.ShareItem(slot.getItem()));
        }
        return false;
    }

    private static boolean send(Object payload) {
        ClientPlayNetHandler connection = Minecraft.getInstance().getConnection();
        if (connection == null || !Messages.available(connection.getConnection())) {
            ClientActions.warn(payload instanceof Messages.ShareQuest
                    ? "itemchat.msg.no_itemchat_quest" : "itemchat.msg.no_itemchat_item");
            return false;
        }
        Messages.CHANNEL.sendToServer(payload);
        return true;
    }
}
