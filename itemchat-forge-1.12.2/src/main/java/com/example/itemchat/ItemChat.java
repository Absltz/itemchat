package com.example.itemchat;

import java.util.Map;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = ItemChat.ID, name = "ItemChat", useMetadata = true,
        acceptedMinecraftVersions = "[1.12.2]", dependencies = "after:jei;after:ftbquests")
public final class ItemChat {
    public static final String ID = "itemchat";
    public static SimpleNetworkWrapper channel;
    public static volatile boolean serverInstalled;

    @SidedProxy(clientSide = "com.example.itemchat.client.ClientProxy",
            serverSide = "com.example.itemchat.ItemChat$Proxy")
    public static Proxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        channel.registerMessage(this::receive, Share.class, 0, Side.SERVER);
        channel.registerMessage(proxy, Share.Announcement.class, 1, Side.CLIENT);
        proxy.init();
    }

    @NetworkCheckHandler
    public boolean checkRemote(Map<String, String> mods, Side remote) {
        // Clients can still join a server without ItemChat.
        if (remote == Side.SERVER) serverInstalled = mods.containsKey(ID);
        return remote == Side.SERVER || mods.containsKey(ID);
    }

    private IMessage receive(Share share, MessageContext context) {
        if (!share.isValid()) return null;
        EntityPlayerMP player = context.getServerHandler().player;
        player.getServerWorld().addScheduledTask(() -> {
            if (player.hasDisconnected()) return;
            if (share.questId != 0) {
                if (!Loader.isModLoaded("ftbquests")) {
                    player.sendMessage(new TextComponentTranslation("itemchat.msg.no_ftbquests"));
                    return;
                }
                if (!ServerQuests.exists(share.questId)) {
                    player.sendMessage(new TextComponentTranslation("itemchat.msg.quest_not_found",
                            Integer.toHexString(share.questId)));
                    return;
                }
            } else if (Item.getIdFromItem(Item.getItemById(share.itemId)) != share.itemId) {
                return;
            }
            channel.sendToAll(new Share.Announcement(player.getName(), share));
        });
        return null;
    }

    public static class Proxy implements IMessageHandler<Share.Announcement, IMessage> {
        public void init() {}

        @Override public IMessage onMessage(Share.Announcement msg, MessageContext ctx) {
            return null;
        }
    }
}
