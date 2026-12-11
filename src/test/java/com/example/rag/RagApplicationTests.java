package com.example.rag;

import com.example.rag.model.AskResponse;
import com.example.rag.service.IngestionService;
import com.example.rag.service.RagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RagApplicationTests {

    @Autowired IngestionService ingestion;
    @Autowired RagService rag;

    @Test
    void retrievesTheRelevantDocument() {
        ingestion.ingest("cooking.txt", "Pasta should be boiled in salted water for about ten minutes until al dente.");
        ingestion.ingest("space.txt", "The Apollo 11 mission landed the first humans on the Moon in 1969.");

        AskResponse r = rag.ask("When did humans first land on the Moon?", 1);

        assertFalse(r.sources().isEmpty());
        assertEquals("space.txt", r.sources().get(0).docName());
        assertTrue(r.answer().contains("1969"));
    }
}
