package com.example.itemchat.server;

import com.example.itemchat.ShareData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class ShareServer {
    private ShareServer() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(ShareData.ShareItem.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            if (!sender.hasDisconnected() && !payload.stack().isEmpty()) {
                ItemBroadcaster.broadcast(sender, ShareData.preview(payload.stack(), sender.registryAccess()));
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(ShareData.ShareQuest.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            if (payload.questId() != 0L && !sender.hasDisconnected() && hasQuests(sender)) {
                FtbQuestServerBridge.broadcast(sender, payload.questId(), payload.title());
            }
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
        if (!ServerPlayNetworking.canSend(viewer, ShareData.OpenJei.TYPE.id())) return 0;
        ServerPlayNetworking.send(viewer, new ShareData.OpenJei(item));
        return 1;
    }

    private static int openQuest(ServerPlayer viewer, String code) {
        if (!ServerPlayNetworking.canSend(viewer, ShareData.OpenQuest.TYPE.id()) || !hasQuests(viewer)) return 0;
        long id = FtbQuestServerBridge.parseId(code);
        if (id == 0L || !FtbQuestServerBridge.questExists(id)) {
            viewer.sendSystemMessage(Component.translatable("itemchat.msg.quest_not_found", code));
            return 0;
        }
        ServerPlayNetworking.send(viewer, new ShareData.OpenQuest(id));
        return 1;
    }

    private static boolean hasQuests(ServerPlayer player) {
        if (FabricLoader.getInstance().isModLoaded("ftbquests")) return true;
        player.sendSystemMessage(Component.translatable("itemchat.msg.no_ftbquests"));
        return false;
    }
}
