package com.placement.preparation.ats.service;

import com.placement.preparation.dto.CareerGuidanceResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class CareerGuidanceService {

    public CareerGuidanceResponse generateGuidance(
            List<String> currentSkills,
            List<String> skillGaps) {

        List<String> requiredSkills = Arrays.asList(
                "Java",
                "Spring Boot",
                "REST API",
                "MySQL",
                "Git",
                "React",
                "Docker"
        );

        List<String> learningPath = new ArrayList<>();
        List<String> projectSuggestions = new ArrayList<>();

        if (skillGaps.contains("java")) {
            learningPath.add(
                    "Strengthen Java fundamentals, OOP, collections and exception handling."
            );
        }

        if (skillGaps.contains("spring boot")) {
            learningPath.add(
                    "Learn Spring Boot, REST APIs, dependency injection and Spring Data JPA."
            );
        }

        if (skillGaps.contains("mysql")) {
            learningPath.add(
                    "Practice MySQL queries, joins, indexing and database design."
            );
        }

        if (skillGaps.contains("git")) {
            learningPath.add(
                    "Practice Git commands, branching, merging and GitHub workflows."
            );
        }

        if (skillGaps.contains("react")) {
            learningPath.add(
                    "Learn React components, props, state, hooks and API integration."
            );
        }

        if (skillGaps.contains("docker")) {
            learningPath.add(
                    "Learn Docker images, containers, Dockerfiles and basic deployment."
            );
        }

        if (skillGaps.contains("rest api")) {
            learningPath.add(
                    "Practice REST API development, HTTP methods, JSON and API testing."
            );
        }

        if (learningPath.isEmpty()) {
            learningPath.add(
                    "Continue practicing full-stack development and build production-ready projects."
            );
        }

        projectSuggestions.add(
                "Build a Spring Boot REST API connected to MySQL."
        );

        projectSuggestions.add(
                "Build a React frontend that consumes your Spring Boot API."
        );

        projectSuggestions.add(
                "Containerize the application using Docker."
        );

        String recommendedRole = "Junior Full-Stack Developer";

        return new CareerGuidanceResponse(
                recommendedRole,
                requiredSkills,
                currentSkills,
                skillGaps,
                learningPath,
                projectSuggestions
        );
    }
}
