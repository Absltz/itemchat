package com.example.itemchat.client;

import com.example.itemchat.Share;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraftforge.fml.common.Loader;

final class Chat {
    static void show(Share.Announcement msg) {
        Share data = msg.share;
        ITextComponent sender = new TextComponentString(msg.sender);
        sender.getStyle().setColor(TextFormatting.AQUA);
        ITextComponent line;
        if (data.questId != 0) {
            String code = Integer.toHexString(data.questId);
            String title = Loader.isModLoaded("ftbquests") ? ClientQuests.title(data.questId) : code;
            ClickEvent click = command("quest " + code);
            ITextComponent label = new TextComponentString(title);
            label.getStyle().setColor(TextFormatting.GREEN).setClickEvent(click)
                    .setHoverEvent(hint("quest_label.hover"));
            line = tr("share_quest", sender, label, button("check_quest", click));
        } else {
            Item item = Item.getItemById(data.itemId);
            if (item == null || item.getRegistryName() == null) return;
            ItemStack stack = new ItemStack(item, data.count, data.damage);
            item.readNBTShareTag(stack, data.tag);
            if (stack.isEmpty()) return;
            ClickEvent click = command("jei " + item.getRegistryName() + " " + data.damage);
            ITextComponent label = new TextComponentString(stack.getDisplayName());
            label.getStyle().setColor(TextFormatting.GREEN).setClickEvent(click)
                    .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM,
                            new TextComponentString(stack.writeToNBT(new NBTTagCompound()).toString())));
            ITextComponent count = data.count > 1 ? tr("item_count", data.count) : new TextComponentString("");
            line = tr("share_item", sender, label, count, button("check", click));
        }
        Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(line);
    }

    private static ClickEvent command(String args) {
        return new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/itemchat " + args);
    }

    private static HoverEvent hint(String key) {
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, tr(key));
    }

    private static ITextComponent button(String key, ClickEvent click) {
        ITextComponent button = tr(key);
        button.getStyle().setBold(true).setColor(TextFormatting.YELLOW).setClickEvent(click)
                .setHoverEvent(hint(key + ".hover"));
        return button;
    }

    private static ITextComponent tr(String key, Object... args) {
        return new TextComponentTranslation("itemchat.chat." + key, args);
    }

    static void error(String key, Object... args) {
        ITextComponent text = new TextComponentTranslation("itemchat.msg." + key, args);
        text.getStyle().setColor(TextFormatting.RED);
        Minecraft.getMinecraft().player.sendMessage(text);
    }
}
