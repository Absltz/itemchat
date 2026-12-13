package com.example.itemchat;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/** Only the display data crosses the network. The server supplies the sender. */
public class Share implements IMessage {
    private static final int MAX_BYTES = 24000;
    public int itemId, damage, count, questId;
    public NBTTagCompound tag;

    public static Share item(int itemId, int damage, int count, NBTTagCompound tag) {
        Share share = new Share();
        share.itemId = itemId;
        share.damage = damage;
        share.count = count;
        if (tag != null && tag.toString().length() <= 12000) {
            // The 1.12 custom payload limit is in bytes, not characters.
            PacketBuffer probe = new PacketBuffer(Unpooled.buffer());
            try {
                if (probe.writeCompoundTag(tag).readableBytes() <= MAX_BYTES - 13) {
                    share.tag = tag.copy();
                }
            } finally {
                probe.release();
            }
        }
        return share;
    }

    public static Share quest(int id) {
        Share share = new Share();
        share.questId = id;
        return share;
    }

    public boolean isValid() {
        return questId != 0 || (itemId > 0 && itemId <= 65535 && count > 0
                && damage >= Short.MIN_VALUE && damage <= 65535);
    }

    @Override public void toBytes(ByteBuf buf) {
        buf.writeBoolean(questId != 0);
        if (questId != 0) {
            buf.writeInt(questId);
        } else {
            buf.writeInt(itemId).writeInt(damage).writeInt(count);
            new PacketBuffer(buf).writeCompoundTag(tag);
        }
    }

    @Override public void fromBytes(ByteBuf buf) {
        itemId = questId = 0;
        tag = null;
        if (buf.readableBytes() < 5 || buf.readableBytes() > MAX_BYTES) return;
        int kind = buf.readUnsignedByte();
        if (kind == 1 && buf.readableBytes() == 4) {
            questId = buf.readInt();
        } else if (kind == 0 && buf.readableBytes() >= 13) {
            int id = buf.readInt();
            damage = buf.readInt();
            count = buf.readInt();
            try {
                tag = new PacketBuffer(buf).readCompoundTag();
                if (!buf.isReadable()) itemId = id;
            } catch (IOException | RuntimeException ignored) {
                // A truncated or corrupt preview remains invalid.
            }
        }
    }

    /** Separate discriminator so that a client cannot specify a sender name. */
    public static final class Announcement implements IMessage {
        public String sender;
        public Share share = new Share();

        public Announcement() {}

        public Announcement(String sender, Share share) {
            this.sender = sender;
            this.share = share;
        }

        @Override public void toBytes(ByteBuf buf) {
            new PacketBuffer(buf).writeString(sender);
            share.toBytes(buf);
        }

        @Override public void fromBytes(ByteBuf buf) {
            sender = new PacketBuffer(buf).readString(64);
            share.fromBytes(buf);
        }
    }
}
