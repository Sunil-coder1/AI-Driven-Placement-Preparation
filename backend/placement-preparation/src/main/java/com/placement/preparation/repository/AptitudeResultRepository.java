package com.placement.preparation.repository;

import com.placement.preparation.entity.AptitudeResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AptitudeResultRepository
        extends JpaRepository<AptitudeResult, Long> {

    List<AptitudeResult> findByStudentIdOrderByCompletedAtDesc(Long studentId);
}