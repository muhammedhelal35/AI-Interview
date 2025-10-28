package com.ai_interview.service.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    public void sendWelcomeEmail(String toEmail, String username) {
        if (!emailEnabled) {
            return;
        }

        System.out.println("Sending welcome email to: " + toEmail);
    }

    public void sendInterviewCompletionEmail(String toEmail, String username, String interviewTitle) {
        if (!emailEnabled) {
            return;
        }

        System.out.println("Sending interview completion email to: " + toEmail);
    }
}