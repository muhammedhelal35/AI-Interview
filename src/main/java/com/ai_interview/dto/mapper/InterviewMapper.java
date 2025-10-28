package com.ai_interview.dto.mapper;

import com.ai_interview.dto.responseDTO.InterviewResponse;
import com.ai_interview.model.InterviewSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class InterviewMapper {

    @Autowired
    private AnswerMapper answerMapper;

    public InterviewResponse toResponse(InterviewSession session) {
        if (session == null) {
            return null;
        }

        InterviewResponse response = new InterviewResponse();
        response.setId(session.getId());
        response.setTitle(session.getTitle());
        response.setSpecialization(session.getSpecialization());
        response.setCompleted(session.isCompleted());
        response.setCreatedAt(session.getCreatedAt());

        if (session.getAnswers() != null) {
            response.setAnswers(session.getAnswers().stream()
                    .map(answerMapper::toResponse)
                    .collect(Collectors.toList()));
        }

        return response;
    }
}