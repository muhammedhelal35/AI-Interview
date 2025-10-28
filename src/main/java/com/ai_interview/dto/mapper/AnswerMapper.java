package com.ai_interview.dto.mapper;


import com.ai_interview.dto.responseDTO.AnswerResponse;
import com.ai_interview.model.Answer;
import org.springframework.stereotype.Component;

@Component
public class AnswerMapper {

    public AnswerResponse toResponse(Answer answer) {
        if (answer == null) {
            return null;
        }

        AnswerResponse response = new AnswerResponse();
        response.setId(answer.getId());
        response.setUserAnswer(answer.getUserAnswer());
        response.setAiFeedback(answer.getAiFeedback());
        response.setScore(answer.getScore());
        response.setCreatedAt(answer.getCreatedAt());

        if (answer.getQuestion() != null) {
            response.setQuestionText(answer.getQuestion().getQuestionText());
        }

        return response;
    }
}