package com.placement.preparation.ats.controller;

import com.placement.preparation.ats.service.SkillGapService;
import com.placement.preparation.dto.SkillGapResponse;
import com.placement.preparation.entity.ATSAnalysis;
import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.ATSAnalysisRepository;
import com.placement.preparation.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/ats")
public class SkillGapController {

    private final SkillGapService skillGapService;
    private final StudentRepository studentRepository;
    private final ATSAnalysisRepository atsAnalysisRepository;

    public SkillGapController(
            SkillGapService skillGapService,
            StudentRepository studentRepository,
            ATSAnalysisRepository atsAnalysisRepository) {

        this.skillGapService = skillGapService;
        this.studentRepository = studentRepository;
        this.atsAnalysisRepository = atsAnalysisRepository;
    }

    @GetMapping("/skill-gap")
    public ResponseEntity<SkillGapResponse> getSkillGap(
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<ATSAnalysis> analyses =
                atsAnalysisRepository
                        .findByStudentIdOrderByAnalyzedAtDesc(student.getId());

        if (analyses.isEmpty()) {
            throw new RuntimeException("No ATS analysis found");
        }

        ATSAnalysis latestAnalysis = analyses.get(0);

        String missingSkillsText =
                latestAnalysis.getMissingSkills();

        List<String> missingSkills;

        if (missingSkillsText == null ||
                missingSkillsText.isBlank()) {

            missingSkills = Collections.emptyList();

        } else {

            missingSkills = Arrays.stream(
                            missingSkillsText.split(","))
                    .map(String::trim)
                    .filter(skill -> !skill.isBlank())
                    .toList();
        }

        SkillGapResponse response =
                skillGapService.analyzeSkillGap(missingSkills);

        return ResponseEntity.ok(response);
    }
}