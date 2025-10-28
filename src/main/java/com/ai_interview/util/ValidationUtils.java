package com.ai_interview.util;

import com.ai_interview.exception.BusinessException;

public class ValidationUtils {

    public static void validateSpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            throw new BusinessException("Specialization is required");
        }
        
        boolean isValid = false;
        for (String allowed : Constants.ALLOWED_SPECIALIZATIONS) {
            if (allowed.equalsIgnoreCase(specialization)) {
                isValid = true;
                break;
            }
        }
        
        if (!isValid) {
            throw new BusinessException("Invalid specialization: " + specialization);
        }
    }

    public static void validateAnswerLength(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            throw new BusinessException("Answer cannot be empty");
        }
        
        if (answer.length() < Constants.MIN_ANSWER_LENGTH) {
            throw new BusinessException("Answer is too short. Minimum length: " + Constants.MIN_ANSWER_LENGTH);
        }
        
        if (answer.length() > Constants.MAX_ANSWER_LENGTH) {
            throw new BusinessException("Answer is too long. Maximum length: " + Constants.MAX_ANSWER_LENGTH);
        }
    }
}
