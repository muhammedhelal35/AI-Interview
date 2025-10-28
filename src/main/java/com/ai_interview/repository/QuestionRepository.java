package com.ai_interview.repository;

import com.ai_interview.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySpecialization(String specialization);
    
    @Query("SELECT q FROM Question q WHERE q.specialization = :specialization ORDER BY FUNCTION('RAND')")
    List<Question> findRandomBySpecialization(@Param("specialization") String specialization);
    
    @Query("SELECT q FROM Question q WHERE q.specialization = :specialization AND q.difficultyLevel = :difficulty")
    List<Question> findBySpecializationAndDifficulty(@Param("specialization") String specialization, 
                                                    @Param("difficulty") String difficulty);
}