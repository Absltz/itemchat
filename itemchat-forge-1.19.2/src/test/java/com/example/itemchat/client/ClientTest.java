package com.example.itemchat.client;

import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.junit.Test;
import org.lwjgl.glfw.GLFW;

import static org.junit.Assert.*;

public class ClientTest {
    @Test
    public void rebindAndUnbind() {
        KeyMapping key = ClientKeyMappings.SHARE;
        assertEquals(KeyConflictContext.GUI, key.getKeyConflictContext());
        assertTrue(key.matchesMouse(GLFW.GLFW_MOUSE_BUTTON_MIDDLE));
        try {
            key.setKey(InputConstants.Type.MOUSE.getOrCreate(4));
            assertFalse(key.matchesMouse(GLFW.GLFW_MOUSE_BUTTON_MIDDLE));
            assertTrue(key.matchesMouse(4));
            key.setKey(InputConstants.getKey(GLFW.GLFW_KEY_H, 35));
            assertFalse(key.matchesMouse(4));
            assertTrue(key.matches(GLFW.GLFW_KEY_H, 35));
            key.setKey(InputConstants.UNKNOWN);
            assertTrue(key.isUnbound());
        } finally {
            key.setKey(key.getDefaultKey());
        }
    }

    @Test
    public void optionalIntegrations() throws Exception {
        Class.forName("com.example.itemchat.client.ClientEvents");
        Class.forName("com.example.itemchat.client.ClientPayloadHandler");
        Class.forName("com.example.itemchat.server.ItemBroadcaster");
        boolean enabled = Boolean.getBoolean("itemchat.integrations");
        ClassLoader loader = getClass().getClassLoader();
        assertEquals(enabled, loader.getResource("mezz/jei/api/IModPlugin.class") != null);
        assertEquals(enabled, loader.getResource("dev/ftb/mods/ftbquests/quest/Quest.class") != null);
        if (enabled) {
            Class.forName("com.example.itemchat.client.ItemChatJeiPlugin");
            Class.forName("com.example.itemchat.client.FtbQuestsIntegration");
            Class.forName("com.example.itemchat.server.FtbQuestServerBridge");
        }
    }
}
