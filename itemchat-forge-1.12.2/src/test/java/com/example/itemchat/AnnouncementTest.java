package com.example.itemchat;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraftforge.fml.relauncher.Side;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class AnnouncementTest {
    @Test public void announcementContainsServerSuppliedNameAndPayload() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new Share.Announcement("Player", Share.quest(1234)).toBytes(buffer);
            Share.Announcement result = new Share.Announcement();
            result.fromBytes(buffer);
            assertEquals("Player", result.sender);
            assertEquals(1234, result.share.questId);
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test public void detectsServerSupport() {
        ItemChat mod = new ItemChat();
        assertTrue(mod.checkRemote(Collections.singletonMap("itemchat", "1.0.0"), Side.SERVER));
        assertTrue(ItemChat.serverInstalled);
        assertTrue(mod.checkRemote(Collections.emptyMap(), Side.SERVER));
        assertFalse(ItemChat.serverInstalled);
        assertFalse(mod.checkRemote(Collections.emptyMap(), Side.CLIENT));
    }
}
