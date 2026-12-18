package com.example.itemchat.mixin;

import com.example.itemchat.client.ItemChatClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, priority = 1100)
abstract class MouseHandlerMixin {
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void itemchatClick(long window, int button, int action, int mods, CallbackInfo ci) {
        if (ItemChatClient.mouse(window, button, action)) ci.cancel();
    }
}
