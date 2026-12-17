package com.example.itemchat;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

final class Sharing {
    private Sharing() {}

    static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("itemchat")
                .then(Commands.literal("jei")
                        .then(Commands.argument("item", ResourceLocationArgument.id())
                                .executes(ctx -> Messages.send(ctx.getSource().getPlayerOrException(),
                                        new Messages.OpenRecipe(ResourceLocationArgument.getId(ctx, "item"))))))
                .then(Commands.literal("quest")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrException();
                                    if (!hasQuests(player)) return 0;
                                    return QuestBridge.open(player, StringArgumentType.getString(ctx, "id"));
                                }))));
    }

    static boolean hasQuests(ServerPlayerEntity player) {
        if (ModList.get().isLoaded("ftbquests")) return true;
        player.sendMessage(new TranslationTextComponent("itemchat.msg.no_ftbquests"), Util.NIL_UUID);
        return false;
    }

    static void item(ServerPlayerEntity player, ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return;
        ClickEvent click = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/itemchat jei " + id);
        IFormattableTextComponent name = stack.hasCustomHoverName()
                ? new StringTextComponent(stack.getHoverName().getString()) : stack.getHoverName().copy();
        name.withStyle(s -> s.withColor(TextFormatting.GREEN).withClickEvent(click)
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemHover(stack))));
        ITextComponent count = stack.getCount() > 1
                ? new TranslationTextComponent("itemchat.chat.item_count", stack.getCount())
                : StringTextComponent.EMPTY;
        broadcast(player, new TranslationTextComponent("itemchat.chat.share_item",
                playerName(player), name, count, button("itemchat.chat.check", click)));
    }

    static void quest(ServerPlayerEntity player, String code, String title) {
        ClickEvent click = new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/itemchat quest " + code);
        ITextComponent name = new StringTextComponent(title).withStyle(s -> s.withColor(TextFormatting.GREEN)
                .withClickEvent(click).withHoverEvent(tooltip("itemchat.chat.quest_label.hover")));
        broadcast(player, new TranslationTextComponent("itemchat.chat.share_quest",
                playerName(player), name, button("itemchat.chat.check_quest", click)));
    }

    private static ITextComponent playerName(ServerPlayerEntity player) {
        return new StringTextComponent(player.getName().getString()).withStyle(TextFormatting.AQUA);
    }

    private static HoverEvent tooltip(String key) {
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslationTextComponent(key));
    }

    private static ITextComponent button(String key, ClickEvent click) {
        return new TranslationTextComponent(key).withStyle(s -> s.withColor(TextFormatting.YELLOW)
                .withBold(true).withClickEvent(click).withHoverEvent(tooltip(key + ".hover")));
    }

    private static void broadcast(ServerPlayerEntity sender, ITextComponent text) {
        MinecraftServer server = sender.getServer();
        if (server == null) return;
        for (ServerPlayerEntity viewer : server.getPlayerList().getPlayers()) {
            viewer.sendMessage(text, Util.NIL_UUID);
        }
    }
}
