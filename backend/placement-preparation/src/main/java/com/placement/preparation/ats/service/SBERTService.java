package com.placement.preparation.ats.service;

import com.placement.preparation.dto.SBERTSimilarityRequest;
import com.placement.preparation.dto.SBERTSimilarityResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SBERTService {

    private final RestClient restClient;

    public SBERTService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://127.0.0.1:8000")
                .build();
    }

    public double calculateSimilarity(
            String resumeText,
            String jobDescription) {

        SBERTSimilarityRequest request =
                new SBERTSimilarityRequest(
                        resumeText,
                        jobDescription
                );

        SBERTSimilarityResponse response =
                restClient.post()
                        .uri("/similarity")
                        .body(request)
                        .retrieve()
                        .body(SBERTSimilarityResponse.class);

        if (response == null) {
            throw new RuntimeException(
                    "No response received from SBERT service"
            );
        }

        return response.getSimilarity();
    }
}