package com.placement.preparation.resume.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ResumeTextExtractionService {

    private final Tika tika = new Tika();

    public String extractText(String filePath) throws IOException, TikaException {

        System.out.println("ResumeTextExtractionService called");
        Path path = Path.of(filePath);

        Metadata metadata = new Metadata();
        metadata.set("resourceName", path.getFileName().toString());

        String text;

        try (InputStream inputStream = Files.newInputStream(path)) {
            text = tika.parseToString(inputStream, metadata);
        }

        // Tika could not extract readable text.
        // Try PDFBox directly as a second method.
        if (text == null || text.isBlank()) {

            try (PDDocument document = Loader.loadPDF(Files.readAllBytes(path))) {

                PDFTextStripper stripper = new PDFTextStripper();
                text = stripper.getText(document);
            }
        }

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "This PDF contains no readable text. Please upload a text-based PDF resume."
            );
        }

        return text.trim();
    }
}