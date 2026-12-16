package com.example.itemchat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class ShareData {
    private ShareData() {}

    public static String title(String text) {
        return text.length() <= ItemChat.MAX_TITLE ? text : "";
    }

    public static ItemStack preview(ItemStack stack) {
        ItemStack copy = stack.copy();
        CompoundTag tag = copy.getTag();
        if (tag != null && tag.toString().length() > 12000) copy.setTag(null);
        return copy;
    }
}
