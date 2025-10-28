package com.ai_interview.service;

import java.util.List;

public interface HuggingFaceService {
    String analyzeAnswer(String question, String answer);
    String generateFeedback(String question, String answer);
    Integer scoreAnswer(String question, String answer);
    List<String> generateQuestions(String specialization, int count);
}