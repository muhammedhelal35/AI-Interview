package com.ai_interview.repository;


import com.ai_interview.model.InterviewSession;
import com.ai_interview.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findByUser(User user);
    List<InterviewSession> findByUserId(Long userId);
    
    @Query("SELECT s FROM InterviewSession s LEFT JOIN FETCH s.answers WHERE s.id = :id")
    Optional<InterviewSession> findByIdWithAnswers(@Param("id") Long id);
    
    @Query("SELECT s FROM InterviewSession s WHERE s.user.id = :userId AND s.completed = false")
    List<InterviewSession> findActiveSessionsByUserId(@Param("userId") Long userId);
}