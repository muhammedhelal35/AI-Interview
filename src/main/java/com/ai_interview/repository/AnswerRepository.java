package com.ai_interview.repository;

import com.ai_interview.model.Answer;
import com.ai_interview.model.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findBySession(InterviewSession session);
    List<Answer> findBySessionId(Long sessionId);
    void deleteBySessionId(Long sessionId);
}