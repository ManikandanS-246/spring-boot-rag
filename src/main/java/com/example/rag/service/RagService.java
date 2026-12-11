package com.example.rag.service;

import com.example.rag.config.RagProperties;
import com.example.rag.embedding.EmbeddingService;
import com.example.rag.llm.LlmService;
import com.example.rag.model.AskResponse;
import com.example.rag.model.SearchResult;
import com.example.rag.store.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

/** Query pipeline: embed question -> retrieve top-k chunks -> generate grounded answer. */
@Service
public class RagService {

    private final EmbeddingService embeddings;
    private final VectorStore store;
    private final LlmService llm;
    private final RagProperties props;

    public RagService(EmbeddingService embeddings, VectorStore store, LlmService llm, RagProperties props) {
        this.embeddings = embeddings;
        this.store = store;
        this.llm = llm;
        this.props = props;
    }

    public List<SearchResult> retrieve(String question, Integer topK) {
        int k = (topK == null || topK < 1) ? props.retrieval().topK() : Math.min(topK, 20);
        return store.search(embeddings.embed(question), k, props.retrieval().minScore());
    }

    public AskResponse ask(String question, Integer topK) {
        List<SearchResult> sources = retrieve(question, topK);
        String answer = llm.generate(question, sources);
        return new AskResponse(question, answer, llm.mode(), sources);
    }
}
