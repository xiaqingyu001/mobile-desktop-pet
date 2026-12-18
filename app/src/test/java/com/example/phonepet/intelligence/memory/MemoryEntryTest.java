package com.example.phonepet.intelligence.memory;

import org.junit.Test;
import static org.junit.Assert.*;

public class MemoryEntryTest {
    @Test public void trimsContentAndDefaultsSource() {
        MemoryEntry entry = new MemoryEntry(0, MemoryEntry.Type.FACT, "  likes music  ",
                null, 123L, 70, false);
        assertEquals("likes music", entry.getContent());
        assertEquals("user_input", entry.getSource());
    }

    @Test public void confidenceIsBounded() {
        assertEquals(100, new MemoryEntry(0, MemoryEntry.Type.EVENT, "event",
                "test", 1L, 150, false).getConfidence());
        assertEquals(0, new MemoryEntry(0, MemoryEntry.Type.EVENT, "event",
                "test", 1L, -10, false).getConfidence());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyContent() {
        new MemoryEntry(0, MemoryEntry.Type.FACT, "  ", "test", 1L, 50, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsOversizedContent() {
        new MemoryEntry(0, MemoryEntry.Type.FACT, new String(new char[2001]).replace('\0', 'x'),
                "test", 1L, 50, false);
    }
}
