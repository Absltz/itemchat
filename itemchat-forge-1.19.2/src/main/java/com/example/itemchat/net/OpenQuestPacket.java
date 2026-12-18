package com.example.itemchat.net;

import com.example.itemchat.client.ClientPayloadHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public final class OpenQuestPacket {

    private final long questId;

    public OpenQuestPacket(long questId) {
        this.questId = questId;
    }

    public long questId() {
        return questId;
    }

    public static void encode(OpenQuestPacket packet, FriendlyByteBuf buf) {
        buf.writeLong(packet.questId);
    }

    public static OpenQuestPacket decode(FriendlyByteBuf buf) {
        return new OpenQuestPacket(buf.readLong());
    }

    public static void handle(OpenQuestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientPayloadHandler.openQuest(packet.questId)));
        context.setPacketHandled(true);
    }
}
