package com.ai_interview.service;

import com.ai_interview.dto.requestDTO.LoginRequest;
import com.ai_interview.dto.requestDTO.RegisterRequest;
import com.ai_interview.dto.responseDTO.AuthResponse;

public interface AuthService {
    AuthResponse authenticateUser(LoginRequest loginRequest);
    AuthResponse registerUser(RegisterRequest signUpRequest);
    void validateUserCredentials(LoginRequest loginRequest);
}
