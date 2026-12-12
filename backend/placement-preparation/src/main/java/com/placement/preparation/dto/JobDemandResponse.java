package com.placement.preparation.dto;

import java.util.List;

public class JobDemandResponse {

    private String jobRole;
    private List<String> requiredSkills;
    private List<String> companies;
    private String demandLevel;

    public JobDemandResponse() {
    }

    public JobDemandResponse(
            String jobRole,
            List<String> requiredSkills,
            List<String> companies,
            String demandLevel) {

        this.jobRole = jobRole;
        this.requiredSkills = requiredSkills;
        this.companies = companies;
        this.demandLevel = demandLevel;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public List<String> getCompanies() {
        return companies;
    }

    public void setCompanies(List<String> companies) {
        this.companies = companies;
    }

    public String getDemandLevel() {
        return demandLevel;
    }

    public void setDemandLevel(String demandLevel) {
        this.demandLevel = demandLevel;
    }
}