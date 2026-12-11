package com.example.rag.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Reads plain text out of uploaded files (.pdf, .txt, .md and other text formats). */
@Component
public class DocumentTextExtractor {

    public String extract(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }
        if (name.endsWith(".pdf")) {
            try (InputStream in = file.getInputStream();
                 PDDocument pdf = Loader.loadPDF(in.readAllBytes())) {
                return new PDFTextStripper().getText(pdf);
            }
        }
        if (!name.endsWith(".txt") && !name.endsWith(".md")) {
            throw new IllegalArgumentException("Unsupported file type. Upload a .pdf, .txt, or .md file");
        }
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }
}
