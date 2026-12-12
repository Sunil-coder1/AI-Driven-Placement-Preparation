package com.placement.preparation.jobmatching;

import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.StudentRepository;
import com.placement.preparation.resume.Resume;
import com.placement.preparation.resume.repository.ResumeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-matching")
public class JobMatchingController {

    private final JobMatchingService jobMatchingService;
    private final StudentRepository studentRepository;
    private final ResumeRepository resumeRepository;

    public JobMatchingController(
            JobMatchingService jobMatchingService,
            StudentRepository studentRepository,
            ResumeRepository resumeRepository) {

        this.jobMatchingService = jobMatchingService;
        this.studentRepository = studentRepository;
        this.resumeRepository = resumeRepository;
    }

@GetMapping("/matches")
public ResponseEntity<List<JobMatchResponse>> getMatches(
        Authentication authentication,
        @org.springframework.web.bind.annotation.RequestParam(
                name = "jobDescription",
                required = false
        ) String targetJobDescription) {

        String email = authentication.getName();

        Student student = studentRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Resume resume = resumeRepository
                .findFirstByStudentIdOrderByUploadedAtDesc(student.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Please upload a resume before finding job matches."
                        ));

List<JobMatchResponse> matches =
        jobMatchingService.findMatches(
                resume.getExtractedText(),
                targetJobDescription
        );

        return ResponseEntity.ok(matches);
    }
}