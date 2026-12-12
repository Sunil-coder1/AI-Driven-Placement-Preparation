package com.placement.preparation.ats.service;

import com.placement.preparation.dto.JobDemandResponse;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class JobDemandService {

    public JobDemandResponse getJobDemand(String jobRole) {

        if (jobRole == null || jobRole.isBlank()) {
            jobRole = "Junior Full-Stack Developer";
        }

        if (jobRole.equalsIgnoreCase("Java Spring Boot Developer")) {

            return new JobDemandResponse(
                    "Java Spring Boot Developer",

                    Arrays.asList(
                            "Java",
                            "Spring Boot",
                            "REST API",
                            "MySQL",
                            "Git",
                            "Docker"
                    ),

                    Arrays.asList(
                            "TCS",
                            "Infosys",
                            "Accenture",
                            "Cognizant",
                            "Wipro"
                    ),

                    "High"
            );
        }

        if (jobRole.equalsIgnoreCase("Frontend Developer")) {

            return new JobDemandResponse(
                    "Frontend Developer",

                    Arrays.asList(
                            "HTML",
                            "CSS",
                            "JavaScript",
                            "React",
                            "Git",
                            "REST API"
                    ),

                    Arrays.asList(
                            "TCS",
                            "Infosys",
                            "Accenture",
                            "Cognizant",
                            "Wipro"
                    ),

                    "High"
            );
        }

        return new JobDemandResponse(
                "Junior Full-Stack Developer",

                Arrays.asList(
                        "Java",
                        "Spring Boot",
                        "React",
                        "MySQL",
                        "REST API",
                        "Git",
                        "Docker"
                ),

                Arrays.asList(
                        "TCS",
                        "Infosys",
                        "Accenture",
                        "Cognizant",
                        "Wipro"
                ),

                "High"
        );
    }
}