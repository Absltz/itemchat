package com.example.itemchat;

import com.example.itemchat.net.OpenJeiPacket;
import com.example.itemchat.net.OpenQuestPacket;
import com.example.itemchat.net.ShareItemPacket;
import com.example.itemchat.net.ShareQuestPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShareTest {
    @BeforeClass
    public static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    public void clickTargetsRoundTrip() {
        ResourceLocation item = new ResourceLocation("minecraft:diamond");
        long id = 0x7abcdef012345678L;
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            OpenJeiPacket.encode(new OpenJeiPacket(item), buf);
            OpenQuestPacket.encode(new OpenQuestPacket(id), buf);
            ShareQuestPacket.encode(new ShareQuestPacket(id), buf);
            assertEquals(item, OpenJeiPacket.decode(buf).itemId());
            assertEquals(id, OpenQuestPacket.decode(buf).questId());
            assertEquals(id, ShareQuestPacket.decode(buf).questId());
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }

    @Test
    public void preservesNameAndCount() {
        ItemStack original = new ItemStack(Items.DIAMOND, 12);
        original.setHoverName(Component.literal("钻石"));
        ItemStack preview = roundTrip(original);
        assertNotSame(original, preview);
        assertEquals(Items.DIAMOND, preview.getItem());
        assertEquals(12, preview.getCount());
        assertEquals("钻石", preview.getHoverName().getString());
    }

    @Test
    public void reducesLargeTagOnCopyOnly() {
        ItemStack original = new ItemStack(Items.STONE, 6);
        original.getOrCreateTag().putString("big", "x".repeat(13000));
        ItemStack preview = roundTrip(original);
        assertEquals(6, preview.getCount());
        assertFalse(preview.hasTag());
        assertTrue(original.hasTag());
    }

    @Test
    public void checksBytesAsWellAsCharacters() {
        ItemStack original = new ItemStack(Items.STONE);
        original.getOrCreateTag().putString("big", "石".repeat(10500));
        assertTrue(new ShareItemPacket(original).stack().hasTag());
        assertFalse(roundTrip(original).hasTag());
        assertTrue(original.hasTag());
    }

    @Test
    public void rejectsTrailingItemData() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeItem(new ItemStack(Items.STONE));
            buf.writeBoolean(true);
            assertTrue(ShareItemPacket.decode(buf).stack().isEmpty());
        } finally {
            buf.release();
        }
    }

    private static ItemStack roundTrip(ItemStack source) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            ShareItemPacket.encode(new ShareItemPacket(source), buf);
            assertTrue(buf.readableBytes() <= 30000);
            ItemStack decoded = ShareItemPacket.decode(buf).stack();
            assertFalse(buf.isReadable());
            return decoded;
        } finally {
            buf.release();
        }
    }
}
