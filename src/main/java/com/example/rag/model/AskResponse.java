package com.example.rag.model;

import java.util.List;

public record AskResponse(String question, String answer, String mode, List<SearchResult> sources) {}
