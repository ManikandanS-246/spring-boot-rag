package com.example.rag;

import com.example.rag.service.ChunkingService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChunkingServiceTest {

    @Test
    void splitsLongTextIntoBoundedChunks() {
        ChunkingService c = new ChunkingService(100, 20);
        String text = "This is a sentence about Spring. ".repeat(30);
        List<String> chunks = c.split(text);
        assertTrue(chunks.size() > 1);
        chunks.forEach(ch -> assertTrue(ch.length() <= 100));
    }

    @Test
    void shortTextIsSingleChunk() {
        assertEquals(1, new ChunkingService(500, 50).split("Hello world.").size());
    }

    @Test
    void rejectsInvalidConfig() {
        assertThrows(IllegalArgumentException.class, () -> new ChunkingService(10, 10));
    }
}
