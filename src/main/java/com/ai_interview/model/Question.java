package com.ai_interview.model;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question extends BaseEntity {

    @Column(name = "question_text", length = 1000, nullable = false)
    private String questionText;

    @Column(nullable = false)
    private String specialization;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level")
    private DifficultyLevel difficultyLevel;

    public Question() {
    }

    public Question(String questionText, String specialization, DifficultyLevel difficultyLevel) {
        this.questionText = questionText;
        this.specialization = specialization;
        this.difficultyLevel = difficultyLevel;
    }

    // Getters and Setters
    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(DifficultyLevel difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }
}