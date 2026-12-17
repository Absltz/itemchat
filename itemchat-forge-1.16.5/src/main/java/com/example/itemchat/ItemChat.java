package com.example.itemchat;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;

@Mod(ItemChat.ID)
public final class ItemChat {
    public static final String ID = "itemchat";

    public ItemChat() {
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (version, server) -> true));
        Messages.register();
        MinecraftForge.EVENT_BUS.addListener(Sharing::registerCommands);
    }
}
