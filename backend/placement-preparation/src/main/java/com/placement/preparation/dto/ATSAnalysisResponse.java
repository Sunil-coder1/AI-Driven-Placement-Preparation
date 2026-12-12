
package com.placement.preparation.dto;

import java.util.List;

public class ATSAnalysisResponse {

    private int atsScore;

    private int skillScore;
    private int semanticScore;
    private int sectionScore;
    private int qualityScore;

    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> strengths;
    private List<String> improvements;
    private List<String> suggestions;

    public ATSAnalysisResponse() {
    }

    public ATSAnalysisResponse(
            int atsScore,
            List<String> matchedSkills,
            List<String> missingSkills,
            List<String> strengths,
            List<String> improvements,
            List<String> suggestions) {

        this.atsScore = atsScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.strengths = strengths;
        this.improvements = improvements;
        this.suggestions = suggestions;
    }

    public int getAtsScore() {
        return atsScore;
    }

    public void setAtsScore(int atsScore) {
        this.atsScore = atsScore;
    }

    public int getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(int skillScore) {
        this.skillScore = skillScore;
    }

    public int getSemanticScore() {
        return semanticScore;
    }

    public void setSemanticScore(int semanticScore) {
        this.semanticScore = semanticScore;
    }

    public int getSectionScore() {
        return sectionScore;
    }

    public void setSectionScore(int sectionScore) {
        this.sectionScore = sectionScore;
    }

    public int getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(int qualityScore) {
        this.qualityScore = qualityScore;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<String> getStrengths() {
        return strengths;
    }

    public void setStrengths(List<String> strengths) {
        this.strengths = strengths;
    }

    public List<String> getImprovements() {
        return improvements;
    }

    public void setImprovements(List<String> improvements) {
        this.improvements = improvements;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }
}
