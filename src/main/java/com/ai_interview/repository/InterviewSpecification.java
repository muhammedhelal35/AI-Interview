package com.ai_interview.repository;

import com.ai_interview.model.InterviewSession;
import org.springframework.data.jpa.domain.Specification;

public class InterviewSpecification {

    public static Specification<InterviewSession> hasSpecialization(String specialization) {
        return (root, query, criteriaBuilder) -> {
            if (specialization == null || specialization.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("specialization"), specialization);
        };
    }

    public static Specification<InterviewSession> isCompleted(Boolean completed) {
        return (root, query, criteriaBuilder) -> {
            if (completed == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("completed"), completed);
        };
    }

    public static Specification<InterviewSession> hasUserId(Long userId) {
        return (root, query, criteriaBuilder) -> {
            if (userId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("user").get("id"), userId);
        };
    }
}