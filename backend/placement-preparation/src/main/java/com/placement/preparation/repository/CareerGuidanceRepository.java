package com.placement.preparation.repository;

import com.placement.preparation.entity.CareerGuidance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CareerGuidanceRepository
        extends JpaRepository<CareerGuidance, Long> {

    List<CareerGuidance> findByStudentIdOrderByGeneratedAtDesc(
            Long studentId
    );
}