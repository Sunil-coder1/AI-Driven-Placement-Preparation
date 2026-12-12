package com.placement.preparation.dto;

public class JobDescriptionRequest {

    private String jobDescription;

    public JobDescriptionRequest() {
    }

    public JobDescriptionRequest(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }
}