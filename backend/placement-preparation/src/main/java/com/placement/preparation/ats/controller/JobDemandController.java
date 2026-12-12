package com.placement.preparation.ats.controller;

import com.placement.preparation.ats.service.JobDemandService;
import com.placement.preparation.dto.JobDemandResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/job-demand")
public class JobDemandController {

    private final JobDemandService jobDemandService;

    public JobDemandController(JobDemandService jobDemandService) {
        this.jobDemandService = jobDemandService;
    }

    @GetMapping
    public ResponseEntity<JobDemandResponse> getJobDemand(
            @RequestParam(required = false) String jobRole) {

        JobDemandResponse response =
                jobDemandService.getJobDemand(jobRole);

        return ResponseEntity.ok(response);
    }
}