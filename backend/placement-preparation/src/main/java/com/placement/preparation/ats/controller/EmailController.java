package com.placement.preparation.ats.controller;

import com.placement.preparation.ats.service.EmailService;
import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;
    private final StudentRepository studentRepository;

    public EmailController(
            EmailService emailService,
            StudentRepository studentRepository) {

        this.emailService = emailService;
        this.studentRepository = studentRepository;
    }

    @PostMapping("/test")
    public ResponseEntity<String> sendTestEmail(
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        String message =
                "This is a test email from the "
                        + "AI Placement Preparation System.\n\n"
                        + "Your Brevo Email API integration is working successfully.";

        emailService.sendCareerGuidanceEmail(
                student.getEmail(),
                message
        );

        return ResponseEntity.ok(
                "Test email sent successfully to "
                        + student.getEmail()
        );
    }
}