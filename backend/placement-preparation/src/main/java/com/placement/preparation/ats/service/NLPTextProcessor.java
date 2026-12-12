package com.placement.preparation.ats.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class NLPTextProcessor {

    public String preprocess(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        String processedText = text
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9+#.]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        List<String> stopWords = Arrays.asList(
                "a", "an", "the", "and", "or",
                "is", "are", "was", "were",
                "to", "of", "in", "on", "for",
                "with", "by", "as", "at",
                "from", "this", "that", "it",
                "be", "has", "have", "had"
        );

        return Arrays.stream(processedText.split(" "))
                .filter(word -> !stopWords.contains(word))
                .collect(Collectors.joining(" "));
    }
}