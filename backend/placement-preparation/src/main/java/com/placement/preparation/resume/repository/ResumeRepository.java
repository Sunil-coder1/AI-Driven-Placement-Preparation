package com.placement.preparation.resume.repository;

import com.placement.preparation.resume.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByStudentId(Long studentId);

    Optional<Resume> findFirstByStudentIdOrderByUploadedAtDesc(Long studentId);
}