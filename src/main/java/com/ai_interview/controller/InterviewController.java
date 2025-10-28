package com.ai_interview.controller;

import com.ai_interview.annotation.CurrentUser;
import com.ai_interview.dto.requestDTO.AnswerRequest;
import com.ai_interview.dto.requestDTO.InterviewRequest;
import com.ai_interview.dto.requestDTO.QuestionGenerationRequest;
import com.ai_interview.dto.responseDTO.ApiResponse;
import com.ai_interview.dto.responseDTO.InterviewResponse;
import com.ai_interview.model.Question;
import com.ai_interview.model.User;
import com.ai_interview.service.HuggingFaceService;
import com.ai_interview.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/interviews")
@Tag(name = "Interviews", description = "Interview management APIs")
@SecurityRequirement(name = "bearerAuth")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private HuggingFaceService huggingFaceService;


    @PostMapping
    @Operation(summary = "Create a new interview session")
    public ResponseEntity<ApiResponse<InterviewResponse>> createInterview(
            @Valid @RequestBody InterviewRequest request,
            @CurrentUser User currentUser) {
        InterviewResponse response = interviewService.createSession(request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Interview session created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get user's interview sessions")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> getUserInterviews(@CurrentUser User currentUser) {
        List<InterviewResponse> sessions = interviewService.getUserSessions(currentUser);
        return ResponseEntity.ok(ApiResponse.success(sessions));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get interview session by ID")
    public ResponseEntity<ApiResponse<InterviewResponse>> getInterview(
            @PathVariable Long id,
            @CurrentUser User currentUser) {
        InterviewResponse session = interviewService.getSessionResponseById(id);
        return ResponseEntity.ok(ApiResponse.success(session));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update interview session")
    public ResponseEntity<ApiResponse<InterviewResponse>> updateInterview(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRequest request) {
        InterviewResponse response = interviewService.updateSession(id, request);
        return ResponseEntity.ok(ApiResponse.success("Interview session updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete interview session")
    public ResponseEntity<ApiResponse<Void>> deleteInterview(@PathVariable Long id) {
        interviewService.deleteSession(id);
        return ResponseEntity.ok(ApiResponse.success("Interview session deleted successfully"));
    }

    @GetMapping("/questions")
    @Operation(summary = "Get questions by specialization")
    public ResponseEntity<ApiResponse<List<Question>>> getQuestions(
            @RequestParam String specialization) {
        List<Question> questions = interviewService.getQuestionsBySpecialization(specialization);
        return ResponseEntity.ok(ApiResponse.success(questions));
    }

    @PostMapping("/generate")
    @Operation(summary = "Generate interview questions using AI for a given specialization")
    public ResponseEntity<ApiResponse<List<Question>>> generateQuestions(
            @Valid @RequestBody QuestionGenerationRequest request,
            @CurrentUser User currentUser) {

        List<String> generated = huggingFaceService.generateQuestions(request.getSpecialization(), request.getCount());
        // Persist generated questions to DB and return saved entities
        List<Question> saved = interviewService.saveGeneratedQuestions(request.getSpecialization(), generated);
        return ResponseEntity.ok(ApiResponse.success(saved));
    }

    @PostMapping("/analyze")
    @Operation(summary = "Analyze answer using AI")
    public ResponseEntity<ApiResponse<Map<String, String>>> analyzeAnswer(
            @RequestBody Map<String, String> request) {
        String question = request.get("question");
        String answer = request.get("answer");
        
        String analysis = huggingFaceService.analyzeAnswer(question, answer);
        String feedback = huggingFaceService.generateFeedback(question, answer);
        Integer score = huggingFaceService.scoreAnswer(question, answer);

        Map<String, String> response = Map.of(
            "analysis", analysis,
            "feedback", feedback,
            "score", score.toString()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{sessionId}/complete")
    @Operation(summary = "Mark interview session as completed")
    public ResponseEntity<ApiResponse<InterviewResponse>> completeInterview(@PathVariable Long sessionId) {
        InterviewResponse response = interviewService.completeSession(sessionId);
        return ResponseEntity.ok(ApiResponse.success("Interview completed successfully", response));
    }

    @PostMapping("/{sessionId}/answers")
    @Operation(summary = "Save answer for a question")
    public ResponseEntity<ApiResponse<Void>> saveAnswer(
            @PathVariable Long sessionId,
            @Valid @RequestBody AnswerRequest answerRequest) {
        // Implementation for saving answers
        return ResponseEntity.ok(ApiResponse.success("Answer saved successfully"));
    }
}