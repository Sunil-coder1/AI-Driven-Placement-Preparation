package com.placement.preparation.dto;

import java.util.List;

public class LLMCareerGuidanceRequest {

    private String resume_text;
    private List<String> current_skills;
    private List<String> skill_gaps;
    private String job_description;

    public LLMCareerGuidanceRequest() {
    }

    public String getResume_text() {
        return resume_text;
    }

    public void setResume_text(String resume_text) {
        this.resume_text = resume_text;
    }

    public List<String> getCurrent_skills() {
        return current_skills;
    }

    public void setCurrent_skills(List<String> current_skills) {
        this.current_skills = current_skills;
    }

    public List<String> getSkill_gaps() {
        return skill_gaps;
    }

    public void setSkill_gaps(List<String> skill_gaps) {
        this.skill_gaps = skill_gaps;
    }

    public String getJob_description() {
        return job_description;
    }

    public void setJob_description(String job_description) {
        this.job_description = job_description;
    }
}