package com.example.itemchat.client;

import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClientInputTest {
    @Test public void rebindAndUnbindReleaseMiddleClick() {
        KeyBinding binding = ClientProxy.createBinding();
        assertEquals(KeyConflictContext.GUI, binding.getKeyConflictContext());
        assertEquals(-98, binding.getKeyCodeDefault());
        // No active window or native keyboard in the test JVM.
        binding.setKeyConflictContext(KeyConflictContext.UNIVERSAL);
        assertTrue(binding.isActiveAndMatches(ClientInput.mouseCode(2)));
        binding.setKeyCode(42);
        assertFalse(binding.isActiveAndMatches(ClientInput.mouseCode(2)));
        assertTrue(binding.isActiveAndMatches(42));
        binding.setKeyCode(ClientInput.mouseCode(4));
        assertFalse(binding.isActiveAndMatches(ClientInput.mouseCode(2)));
        assertTrue(binding.isActiveAndMatches(-96));
        binding.setKeyCode(0);
        assertFalse(binding.isActiveAndMatches(-98));
        assertFalse(binding.isActiveAndMatches(0));
    }

    static class SearchScreen {
        // GuiTextField.setFocused also touches the active Minecraft window.
        private boolean focused;
        private final GuiTextField field = new GuiTextField(0, null, 0, 0, 100, 20) {
            @Override public boolean isFocused() { return focused; }
        };
    }

    @Test public void onlyVisibleFocusedTextFieldsBlockTyping() {
        SearchScreen screen = new SearchScreen() {};
        assertFalse(ClientInput.focusedField(screen));
        screen.focused = true;
        assertTrue(ClientInput.focusedField(screen));
        screen.field.setVisible(false);
        assertFalse(ClientInput.focusedField(screen));
    }
}
