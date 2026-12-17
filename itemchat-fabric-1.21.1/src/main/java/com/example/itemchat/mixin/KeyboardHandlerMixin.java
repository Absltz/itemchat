package com.example.itemchat.mixin;

import com.example.itemchat.client.ItemChatClient;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyboardHandler.class, priority = 1100)
abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void itemchatKey(long window, int key, int scan, int action, int mods, CallbackInfo ci) {
        if (ItemChatClient.keyboard(window, key, scan, action)) ci.cancel();
    }
}
