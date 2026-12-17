package com.example.itemchat;

import com.example.itemchat.client.ClientActions;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public final class Messages {
    static final int MAX_TITLE = 200;
    private static final int MAX_BYTES = 30000;
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ItemChat.ID, "main"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    private Messages() {}

    static void register() {
        Optional<NetworkDirection> toServer = Optional.of(NetworkDirection.PLAY_TO_SERVER);
        Optional<NetworkDirection> toClient = Optional.of(NetworkDirection.PLAY_TO_CLIENT);
        CHANNEL.registerMessage(0, ShareItem.class, ShareItem::encode, ShareItem::decode,
                Messages::receive, toServer);
        CHANNEL.registerMessage(1, ShareQuest.class, ShareQuest::encode, ShareQuest::decode,
                Messages::receive, toServer);
        CHANNEL.registerMessage(2, OpenRecipe.class, OpenRecipe::encode, OpenRecipe::decode, Messages::open, toClient);
        CHANNEL.registerMessage(3, OpenQuest.class, OpenQuest::encode, OpenQuest::decode, Messages::open, toClient);
    }

    private interface Request {
        void share(ServerPlayerEntity sender);
    }

    private static void receive(Request request, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ServerPlayerEntity sender = ctx.getSender();
        if (sender != null) ctx.enqueueWork(() -> {
            if (!sender.hasDisconnected()) request.share(sender);
        });
        ctx.setPacketHandled(true);
    }

    public static final class ShareItem implements Request {
        final ItemStack stack;

        public ShareItem(ItemStack stack) {
            this.stack = preview(stack);
        }

        static ItemStack preview(ItemStack stack) {
            if (stack.isEmpty()) return ItemStack.EMPTY;
            if (stack.hasTag() && stack.getTag().toString().length() > 12000) {
                return new ItemStack(stack.getItem(), stack.getCount());
            }
            return stack.copy();
        }

        void encode(PacketBuffer buf) {
            int start = buf.writerIndex();
            buf.writeItem(stack);
            if (buf.writerIndex() - start > MAX_BYTES) {
                buf.writerIndex(start);
                buf.writeItem(new ItemStack(stack.getItem(), stack.getCount()));
                if (buf.writerIndex() - start > MAX_BYTES) {
                    buf.writerIndex(start);
                    buf.writeItem(ItemStack.EMPTY);
                }
            }
        }

        static ShareItem decode(PacketBuffer buf) {
            if (buf.readableBytes() > MAX_BYTES) return new ShareItem(ItemStack.EMPTY);
            ItemStack stack = buf.readItem();
            return new ShareItem(buf.isReadable() ? ItemStack.EMPTY : stack);
        }

        public void share(ServerPlayerEntity sender) {
            if (!stack.isEmpty()) Sharing.item(sender, stack);
        }
    }

    public static final class ShareQuest implements Request {
        final long id;
        final String title;

        public ShareQuest(long id, String title) {
            this.id = id;
            this.title = title.length() <= MAX_TITLE ? title : "";
        }

        void encode(PacketBuffer buf) {
            buf.writeLong(id);
            buf.writeUtf(title);
        }

        static ShareQuest decode(PacketBuffer buf) {
            long id = buf.readLong();
            String title = buf.readUtf(MAX_TITLE);
            return new ShareQuest(buf.isReadable() ? 0L : id, title);
        }

        public void share(ServerPlayerEntity sender) {
            if (id != 0 && Sharing.hasQuests(sender)) QuestBridge.share(sender, id, title);
        }
    }

    static final class OpenRecipe {
        final ResourceLocation item;
        OpenRecipe(ResourceLocation item) { this.item = item; }
        void encode(PacketBuffer buf) { buf.writeResourceLocation(item); }
        static OpenRecipe decode(PacketBuffer buf) { return new OpenRecipe(buf.readResourceLocation()); }
    }

    static final class OpenQuest {
        final long id;
        OpenQuest(long id) { this.id = id; }
        void encode(PacketBuffer buf) { buf.writeLong(id); }
        static OpenQuest decode(PacketBuffer buf) { return new OpenQuest(buf.readLong()); }
    }

    public static boolean available(NetworkManager connection) {
        // In single-player both sides share this mod instance and no remote handshake is needed.
        return connection.isMemoryConnection() || CHANNEL.isRemotePresent(connection);
    }

    static int send(ServerPlayerEntity player, Object target) {
        if (!available(player.connection.getConnection())) return 0;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), target);
        return 1;
    }

    private static void open(Object target, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            if (target instanceof OpenRecipe) ClientActions.recipe(((OpenRecipe) target).item);
            else if (target instanceof OpenQuest) ClientActions.quest(((OpenQuest) target).id);
        }));
        ctx.setPacketHandled(true);
    }
}
