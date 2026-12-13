package com.example.itemchat.client;

import com.example.itemchat.ItemChat;
import com.example.itemchat.Share;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class ClientProxy extends ItemChat.Proxy {
    static KeyBinding createBinding() {
        return new KeyBinding("key.itemchat.share", KeyConflictContext.GUI,
                ClientInput.mouseCode(2), "key.categories.itemchat");
    }

    @Override public void init() {
        KeyBinding share = createBinding();
        ClientRegistry.registerKeyBinding(share);
        MinecraftForge.EVENT_BUS.register(new ClientInput(share));
        MinecraftForge.EVENT_BUS.register(this);
        ClientCommandHandler.instance.registerCommand(new CheckCommand());
    }

    @SubscribeEvent
    public void disconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        ItemChat.serverInstalled = false;
    }

    @Override public IMessage onMessage(Share.Announcement msg, MessageContext context) {
        Minecraft mc = Minecraft.getMinecraft();
        if (msg.share.isValid()) mc.addScheduledTask(() -> {
            if (mc.player != null) Chat.show(msg);
        });
        return null;
    }
}
