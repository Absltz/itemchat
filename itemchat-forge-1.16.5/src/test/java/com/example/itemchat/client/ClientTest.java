package com.example.itemchat.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.junit.Test;
import org.lwjgl.glfw.GLFW;

import static org.junit.Assert.*;

public class ClientTest {
    @Test
    public void rebindAndUnbind() {
        KeyBinding key = ShareKey.SHARE;
        assertEquals(KeyConflictContext.GUI, key.getKeyConflictContext());
        assertTrue(key.matchesMouse(GLFW.GLFW_MOUSE_BUTTON_MIDDLE));
        try {
            key.setKey(InputMappings.Type.MOUSE.getOrCreate(4));
            assertFalse(key.matchesMouse(GLFW.GLFW_MOUSE_BUTTON_MIDDLE));
            assertTrue(key.matchesMouse(4));
            key.setKey(InputMappings.getKey(GLFW.GLFW_KEY_H, 35));
            assertFalse(key.matchesMouse(4));
            assertTrue(key.matches(GLFW.GLFW_KEY_H, 35));
            key.setKey(InputMappings.UNKNOWN);
            assertTrue(key.isUnbound());
        } finally {
            key.setKey(key.getDefaultKey());
        }
    }

    @Test
    public void optionalIntegrations() throws Exception {
        Class.forName("com.example.itemchat.client.ClientEvents");
        Class.forName("com.example.itemchat.client.ClientActions");
        Class.forName("com.example.itemchat.Sharing");
        boolean enabled = Boolean.getBoolean("itemchat.integrations");
        ClassLoader loader = getClass().getClassLoader();
        assertEquals(enabled, loader.getResource("mezz/jei/api/IModPlugin.class") != null);
        assertEquals(enabled, loader.getResource("dev/ftb/mods/ftbquests/quest/Quest.class") != null);
        if (enabled) {
            Class.forName("com.example.itemchat.client.JeiPluginBridge");
            Class.forName("com.example.itemchat.client.QuestClient");
            Class.forName("com.example.itemchat.QuestBridge");
        }
    }
}
