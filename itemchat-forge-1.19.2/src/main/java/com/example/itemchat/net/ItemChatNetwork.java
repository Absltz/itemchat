package com.example.itemchat.net;

import com.example.itemchat.ItemChat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import java.util.Optional;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ItemChatNetwork {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ItemChat.id("main"),
            () -> PROTOCOL_VERSION,

            NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION),
            NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION));

    private ItemChatNetwork() {
    }

    public static void register() {
        int id = 0;

        CHANNEL.registerMessage(id++, ShareItemPacket.class,
                ShareItemPacket::encode, ShareItemPacket::decode, ShareItemPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, OpenJeiPacket.class,
                OpenJeiPacket::encode, OpenJeiPacket::decode, OpenJeiPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(id++, ShareQuestPacket.class,
                ShareQuestPacket::encode, ShareQuestPacket::decode, ShareQuestPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(id++, OpenQuestPacket.class,
                OpenQuestPacket::encode, OpenQuestPacket::decode, OpenQuestPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendToServer(ShareItemPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToServer(ShareQuestPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, OpenJeiPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToPlayer(ServerPlayer player, OpenQuestPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
