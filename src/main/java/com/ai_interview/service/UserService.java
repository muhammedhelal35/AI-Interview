package com.ai_interview.service;


import com.ai_interview.dto.requestDTO.RegisterRequest;
import com.ai_interview.dto.responseDTO.UserResponse;
import com.ai_interview.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserService {
    UserResponse createUser(RegisterRequest registerRequest);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
    UserResponse updateUser(Long id, RegisterRequest registerRequest);
    void deleteUser(Long id);
    Page<UserResponse> findAllUsers(Pageable pageable);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    User getCurrentUser();
    void changePassword(String currentPassword, String newPassword);
}