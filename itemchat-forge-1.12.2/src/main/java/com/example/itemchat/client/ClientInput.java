package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.Share;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.recipebook.GuiRecipeBook;
import net.minecraft.client.gui.recipebook.IRecipeShownListener;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ClientInput {
    private final KeyBinding binding;

    ClientInput(KeyBinding binding) {
        this.binding = binding;
    }

    // LWJGL 2 mouse buttons use negative Minecraft key codes.
    static int mouseCode(int button) {
        return button - 100;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void mouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        int button = Mouse.getEventButton();
        if (button >= 0 && Mouse.getEventButtonState() && binding.isActiveAndMatches(mouseCode(button))
                && share(event.getGui())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void keyboard(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) return;
        int code = Keyboard.getEventKey();
        if (code == 0) code = Keyboard.getEventCharacter() + 256;
        if (binding.isActiveAndMatches(code) && !typing(event.getGui()) && share(event.getGui())) {
            event.setCanceled(true);
        }
    }

    private static boolean typing(GuiScreen screen) {
        if (Loader.isModLoaded("jei") && JeiPlugin.typing()) return true;
        if (screen instanceof IRecipeShownListener) {
            GuiRecipeBook book = ((IRecipeShownListener) screen).func_194310_f();
            if (book != null && book.isVisible() && focusedField(book)) return true;
        }
        return focusedField(screen);
    }

    // 1.12 has no common focused-widget API. Check by type so this also
    // works with obfuscated creative search, anvil and modded text fields.
    static boolean focusedField(Object gui) {
        for (Class<?> type = gui.getClass(); type != Object.class; type = type.getSuperclass()) {
            try {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())
                            || !GuiTextField.class.isAssignableFrom(field.getType())) continue;
                    field.setAccessible(true);
                    GuiTextField box = (GuiTextField) field.get(gui);
                    if (box != null && box.getVisible() && box.isFocused()) return true;
                }
            } catch (IllegalAccessException | SecurityException | LinkageError ex) {
                return true;
            }
        }
        return false;
    }

    private static boolean share(GuiScreen screen) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || screen != mc.currentScreen) return false;
        ItemStack stack = Loader.isModLoaded("jei") ? JeiPlugin.hovered() : ItemStack.EMPTY;
        int quest = 0;
        if (stack.isEmpty() && Loader.isModLoaded("ftbquests")) quest = ClientQuests.hovered(screen);
        if (stack.isEmpty() && quest == 0 && screen instanceof GuiContainer) {
            Slot slot = ((GuiContainer) screen).getSlotUnderMouse();
            if (slot != null) stack = slot.getStack();
        }
        if (quest == 0 && stack.isEmpty()) return false;
        if (!mc.isSingleplayer() && !ItemChat.serverInstalled) {
            Chat.error(quest == 0 ? "no_itemchat_item" : "no_itemchat_quest");
            return false;
        }

        Share request = quest != 0 ? Share.quest(quest)
                : Share.item(Item.getIdFromItem(stack.getItem()), stack.getItemDamage(),
                        stack.getCount(), stack.getItem().getNBTShareTag(stack));
        if (!request.isValid()) return false;
        ItemChat.channel.sendToServer(request);
        return true;
    }
}
