package com.placement.preparation.ats.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private final RestClient restClient;

    public EmailService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com")
                .build();
    }

    public void sendCareerGuidanceEmail(
            String to,
            String guidance) {

        String apiKey = System.getenv("BREVO_API_KEY");
        String from = System.getenv("MAIL_FROM");

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("BREVO_API_KEY is not set");
        }

        if (from == null || from.isBlank()) {
            throw new RuntimeException("MAIL_FROM is not set");
        }

        if (to == null || to.isBlank()) {
            throw new RuntimeException("Recipient email is empty");
        }

        Map<String, Object> requestBody = Map.of(
                "sender", Map.of(
                        "name", "AI Placement Preparation",
                        "email", from
                ),
                "to", List.of(
                        Map.of(
                                "email", to
                        )
                ),
                "subject",
                "AI Career Guidance - Placement Preparation",
                "textContent",
                "Dear Student,\n\n"
                        + "Here is your AI-generated career guidance:\n\n"
                        + guidance
                        + "\n\n"
                        + "Regards,\n"
                        + "AI Placement Preparation System"
        );

        restClient.post()
                .uri("/v3/smtp/email")
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }

    public void sendAccountCreatedEmail(
            String to,
            String studentName) {

        String apiKey = System.getenv("BREVO_API_KEY");
        String from = System.getenv("MAIL_FROM");

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("BREVO_API_KEY is not set");
        }

        if (from == null || from.isBlank()) {
            throw new RuntimeException("MAIL_FROM is not set");
        }

        if (to == null || to.isBlank()) {
            throw new RuntimeException("Recipient email is empty");
        }

        Map<String, Object> requestBody = Map.of(
                "sender", Map.of(
                        "name", "AI Placement Preparation",
                        "email", from
                ),
                "to", List.of(
                        Map.of(
                                "email", to,
                                "name", studentName
                        )
                ),
                "subject",
                "Welcome to AI Placement Preparation - Account Created Successfully",
                "textContent",
                "Dear " + studentName + ",\n\n"
                        + "Welcome to AI Placement Preparation.\n\n"
                        + "Your student account has been created successfully.\n\n"
                        + "You can now sign in and access our placement preparation features, "
                        + "including resume analysis, job matching, aptitude assessment, "
                        + "skill-gap analysis, career guidance, and performance tracking.\n\n"
                        + "For your security, please do not share your password with anyone.\n\n"
                        + "Regards,\n"
                        + "AI Placement Preparation Team"
        );

        restClient.post()
                .uri("/v3/smtp/email")
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }

    public void sendPasswordResetEmail(
            String to,
            String studentName,
            String resetLink) {

        String apiKey = System.getenv("BREVO_API_KEY");
        String from = System.getenv("MAIL_FROM");

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("BREVO_API_KEY is not set");
        }

        if (from == null || from.isBlank()) {
            throw new RuntimeException("MAIL_FROM is not set");
        }

        if (to == null || to.isBlank()) {
            throw new RuntimeException("Recipient email is empty");
        }

        Map<String, Object> requestBody = Map.of(
                "sender", Map.of(
                        "name", "AI Placement Preparation",
                        "email", from
                ),
                "to", List.of(
                        Map.of(
                                "email", to,
                                "name", studentName
                        )
                ),
                "subject",
                "Reset Your AI Placement Preparation Password",
                "textContent",
                "Dear " + studentName + ",\n\n"
                        + "We received a request to reset your AI Placement Preparation account password.\n\n"
                        + "Click the link below to create a new password:\n\n"
                        + resetLink
                        + "\n\n"
                        + "This password reset link will expire in 30 minutes.\n\n"
                        + "If you did not request a password reset, you can safely ignore this email.\n\n"
                        + "Regards,\n"
                        + "AI Placement Preparation Team"
        );

        restClient.post()
                .uri("/v3/smtp/email")
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }
}