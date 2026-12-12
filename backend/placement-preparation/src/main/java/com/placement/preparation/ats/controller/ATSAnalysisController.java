package com.placement.preparation.ats.controller;

import com.placement.preparation.ats.service.ATSAnalysisService;
import com.placement.preparation.dto.ATSAnalysisResponse;
import com.placement.preparation.dto.JobDescriptionRequest;
import com.placement.preparation.entity.ATSAnalysis;
import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.ATSAnalysisRepository;
import com.placement.preparation.repository.StudentRepository;
import com.placement.preparation.resume.Resume;
import com.placement.preparation.resume.repository.ResumeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ats")
public class ATSAnalysisController {

    private final ATSAnalysisService atsAnalysisService;
    private final StudentRepository studentRepository;
    private final ATSAnalysisRepository atsAnalysisRepository;
    private final ResumeRepository resumeRepository;

    public ATSAnalysisController(
            ATSAnalysisService atsAnalysisService,
            StudentRepository studentRepository,
            ResumeRepository resumeRepository,
            ATSAnalysisRepository atsAnalysisRepository) {

        this.atsAnalysisService = atsAnalysisService;
        this.studentRepository = studentRepository;
        this.resumeRepository = resumeRepository;
        this.atsAnalysisRepository = atsAnalysisRepository;
    }

    @PostMapping("/analyze")
    public ResponseEntity<ATSAnalysisResponse> analyzeResume(
            @RequestBody JobDescriptionRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Resume resume = resumeRepository
                .findFirstByStudentIdOrderByUploadedAtDesc(student.getId())
                .orElseThrow(() ->
                        new RuntimeException("No resume found for student"));

        ATSAnalysisResponse response =
                atsAnalysisService.analyzeResume(
                        resume.getExtractedText(),
                        request.getJobDescription()
                );

        atsAnalysisService.saveAnalysis(
                student.getId(),
                resume.getId(),
                request.getJobDescription(),
                response
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ATSAnalysis>> getAnalysisHistory(
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<ATSAnalysis> history =
                atsAnalysisRepository
                        .findByStudentIdOrderByAnalyzedAtDesc(student.getId());

        return ResponseEntity.ok(history);
    }
}