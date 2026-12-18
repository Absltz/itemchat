package com.example.itemchat.mixin;

import com.example.itemchat.client.ItemChatClient;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
    @Shadow @Final private static Map<String, KeyMapping> ALL;
    @Shadow @Final private static Map<InputConstants.Key, KeyMapping> MAP;

    // Vanilla maps each key to a single gameplay action. Sharing only runs in screens,
    // so keep the in-world binding (e.g. Pick Block) when the two have the same key.
    @Inject(method = "resetMapping", at = @At("TAIL"))
    private static void itemchatKeepGameplayKey(CallbackInfo ci) {
        KeyMapping share = ALL.get(ItemChatClient.SHARE_KEY);
        if (share == null || share.isUnbound()) return;
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(share);
        if (MAP.get(key) != share) return;
        for (KeyMapping other : ALL.values()) {
            if (other != share && other.same(share)) MAP.put(key, other);
        }
    }
}
