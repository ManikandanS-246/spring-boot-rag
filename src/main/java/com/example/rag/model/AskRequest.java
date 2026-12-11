package com.example.rag.model;

import jakarta.validation.constraints.NotBlank;

public record AskRequest(@NotBlank String question, Integer topK) {}
