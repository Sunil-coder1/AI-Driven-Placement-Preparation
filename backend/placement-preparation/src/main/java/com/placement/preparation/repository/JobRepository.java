
package com.placement.preparation.repository;

import com.placement.preparation.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByActiveTrueAndApplicationDeadlineGreaterThanEqual(
            LocalDate today
    );

    List<Job> findByActiveTrueAndApplicationDeadlineIsNull();

    boolean existsByJobTitleAndCompany(
        String jobTitle,
        String company
);
}
