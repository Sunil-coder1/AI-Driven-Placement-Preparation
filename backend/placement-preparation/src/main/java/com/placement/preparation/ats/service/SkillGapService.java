package com.placement.preparation.ats.service;

import com.placement.preparation.dto.SkillGapResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SkillGapService {

    public SkillGapResponse analyzeSkillGap(
            List<String> missingSkills) {

        List<String> recommendations = new ArrayList<>();

        for (String skill : missingSkills) {

            switch (skill.toLowerCase()) {

                case "java":
                    recommendations.add(
                            "Practice Java programming, OOP, collections and exception handling."
                    );
                    break;

                case "python":
                    recommendations.add(
                            "Learn Python fundamentals, functions, OOP and common libraries."
                    );
                    break;

                case "spring boot":
                    recommendations.add(
                            "Learn Spring Boot REST APIs, dependency injection and Spring Data JPA."
                    );
                    break;

                case "mysql":
                    recommendations.add(
                            "Practice MySQL queries, joins, indexes and database design."
                    );
                    break;

                case "react":
                    recommendations.add(
                            "Practice React components, hooks, state management and API integration."
                    );
                    break;

                case "docker":
                    recommendations.add(
                            "Learn Docker images, containers, Dockerfiles and basic deployment."
                    );
                    break;

                case "git":
                    recommendations.add(
                            "Practice Git commands, branching, merging and GitHub workflows."
                    );
                    break;

                case "rest api":
                    recommendations.add(
                            "Learn REST API methods, HTTP status codes, JSON and API testing."
                    );
                    break;

                case "machine learning":
                    recommendations.add(
                            "Study supervised learning, model evaluation and common ML algorithms."
                    );
                    break;

                case "nlp":
                    recommendations.add(
                            "Learn tokenization, normalization, embeddings and text classification."
                    );
                    break;

                case "llm":
                    recommendations.add(
                            "Learn LLM fundamentals, prompting, APIs and retrieval-based applications."
                    );
                    break;

                default:
                    recommendations.add(
                            "Learn the fundamentals of " + skill + " and build a practical project."
                    );
            }
        }

        return new SkillGapResponse(
                missingSkills,
                recommendations
        );
    }
}