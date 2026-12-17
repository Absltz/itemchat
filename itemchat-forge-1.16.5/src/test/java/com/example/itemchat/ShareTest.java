package com.example.itemchat;

import io.netty.buffer.Unpooled;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShareTest {
    @BeforeClass
    public static void bootstrap() {
        Bootstrap.bootStrap();
    }

    @Test
    public void clickTargetsRoundTrip() {
        ResourceLocation item = new ResourceLocation("minecraft:diamond");
        long id = 0x7abcdef012345678L;
        PacketBuffer buf = new PacketBuffer(Unpooled.buffer());
        try {
            new Messages.OpenRecipe(item).encode(buf);
            new Messages.OpenQuest(id).encode(buf);
            assertEquals(item, Messages.OpenRecipe.decode(buf).item);
            assertEquals(id, Messages.OpenQuest.decode(buf).id);
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }

    @Test
    public void preservesNameAndCount() {
        ItemStack original = new ItemStack(Items.DIAMOND, 12);
        original.setHoverName(new StringTextComponent("钻石"));
        ItemStack preview = roundTrip(original);
        assertNotSame(original, preview);
        assertEquals(Items.DIAMOND, preview.getItem());
        assertEquals(12, preview.getCount());
        assertEquals("钻石", preview.getHoverName().getString());
    }

    @Test
    public void reducesLargeTagOnCopyOnly() {
        ItemStack original = new ItemStack(Items.STONE, 6);
        original.getOrCreateTag().putString("big", repeat('x', 13000));
        ItemStack preview = roundTrip(original);
        assertEquals(6, preview.getCount());
        assertFalse(preview.hasTag());
        assertTrue(original.hasTag());
    }

    @Test
    public void checksBytesAsWellAsCharacters() {
        ItemStack original = new ItemStack(Items.STONE);
        original.getOrCreateTag().putString("big", repeat('石', 10500));
        assertTrue(Messages.ShareItem.preview(original).hasTag());
        assertFalse(roundTrip(original).hasTag());
        assertTrue(original.hasTag());
    }

    @Test
    public void rejectsTrailingItemData() {
        PacketBuffer buf = new PacketBuffer(Unpooled.buffer());
        try {
            buf.writeItem(new ItemStack(Items.STONE));
            buf.writeBoolean(true);
            assertTrue(Messages.ShareItem.decode(buf).stack.isEmpty());
        } finally {
            buf.release();
        }
    }

    @Test
    public void questTitleAndIdRoundTrip() {
        PacketBuffer buf = new PacketBuffer(Unpooled.buffer());
        try {
            long id = 0x7abcdef012345678L;
            new Messages.ShareQuest(id, "完成任务").encode(buf);
            Messages.ShareQuest result = Messages.ShareQuest.decode(buf);
            assertEquals(id, result.id);
            assertEquals("完成任务", result.title);
            assertFalse(buf.isReadable());
            assertEquals("", new Messages.ShareQuest(id, repeat('x', 201)).title);
        } finally {
            buf.release();
        }
    }

    private static String repeat(char c, int n) {
        return new String(new char[n]).replace('\0', c);
    }

    private static ItemStack roundTrip(ItemStack source) {
        PacketBuffer buf = new PacketBuffer(Unpooled.buffer());
        try {
            new Messages.ShareItem(source).encode(buf);
            assertTrue(buf.readableBytes() <= 30000);
            ItemStack decoded = Messages.ShareItem.decode(buf).stack;
            assertFalse(buf.isReadable());
            return decoded;
        } finally {
            buf.release();
        }
    }
}
