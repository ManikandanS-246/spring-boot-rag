package com.example.rag.model;

/** A piece of a document together with its embedding vector. */
public record Chunk(String id, String docId, String docName, int index, String text, float[] embedding) {}
