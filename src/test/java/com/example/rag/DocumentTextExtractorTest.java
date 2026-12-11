package com.example.rag;

import com.example.rag.service.DocumentTextExtractor;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentTextExtractorTest {

    private final DocumentTextExtractor extractor = new DocumentTextExtractor();

    @Test
    void extractsUtf8TextFiles() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.TXT", "text/plain", "Spring Boot RAG".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        assertEquals("Spring Boot RAG", extractor.extract(file));
    }

    @Test
    void rejectsUnsupportedFiles() {
        MockMultipartFile file = new MockMultipartFile("file", "notes.docx", null, new byte[]{1});

        assertThrows(IllegalArgumentException.class, () -> extractor.extract(file));
    }

    @Test
    void rejectsEmptyFiles() {
        MockMultipartFile file = new MockMultipartFile("file", "notes.md", "text/markdown", new byte[0]);

        assertThrows(IllegalArgumentException.class, () -> extractor.extract(file));
    }
}
