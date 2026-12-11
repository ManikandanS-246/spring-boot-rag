package com.example.rag.model;

import jakarta.validation.constraints.NotBlank;

public record TextDocumentRequest(@NotBlank String name, @NotBlank String content) {}
