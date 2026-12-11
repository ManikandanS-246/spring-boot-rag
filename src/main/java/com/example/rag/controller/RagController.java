package com.example.rag.controller;

import com.example.rag.model.*;
import com.example.rag.service.DocumentTextExtractor;
import com.example.rag.service.IngestionService;
import com.example.rag.service.RagService;
import com.example.rag.store.VectorStore;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RagController {

    private final IngestionService ingestion;
    private final RagService rag;
    private final VectorStore store;
    private final DocumentTextExtractor extractor;

    public RagController(IngestionService ingestion, RagService rag, VectorStore store,
                         DocumentTextExtractor extractor) {
        this.ingestion = ingestion;
        this.rag = rag;
        this.store = store;
        this.extractor = extractor;
    }

    /** Add raw text as a document. */
    @PostMapping("/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentInfo addText(@Valid @RequestBody TextDocumentRequest req) {
        return ingestion.ingest(req.name(), req.content());
    }

    /** Upload a .pdf / .txt / .md file. */
    @PostMapping(value = "/documents/upload", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentInfo upload(@RequestParam("file") MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename();
        return ingestion.ingest(name, extractor.extract(file));
    }

    @GetMapping("/documents")
    public List<DocumentInfo> list() {
        return store.documents();
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return store.deleteDocument(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /** Retrieval only (no generation) - useful for debugging relevance. */
    @GetMapping("/search")
    public List<SearchResult> search(@RequestParam("q") String q, @RequestParam(required = false) Integer topK) {
        return rag.retrieve(q, topK);
    }

    /** Full RAG: retrieve + generate. */
    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest req) {
        return rag.ask(req.question(), req.topK());
    }
}
