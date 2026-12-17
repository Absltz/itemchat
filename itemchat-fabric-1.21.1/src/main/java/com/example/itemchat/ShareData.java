package com.example.itemchat;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class ShareData {
    public static final int MAX_TITLE = 200;
    private static final int MAX_PREVIEW_CHARS = 12_000;
    private static final int MAX_PREVIEW_BYTES = 30_000;

    private ShareData() {}

    // 1.21 components can refer to dynamic registries, e.g. enchantments.
    // Keep the source stack intact when a preview needs to omit oversized data.
    public static ItemStack preview(ItemStack stack, HolderLookup.Provider registries) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (!stack.getComponentsPatch().isEmpty()) {
            boolean fits = ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
                    .result().map(tag -> tag.toString().length() <= MAX_PREVIEW_CHARS).orElse(false);
            if (!fits) return new ItemStack(stack.getItem(), stack.getCount());
        }
        return stack.copy();
    }

    public record ShareItem(ItemStack stack) implements CustomPacketPayload {
        public static final Type<ShareItem> TYPE = new Type<>(ItemChat.id("share_item"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShareItem> CODEC =
                StreamCodec.of(ShareItem::encode, ShareItem::decode);

        private static void encode(RegistryFriendlyByteBuf buf, ShareItem packet) {
            int start = buf.writerIndex();
            ItemStack stack = preview(packet.stack(), buf.registryAccess());
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
            if (buf.writerIndex() - start > MAX_PREVIEW_BYTES) {
                buf.writerIndex(start);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, new ItemStack(stack.getItem(), stack.getCount()));
            }
        }

        private static ShareItem decode(RegistryFriendlyByteBuf buf) {
            if (buf.readableBytes() > MAX_PREVIEW_BYTES) {
                buf.skipBytes(buf.readableBytes());
                return new ShareItem(ItemStack.EMPTY);
            }
            return new ShareItem(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
        }

        @Override public Type<ShareItem> type() { return TYPE; }
    }

    public record ShareQuest(long questId, String title) implements CustomPacketPayload {
        public static final Type<ShareQuest> TYPE = new Type<>(ItemChat.id("share_quest"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShareQuest> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, ShareQuest::questId,
                ByteBufCodecs.stringUtf8(MAX_TITLE), ShareQuest::title,
                ShareQuest::new);

        public ShareQuest {
            if (title.length() > MAX_TITLE) title = "";
        }

        @Override public Type<ShareQuest> type() { return TYPE; }
    }

    public record OpenJei(ResourceLocation itemId) implements CustomPacketPayload {
        public static final Type<OpenJei> TYPE = new Type<>(ItemChat.id("open_jei"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenJei> CODEC = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, OpenJei::itemId, OpenJei::new);

        @Override public Type<OpenJei> type() { return TYPE; }
    }

    public record OpenQuest(long questId) implements CustomPacketPayload {
        public static final Type<OpenQuest> TYPE = new Type<>(ItemChat.id("open_quest"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenQuest> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, OpenQuest::questId, OpenQuest::new);

        @Override public Type<OpenQuest> type() { return TYPE; }
    }
}
