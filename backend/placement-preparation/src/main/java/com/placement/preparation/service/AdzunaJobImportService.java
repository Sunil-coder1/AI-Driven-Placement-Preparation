
package com.placement.preparation.service;

import com.placement.preparation.repository.JobRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.preparation.entity.Job;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

@Service
public class AdzunaJobImportService {

    private final JobRepository jobRepository;
    private final WebClient webClient;
    private final String appId;
    private final String appKey;
    private final ObjectMapper objectMapper;

    
public AdzunaJobImportService(
        JobRepository jobRepository,
        WebClient.Builder webClientBuilder,
        ObjectMapper objectMapper,
        @Value("${adzuna.app-id}") String appId,
        @Value("${adzuna.app-key}") String appKey) {

    this.jobRepository = jobRepository;
    this.webClient = webClientBuilder.build();
    this.objectMapper = objectMapper;
    this.appId = appId;
    this.appKey = appKey;
}

    
public String fetchJobsFromAdzuna() {
    return webClient.get()
            .uri(uriBuilder -> uriBuilder
                    .scheme("https")
                    .host("api.adzuna.com")
                    .path("/v1/api/jobs/in/search/1")
                    .queryParam("app_id", appId)
                    .queryParam("app_key", appKey)
                    .queryParam("results_per_page", 10)
                    .queryParam("what", "software developer")
                    .queryParam("where", "India")
                    .build())
            .retrieve()
            .bodyToMono(String.class)
            .block();
}

public int importJobsFromAdzuna() {
    try {
        String json = fetchJobsFromAdzuna();
        JsonNode root = objectMapper.readTree(json);
        JsonNode results = root.path("results");

        int importedCount = 0;

        for (JsonNode result : results) {
            String title = result.path("title").asText("").trim();
            String company = result.path("company")
                    .path("display_name").asText("").trim();

            if (title.isBlank() || company.isBlank()) {
                continue;
            }

            if (jobRepository.existsByJobTitleAndCompany(title, company)) {
                continue;
            }

            String location = result.path("location")
                    .path("display_name").asText("India");

            String description = result.path("description").asText("");
            String requiredSkills = extractRequiredSkills(description);

            String redirectUrl = result.path("redirect_url").asText("");

            if (redirectUrl.isBlank()) {
                continue;
            }

            Job job = new Job(
                    title,
                    company,
                    location,
                    description,
                    requiredSkills,
                    redirectUrl,
                    "Adzuna"
            );

            job.setApplicationDeadline(LocalDate.now().plusDays(30));
            job.setActive(true);

            jobRepository.save(job);
            importedCount++;
        }

        return importedCount;

    } catch (Exception e) {
        throw new IllegalStateException(
                "Failed to import jobs from Adzuna.", e
        );
    }
}

private String extractRequiredSkills(String description) {
    if (description == null || description.isBlank()) {
        return "";
    }

    String text = description.toLowerCase(java.util.Locale.ROOT);

    List<String> skills = new java.util.ArrayList<>();

    String[][] aliases = {
        {"Java", "java"},
        {"Spring Boot", "spring boot", "springboot"},
        {"Spring Security", "spring security"},
        {"JavaScript", "javascript"},
        {"ReactJS", "react.js", "reactjs"},
        {"Node.js", "node.js", "nodejs"},
        {"Express.js", "express.js"},
        {"REST APIs", "rest api", "rest apis", "restful api", "restful apis"},
        {"HTML5", "html5", "html"},
        {"CSS3", "css3", "css"},
        {"Python", "python"},
        {"SQL", "sql"},
        {"MySQL", "mysql", "my sql"},
        {"MongoDB", "mongodb"},
        {"Git", "git"},
        {"GitHub", "github"},
        {"Docker", "docker"},
        {"Kubernetes", "kubernetes"},
        {"AWS", "aws"},
        {"Azure", "azure"},
        {"Microservices", "microservices", "microservice"},
        {"PostgreSQL", "postgresql", "postgres"},
        {"Maven", "maven"},
        {"Gradle", "gradle"},
        {"JUnit", "junit"},
        {"Apache Kafka", "apache kafka", "kafka"},
        {"Redis", "redis"},
        {"Jenkins", "jenkins"},
        {"TypeScript", "typescript"},
        {"Angular", "angular"},
        {"C++", "c++"},
        {"C#", "c#"},
        {"PHP", "php"}
    };

    for (String[] skill : aliases) {
        for (int i = 1; i < skill.length; i++) {
            String alias = skill[i];

            String regex = "(?<![a-z0-9])"
                    + java.util.regex.Pattern.quote(alias)
                    + "(?![a-z0-9])";

            if (java.util.regex.Pattern.compile(regex)
                    .matcher(text).find()) {
                skills.add(skill[0]);
                break;
            }
        }
    }

    return String.join(", ", skills.stream().distinct().toList());
}
}
