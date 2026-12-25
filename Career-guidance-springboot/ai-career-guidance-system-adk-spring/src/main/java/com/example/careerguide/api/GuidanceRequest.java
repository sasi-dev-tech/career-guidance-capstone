package com.example.careerguide.api;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GuidanceRequest {

    @JsonProperty("studentId")
    private String studentId;
    @JsonProperty("questionnaire")
    private String questionnaire;
    @JsonProperty("resume")
    private String resume;

    public GuidanceRequest() {
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getQuestionnaire() {
        return questionnaire;
    }

    public void setQuestionnaire(String questionnaire) {
        this.questionnaire = questionnaire;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }
}
