package com.ai_interview.controller;

import com.ai_interview.dto.responseDTO.ApiResponse;
import com.ai_interview.dto.responseDTO.InterviewResponse;
import com.ai_interview.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin", description = "Administration APIs")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private InterviewService interviewService;

    @GetMapping("/interviews")
    @Operation(summary = "Get all interview sessions")
    public ResponseEntity<ApiResponse<Page<InterviewResponse>>> getAllInterviews(Pageable pageable) {
        Page<InterviewResponse> interviews = interviewService.getAllSessions(pageable);
        return ResponseEntity.ok(ApiResponse.success(interviews));
    }

    @DeleteMapping("/interviews/{id}")
    @Operation(summary = "Delete any interview session")
    public ResponseEntity<ApiResponse<Void>> deleteInterview(@PathVariable Long id) {
        interviewService.deleteSession(id);
        return ResponseEntity.ok(ApiResponse.success("Interview session deleted successfully"));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get system statistics")
    public ResponseEntity<ApiResponse<Void>> getSystemStats() {
        // Implementation for system statistics
        return ResponseEntity.ok(ApiResponse.success("Statistics endpoint"));
    }
}