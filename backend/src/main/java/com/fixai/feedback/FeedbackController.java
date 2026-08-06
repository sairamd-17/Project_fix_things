package com.fixai.feedback;

import com.fixai.dto.common.ApiResponse;
import com.fixai.feedback.dto.FeedbackRequest;
import com.fixai.feedback.dto.FeedbackResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<ApiResponse<FeedbackResponse>> submitFeedback(@Valid @RequestBody FeedbackRequest request) {
        FeedbackResponse response = feedbackService.submitFeedback(request);
        return ResponseEntity.ok(ApiResponse.ok("Feedback submitted successfully", response));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getFeedbackBySession(@PathVariable UUID sessionId) {
        FeedbackResponse response = feedbackService.getFeedbackBySession(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Feedback fetched successfully", response));
    }
}
