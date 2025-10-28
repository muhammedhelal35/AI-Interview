package com.ai_interview.dto.requestDTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class QuestionGenerationRequest {
    @NotBlank
    private String specialization;

    @Min(1)
    private int count = 5;

    public QuestionGenerationRequest() {}

    public QuestionGenerationRequest(String specialization, int count) {
        this.specialization = specialization;
        this.count = count;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
