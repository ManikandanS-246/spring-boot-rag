package com.example.rag.model;

public record SearchResult(String docId, String docName, int chunkIndex, String text, double score) {}
