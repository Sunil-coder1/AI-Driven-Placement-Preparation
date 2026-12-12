package com.placement.preparation.repository;

import com.placement.preparation.entity.AptitudeQuestionAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AptitudeQuestionAttemptRepository
        extends JpaRepository<AptitudeQuestionAttempt, Long> {

    List<AptitudeQuestionAttempt>
    findByStudentIdOrderByAttemptedAtDesc(
            Long studentId
    );

    @Transactional
    void deleteByStudentId(
            Long studentId
    );
}