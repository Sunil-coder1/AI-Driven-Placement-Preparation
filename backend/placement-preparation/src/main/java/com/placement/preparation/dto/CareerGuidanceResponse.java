package com.placement.preparation.dto;

import java.util.List;

public class CareerGuidanceResponse {

    private String recommendedRole;
    private List<String> requiredSkills;
    private List<String> currentSkills;
    private List<String> skillGaps;
    private List<String> learningPath;
    private List<String> projectSuggestions;

    public CareerGuidanceResponse() {
    }

    public CareerGuidanceResponse(
            String recommendedRole,
            List<String> requiredSkills,
            List<String> currentSkills,
            List<String> skillGaps,
            List<String> learningPath,
            List<String> projectSuggestions) {

        this.recommendedRole = recommendedRole;
        this.requiredSkills = requiredSkills;
        this.currentSkills = currentSkills;
        this.skillGaps = skillGaps;
        this.learningPath = learningPath;
        this.projectSuggestions = projectSuggestions;
    }

    public String getRecommendedRole() {
        return recommendedRole;
    }

    public void setRecommendedRole(String recommendedRole) {
        this.recommendedRole = recommendedRole;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(List<String> requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public List<String> getCurrentSkills() {
        return currentSkills;
    }

    public void setCurrentSkills(List<String> currentSkills) {
        this.currentSkills = currentSkills;
    }

    public List<String> getSkillGaps() {
        return skillGaps;
    }

    public void setSkillGaps(List<String> skillGaps) {
        this.skillGaps = skillGaps;
    }

    public List<String> getLearningPath() {
        return learningPath;
    }

    public void setLearningPath(List<String> learningPath) {
        this.learningPath = learningPath;
    }

    public List<String> getProjectSuggestions() {
        return projectSuggestions;
    }

    public void setProjectSuggestions(List<String> projectSuggestions) {
        this.projectSuggestions = projectSuggestions;
    }
}