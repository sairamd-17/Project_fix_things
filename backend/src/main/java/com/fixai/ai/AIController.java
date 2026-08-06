package com.fixai.ai;

import com.fixai.ai.dto.AIChatRequest;
import com.fixai.ai.dto.AIChatResponse;
import com.fixai.ai.dto.DiagnosisResponse;
import com.fixai.ai.dto.StartInvestigationResponse;
import com.fixai.dto.common.ApiResponse;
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
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping("/investigation/start/{sessionId}")
    public ResponseEntity<ApiResponse<StartInvestigationResponse>> startInvestigation(@PathVariable UUID sessionId) {
        StartInvestigationResponse response = aiService.startInvestigation(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Investigation started successfully", response));
    }

    @GetMapping("/diagnosis/{sessionId}")
    public ResponseEntity<ApiResponse<DiagnosisResponse>> getDiagnosis(@PathVariable UUID sessionId) {
        DiagnosisResponse response = aiService.getDiagnosis(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Diagnosis retrieved successfully", response));
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AIChatResponse>> chat(@Valid @RequestBody AIChatRequest request) {
        AIChatResponse response = aiService.chat(request);
        return ResponseEntity.ok(ApiResponse.ok("Chat response generated successfully", response));
    }
}
