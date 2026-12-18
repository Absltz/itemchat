package com.example.itemchat.net;

import com.example.itemchat.server.ItemBroadcaster;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public final class ShareItemPacket {

    private static final int MAX_BYTES = 30000;
    private static final int MAX_TAG_CHARS = 12000;

    private final ItemStack stack;

    public ShareItemPacket(ItemStack stack) {
        this.stack = sanitizeForNetwork(stack);
    }

    public ItemStack stack() {
        return stack;
    }

    public static void encode(ShareItemPacket packet, FriendlyByteBuf buf) {
        int start = buf.writerIndex();
        buf.writeItem(packet.stack);
        if (buf.writerIndex() - start > MAX_BYTES) {
            buf.writerIndex(start);
            buf.writeItem(new ItemStack(packet.stack.getItem(), packet.stack.getCount()));
            if (buf.writerIndex() - start > MAX_BYTES) {
                buf.writerIndex(start);
                buf.writeItem(ItemStack.EMPTY);
            }
        }
    }

    public static ShareItemPacket decode(FriendlyByteBuf buf) {
        if (buf.readableBytes() > MAX_BYTES) return new ShareItemPacket(ItemStack.EMPTY);
        ItemStack stack = buf.readItem();
        return new ShareItemPacket(buf.isReadable() ? ItemStack.EMPTY : stack);
    }

    public static void handle(ShareItemPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) {
                return;
            }
            ItemBroadcaster.broadcast(sender, packet.stack);
        });
        context.setPacketHandled(true);
    }

    private static ItemStack sanitizeForNetwork(ItemStack stack) {
        ItemStack copy = stack.copy();
        CompoundTag tag = copy.getTag();
        if (tag != null && tag.toString().length() > MAX_TAG_CHARS) {
            copy.setTag(null);
        }
        return copy;
    }
}
