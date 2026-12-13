package com.example.itemchat;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShareTest {
    private Share roundTrip(Share request) {
        ByteBuf buf = Unpooled.buffer();
        try {
            request.toBytes(buf);
            Share copy = new Share();
            copy.fromBytes(buf);
            assertFalse(buf.isReadable());
            return copy;
        } finally {
            buf.release();
        }
    }

    @Test public void preservesVariantCountAndCustomName() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("Name", "蓝色羊毛");
        Share copy = roundTrip(Share.item(35, 11, 32, tag));
        assertEquals(35, copy.itemId);
        assertEquals(11, copy.damage);
        assertEquals(32, copy.count);
        assertEquals("蓝色羊毛", copy.tag.getString("Name"));
        assertEquals(0, copy.questId);
    }

    @Test public void bigTagDoesNotChangeOriginal() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("long", new String(new char[14000]).replace('\0', '汉'));
        Share copy = roundTrip(Share.item(35, 3, 1, tag));
        assertNull(copy.tag);
        assertEquals(3, copy.damage);
        assertTrue(tag.hasKey("long"));
    }

    @Test public void supportsSignedQuestIds() {
        Share copy = roundTrip(Share.quest(0xFE123456));
        assertEquals(0xFE123456, copy.questId);
        assertEquals(0, copy.itemId);
    }

    @Test public void rejectsEmptyAndOversizedPackets() {
        for (int length : new int[]{0, 1, 32000}) {
            ByteBuf buf = Unpooled.buffer().writeZero(length);
            try {
                Share share = new Share();
                share.fromBytes(buf);
                assertFalse(share.isValid());
            } finally {
                buf.release();
            }
        }
    }
}
