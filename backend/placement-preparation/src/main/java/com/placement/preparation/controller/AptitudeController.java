package com.placement.preparation.controller;

import com.placement.preparation.entity.AptitudeResult;
import com.placement.preparation.entity.Student;
import com.placement.preparation.entity.AptitudeQuestionAttempt;
import com.placement.preparation.repository.AptitudeQuestionAttemptRepository;
import com.placement.preparation.service.PersonalizedAptitudeService;
import com.placement.preparation.repository.AptitudeResultRepository;
import com.placement.preparation.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/aptitude")
public class AptitudeController {

private final AptitudeResultRepository aptitudeResultRepository;
private final AptitudeQuestionAttemptRepository aptitudeQuestionAttemptRepository;
private final StudentRepository studentRepository;
private final PersonalizedAptitudeService personalizedAptitudeService;

public AptitudeController(
        AptitudeResultRepository aptitudeResultRepository,
        AptitudeQuestionAttemptRepository aptitudeQuestionAttemptRepository,
        StudentRepository studentRepository,
        PersonalizedAptitudeService personalizedAptitudeService) {

    this.aptitudeResultRepository = aptitudeResultRepository;
    this.aptitudeQuestionAttemptRepository =
            aptitudeQuestionAttemptRepository;
    this.studentRepository = studentRepository;
    this.personalizedAptitudeService =
            personalizedAptitudeService;
}

    @PostMapping("/results")
    public ResponseEntity<?> saveResult(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

Integer score = (Integer) request.get("score");
Integer correct = (Integer) request.get("correct");
Integer total = (Integer) request.get("total");

@SuppressWarnings("unchecked")
List<String> questions =
        (List<String>) request.get("questions");

if (score == null ||
        correct == null ||
        total == null ||
        questions == null ||
        questions.isEmpty()) {

    return ResponseEntity.badRequest()
            .body(Map.of("message", "Invalid aptitude result"));
}

        AptitudeResult result = new AptitudeResult(
                student,
                score,
                correct,
                total,
                LocalDateTime.now()
        );

        AptitudeResult saved =
        aptitudeResultRepository.save(result);

for (String question : questions) {

    if (question == null ||
            question.trim().isEmpty()) {
        continue;
    }

    AptitudeQuestionAttempt attempt =
            new AptitudeQuestionAttempt(
                    student,
                    question.trim(),
                    LocalDateTime.now()
            );

    aptitudeQuestionAttemptRepository.save(attempt);
}

return ResponseEntity.ok(saved);
    }

@GetMapping("/questions")
public ResponseEntity<?> getPersonalizedQuestions(
        Authentication authentication,
        @RequestParam(defaultValue = "10") int limit) {

    if (limit < 5 || limit > 10) {
        return ResponseEntity.badRequest()
                .body(Map.of(
                        "message",
                        "Question limit must be between 5 and 10."
                ));
    }

    String email = authentication.getName();

    return ResponseEntity.ok(
            personalizedAptitudeService.generateQuestions(
                    email,
                    limit
            )
    );
}

    @GetMapping("/history")
    public ResponseEntity<List<AptitudeResult>> getHistory(
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<AptitudeResult> history =
                aptitudeResultRepository
                        .findByStudentIdOrderByCompletedAtDesc(
                                student.getId());

        return ResponseEntity.ok(history);
    }
}