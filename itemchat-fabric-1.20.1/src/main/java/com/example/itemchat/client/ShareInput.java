package com.example.itemchat.client;

import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

final class ShareInput {
    private ShareInput() {}

    static boolean mouse(KeyMapping binding, int button, int action) {
        return action == GLFW.GLFW_PRESS && binding != null && !binding.isUnbound()
                && binding.matchesMouse(button);
    }

    static boolean keyboard(KeyMapping binding, int key, int scan, int action) {
        return action == GLFW.GLFW_PRESS && binding != null && !binding.isUnbound()
                && binding.matches(key, scan);
    }
}
