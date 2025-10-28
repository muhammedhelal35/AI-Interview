package com.ai_interview.service;

import com.ai_interview.dto.requestDTO.InterviewRequest;
import com.ai_interview.dto.responseDTO.InterviewResponse;
import com.ai_interview.model.InterviewSession;
import com.ai_interview.model.Question;
import com.ai_interview.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface InterviewService {
    InterviewResponse createSession(InterviewRequest request, User user);
    List<InterviewResponse> getUserSessions(User user);
    Optional<InterviewSession> getSessionById(Long id);
    InterviewResponse getSessionResponseById(Long id);
    void deleteSession(Long id);
    List<Question> getQuestionsBySpecialization(String specialization);
    List<Question> saveGeneratedQuestions(String specialization, List<String> questions);
    InterviewResponse updateSession(Long id, InterviewRequest request);
    Page<InterviewResponse> getAllSessions(Pageable pageable);
    InterviewResponse completeSession(Long sessionId);
}