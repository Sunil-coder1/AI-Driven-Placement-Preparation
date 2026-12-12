package com.placement.preparation.ats.service;

import com.placement.preparation.dto.LLMCareerGuidanceRequest;
import com.placement.preparation.dto.LLMCareerGuidanceResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Service
public class LLMService {

    private final RestClient restClient;

    public LLMService() {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(120));

        this.restClient = RestClient.builder()
                .baseUrl("http://127.0.0.1:8000")
                .requestFactory(requestFactory)
                .build();
    }

    public String generateCareerGuidance(
            String resumeText,
            java.util.List<String> currentSkills,
            java.util.List<String> skillGaps,
            String jobDescription) {

        LLMCareerGuidanceRequest request =
                new LLMCareerGuidanceRequest();

        request.setResume_text(resumeText);
        request.setCurrent_skills(currentSkills);
        request.setSkill_gaps(skillGaps);
        request.setJob_description(jobDescription);

        LLMCareerGuidanceResponse response =
                restClient.post()
                        .uri("/career-guidance")
                        .body(request)
                        .retrieve()
                        .body(LLMCareerGuidanceResponse.class);

        if (response == null ||
                response.getGuidance() == null ||
                response.getGuidance().isBlank()) {

            throw new RuntimeException(
                    "No career guidance received from LLM service"
            );
        }

        return response.getGuidance();
    }
}
