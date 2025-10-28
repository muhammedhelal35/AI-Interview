package com.ai_interview.dto.requestDTO;

import jakarta.validation.constraints.NotBlank;

public class InterviewRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String specialization;

    public InterviewRequest() {
    }

    public InterviewRequest(String title, String specialization) {
        this.title = title;
        this.specialization = specialization;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}