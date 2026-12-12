package com.placement.preparation.repository;

import com.placement.preparation.entity.ATSAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ATSAnalysisRepository extends JpaRepository<ATSAnalysis, Long> {

    List<ATSAnalysis> findByStudentIdOrderByAnalyzedAtDesc(Long studentId);

    List<ATSAnalysis> findByResumeIdOrderByAnalyzedAtDesc(Long resumeId);
}