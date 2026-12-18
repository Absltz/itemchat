package com.example.itemchat.net;

import com.example.itemchat.client.ClientPayloadHandler;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public final class OpenJeiPacket {

    private final ResourceLocation itemId;

    public OpenJeiPacket(ResourceLocation itemId) {
        this.itemId = itemId;
    }

    public ResourceLocation itemId() {
        return itemId;
    }

    public static void encode(OpenJeiPacket packet, FriendlyByteBuf buf) {
        buf.writeResourceLocation(packet.itemId);
    }

    public static OpenJeiPacket decode(FriendlyByteBuf buf) {
        return new OpenJeiPacket(buf.readResourceLocation());
    }

    public static void handle(OpenJeiPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientPayloadHandler.openJei(packet.itemId)));
        context.setPacketHandled(true);
    }
}
