package com.example.itemchat.client;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** Chat links act on the viewer's client, without a server command round trip. */
public final class CheckCommand extends CommandBase {
    @Override public String getName() { return "itemchat"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public String getUsage(ICommandSender sender) {
        return "/itemchat jei <item> [damage] | /itemchat quest <id>";
    }

    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args)
            throws CommandException {
        if ((args.length == 2 || args.length == 3) && "jei".equals(args[0])) {
            ResourceLocation id = new ResourceLocation(args[1]);
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item == null || !ForgeRegistries.ITEMS.containsKey(id)) {
                Chat.error("unknown_item", args[1]);
                return;
            }
            int damage = args.length == 3 ? parseInt(args[2], Short.MIN_VALUE, 65535) : 0;
            if (!Loader.isModLoaded("jei") || !JeiPlugin.open(new ItemStack(item, 1, damage))) {
                Chat.error("no_jei");
            }
        } else if (args.length == 2 && "quest".equals(args[0])) {
            if (!Loader.isModLoaded("ftbquests")) {
                Chat.error("no_ftbquests_client");
                return;
            }
            try {
                if (!ClientQuests.open(Integer.parseUnsignedInt(args[1], 16))) {
                    Chat.error("quest_not_found", args[1]);
                }
            } catch (NumberFormatException invalidId) {
                Chat.error("quest_not_found", args[1]);
            }
        } else {
            throw new WrongUsageException(getUsage(sender));
        }
    }
}
