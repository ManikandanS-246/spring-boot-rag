package com.example.rag.service;

import com.example.rag.config.RagProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Splits text into overlapping chunks, preferring to break at sentence/paragraph boundaries. */
@Service
public class ChunkingService {

    private final int size;
    private final int overlap;

    @Autowired
    public ChunkingService(RagProperties props) {
        this(props.chunking().size(), props.chunking().overlap());
    }

    public ChunkingService(int size, int overlap) {
        if (size <= 0 || overlap < 0 || overlap >= size) {
            throw new IllegalArgumentException("Require size > 0 and 0 <= overlap < size");
        }
        this.size = size;
        this.overlap = overlap;
    }

    public List<String> split(String raw) {
        String text = raw.replaceAll("[ \\t]+", " ").replaceAll("\\n{3,}", "\n\n").trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + size, text.length());
            if (end < text.length()) {
                int cut = lastBoundary(text, start + size / 2, end);
                if (cut > start) end = cut;
            }
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) chunks.add(chunk);
            if (end >= text.length()) break;
            start = Math.max(end - overlap, start + 1);
        }
        return chunks;
    }

    private static int lastBoundary(String text, int from, int to) {
        for (int i = to - 1; i >= from; i--) {
            char c = text.charAt(i);
            if (c == '\n' || ((c == '.' || c == '!' || c == '?') && i + 1 < text.length()
                    && Character.isWhitespace(text.charAt(i + 1)))) {
                return i + 1;
            }
        }
        return -1;
    }
}
