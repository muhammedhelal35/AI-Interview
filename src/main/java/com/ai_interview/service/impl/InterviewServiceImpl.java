package com.ai_interview.service.impl;

import com.ai_interview.dto.mapper.InterviewMapper;
import com.ai_interview.dto.requestDTO.InterviewRequest;
import com.ai_interview.dto.responseDTO.InterviewResponse;
import com.ai_interview.exception.ResourceNotFoundException;
import com.ai_interview.model.InterviewSession;
import com.ai_interview.model.Question;
import com.ai_interview.model.User;
import com.ai_interview.model.DifficultyLevel;
import com.ai_interview.repository.InterviewSessionRepository;
import com.ai_interview.repository.QuestionRepository;
import com.ai_interview.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class InterviewServiceImpl implements InterviewService {

    @Autowired
    private InterviewSessionRepository interviewSessionRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private InterviewMapper interviewMapper;

    @Override
    public InterviewResponse createSession(InterviewRequest request, User user) {
        InterviewSession session = new InterviewSession();
        session.setTitle(request.getTitle());
        session.setSpecialization(request.getSpecialization());
        session.setUser(user);

        InterviewSession savedSession = interviewSessionRepository.save(session);
        return interviewMapper.toResponse(savedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getUserSessions(User user) {
        List<InterviewSession> sessions = interviewSessionRepository.findByUser(user);
        return sessions.stream()
                .map(interviewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InterviewSession> getSessionById(Long id) {
        return interviewSessionRepository.findByIdWithAnswers(id);
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewResponse getSessionResponseById(Long id) {
        InterviewSession session = interviewSessionRepository.findByIdWithAnswers(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with id: " + id));
        return interviewMapper.toResponse(session);
    }

    @Override
    public void deleteSession(Long id) {
        InterviewSession session = interviewSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with id: " + id));
        interviewSessionRepository.delete(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Question> getQuestionsBySpecialization(String specialization) {
        return questionRepository.findBySpecialization(specialization);
    }

    @Override
    public List<Question> saveGeneratedQuestions(String specialization, List<String> questions) {
        if (questions == null || questions.isEmpty()) return List.of();

        List<Question> toSave = questions.stream()
                .map(qText -> new Question(qText, specialization, DifficultyLevel.MEDIUM))
                .collect(java.util.stream.Collectors.toList());

        return questionRepository.saveAll(toSave);
    }

    @Override
    public InterviewResponse updateSession(Long id, InterviewRequest request) {
        InterviewSession session = interviewSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with id: " + id));

        session.setTitle(request.getTitle());
        session.setSpecialization(request.getSpecialization());

        InterviewSession updatedSession = interviewSessionRepository.save(session);
        return interviewMapper.toResponse(updatedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InterviewResponse> getAllSessions(Pageable pageable) {
        return interviewSessionRepository.findAll(pageable).map(interviewMapper::toResponse);
    }

    @Override
    public InterviewResponse completeSession(Long sessionId) {
        InterviewSession session = interviewSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found with id: " + sessionId));

        session.setCompleted(true);
        InterviewSession completedSession = interviewSessionRepository.save(session);
        return interviewMapper.toResponse(completedSession);
    }
}