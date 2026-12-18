package com.example.itemchat.server;

import com.example.itemchat.ItemChat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class ItemBroadcaster {

    private ItemBroadcaster() {
    }

    public static void broadcast(ServerPlayer sender, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        MinecraftServer server = sender.getServer();
        if (server == null) {
            return;
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null) {
            return;
        }

        ClickEvent openInJei = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/itemchat jei " + itemId);

        Component name = stack.getHoverName();
        MutableComponent itemLabel = stack.hasCustomHoverName() ? Component.literal(name.getString()) : name.copy();
        itemLabel.withStyle(style -> style
                .withColor(TextColor.fromLegacyFormat(ChatFormatting.GREEN))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(stack)))
                .withClickEvent(openInJei));

        MutableComponent checkButton = ItemChat.tr("itemchat.chat.check").withStyle(style -> style
                .withColor(TextColor.fromLegacyFormat(ChatFormatting.YELLOW))
                .withBold(true)
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        ItemChat.tr("itemchat.chat.check.hover")))
                .withClickEvent(openInJei));

        Component countText = stack.getCount() > 1
                ? ItemChat.tr("itemchat.chat.item_count", stack.getCount())
                : Component.empty();

        MutableComponent message = ItemChat.tr("itemchat.chat.share_item",
                Component.literal(sender.getName().getString()).withStyle(ChatFormatting.AQUA),
                itemLabel,
                countText,
                checkButton);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
        }
    }
}
