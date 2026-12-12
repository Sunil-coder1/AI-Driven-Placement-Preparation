package com.placement.preparation.ats.controller;

import com.placement.preparation.dto.FeedbackRequest;
import com.placement.preparation.entity.Feedback;
import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.FeedbackRepository;
import com.placement.preparation.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;
    private final StudentRepository studentRepository;

    public FeedbackController(
            FeedbackRepository feedbackRepository,
            StudentRepository studentRepository) {

        this.feedbackRepository = feedbackRepository;
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public ResponseEntity<Feedback> submitFeedback(
            @RequestBody FeedbackRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Feedback feedback = new Feedback();

        feedback.setStudentId(student.getId());
        feedback.setRating(request.getRating());
        feedback.setFeedback(request.getFeedback());
        feedback.setSubmittedAt(LocalDateTime.now());

        Feedback savedFeedback =
                feedbackRepository.save(feedback);

        return ResponseEntity.ok(savedFeedback);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Feedback>> getFeedbackHistory(
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<Feedback> feedbackList =
                feedbackRepository
                        .findByStudentIdOrderBySubmittedAtDesc(
                                student.getId()
                        );

        return ResponseEntity.ok(feedbackList);
    }
}