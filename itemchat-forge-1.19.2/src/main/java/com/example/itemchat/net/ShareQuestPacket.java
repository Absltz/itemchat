package com.example.itemchat.net;

import com.example.itemchat.server.QuestBroadcaster;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public final class ShareQuestPacket {

    private final long questId;

    public ShareQuestPacket(long questId) {
        this.questId = questId;
    }

    public long questId() {
        return questId;
    }

    public static void encode(ShareQuestPacket packet, FriendlyByteBuf buf) {
        buf.writeLong(packet.questId);
    }

    public static ShareQuestPacket decode(FriendlyByteBuf buf) {
        return new ShareQuestPacket(buf.readLong());
    }

    public static void handle(ShareQuestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) {
                return;
            }
            QuestBroadcaster.broadcast(sender, packet.questId);
        });
        context.setPacketHandled(true);
    }
}
