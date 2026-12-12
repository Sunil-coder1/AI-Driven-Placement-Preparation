package com.placement.preparation.resume.controller;

import com.placement.preparation.entity.Student;
import com.placement.preparation.resume.repository.ResumeRepository;
import com.placement.preparation.repository.AptitudeQuestionAttemptRepository;
import com.placement.preparation.repository.StudentRepository;
import com.placement.preparation.resume.Resume;
import com.placement.preparation.resume.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final StudentRepository studentRepository;
    private final ResumeRepository resumeRepository;
    private final AptitudeQuestionAttemptRepository
        aptitudeQuestionAttemptRepository;

public ResumeController(
        ResumeService resumeService,
        StudentRepository studentRepository,
        ResumeRepository resumeRepository,
        AptitudeQuestionAttemptRepository aptitudeQuestionAttemptRepository) {

    this.resumeService = resumeService;
    this.studentRepository = studentRepository;
    this.resumeRepository = resumeRepository;
    this.aptitudeQuestionAttemptRepository =
            aptitudeQuestionAttemptRepository;
}

    @PostMapping("/upload")
    public ResponseEntity<Resume> uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws Exception {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Resume resume = resumeService.uploadResume(
                student.getId(),
                file
        );
        aptitudeQuestionAttemptRepository
        .deleteByStudentId(student.getId());

        return ResponseEntity.ok(resume);
    }
    @GetMapping("/status")
public ResponseEntity<Boolean> resumeStatus(
        Authentication authentication) {

    String email = authentication.getName();

    Student student = studentRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Student not found"));

    boolean exists = resumeRepository
            .findFirstByStudentIdOrderByUploadedAtDesc(student.getId())
            .isPresent();

    return ResponseEntity.ok(exists);
}
}