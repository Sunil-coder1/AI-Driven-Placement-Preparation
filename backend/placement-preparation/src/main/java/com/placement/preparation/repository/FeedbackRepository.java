package com.placement.preparation.repository;

import com.placement.preparation.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository
        extends JpaRepository<Feedback, Long> {

    List<Feedback> findByStudentIdOrderBySubmittedAtDesc(
            Long studentId
    );
}