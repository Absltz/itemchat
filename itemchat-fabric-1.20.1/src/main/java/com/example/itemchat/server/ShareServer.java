package com.example.itemchat.server;

import com.example.itemchat.ItemChat;
import com.example.itemchat.ShareData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class ShareServer {
    private ShareServer() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(ItemChat.SHARE_ITEM, (server, sender, listener, buf, reply) -> {
            if (buf.readableBytes() > 30000) return;
            ItemStack stack = buf.readItem();
            if (stack.isEmpty() || buf.isReadable()) return;
            server.execute(() -> {
                if (!sender.hasDisconnected()) ItemBroadcaster.broadcast(sender, ShareData.preview(stack));
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(ItemChat.SHARE_QUEST, (server, sender, listener, buf, reply) -> {
            long id = buf.readLong();
            String title = buf.readUtf(ItemChat.MAX_TITLE);
            if (id == 0L || buf.isReadable()) return;
            server.execute(() -> {
                if (!sender.hasDisconnected() && hasQuests(sender)) {
                    FtbQuestServerBridge.broadcast(sender, id, title);
                }
            });
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                dispatcher.register(Commands.literal("itemchat")
                        .then(Commands.literal("jei")
                                .then(Commands.argument("item", ResourceLocationArgument.id())
                                        .executes(ctx -> openItem(ctx.getSource().getPlayerOrException(),
                                                ResourceLocationArgument.getId(ctx, "item")))))
                        .then(Commands.literal("quest")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(ctx -> openQuest(ctx.getSource().getPlayerOrException(),
                                                StringArgumentType.getString(ctx, "id")))))));
    }

    private static int openItem(ServerPlayer viewer, ResourceLocation item) {
        if (!ServerPlayNetworking.canSend(viewer, ItemChat.OPEN_JEI)) return 0;
        FriendlyByteBuf data = PacketByteBufs.create();
        data.writeResourceLocation(item);
        ServerPlayNetworking.send(viewer, ItemChat.OPEN_JEI, data);
        return 1;
    }

    private static int openQuest(ServerPlayer viewer, String code) {
        if (!ServerPlayNetworking.canSend(viewer, ItemChat.OPEN_QUEST) || !hasQuests(viewer)) return 0;
        long id = FtbQuestServerBridge.parseId(code);
        if (id == 0L || !FtbQuestServerBridge.questExists(id)) {
            viewer.sendSystemMessage(Component.translatable("itemchat.msg.quest_not_found", code));
            return 0;
        }
        FriendlyByteBuf data = PacketByteBufs.create();
        data.writeLong(id);
        ServerPlayNetworking.send(viewer, ItemChat.OPEN_QUEST, data);
        return 1;
    }

    private static boolean hasQuests(ServerPlayer player) {
        if (FabricLoader.getInstance().isModLoaded("ftbquests")) return true;
        player.sendSystemMessage(Component.translatable("itemchat.msg.no_ftbquests"));
        return false;
    }
}
