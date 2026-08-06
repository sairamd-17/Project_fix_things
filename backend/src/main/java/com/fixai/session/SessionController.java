package com.fixai.session;

import com.fixai.dto.common.ApiResponse;
import com.fixai.session.dto.CreateSessionRequest;
import com.fixai.session.dto.SessionDetailResponse;
import com.fixai.session.dto.SessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    public ResponseEntity<ApiResponse<SessionResponse>> createSession(@Valid @RequestBody CreateSessionRequest request) {
        SessionResponse response = sessionService.createSession(request);
        return ResponseEntity.ok(ApiResponse.ok("Session created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getUserSessions() {
        List<SessionResponse> responses = sessionService.getUserSessions();
        return ResponseEntity.ok(ApiResponse.ok("Sessions fetched successfully", responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionDetailResponse>> getSessionById(@PathVariable UUID id) {
        SessionDetailResponse response = sessionService.getSessionById(id);
        return ResponseEntity.ok(ApiResponse.ok("Session details fetched successfully", response));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<ApiResponse<SessionResponse>> closeSession(@PathVariable UUID id) {
        SessionResponse response = sessionService.closeSession(id);
        return ResponseEntity.ok(ApiResponse.ok("Session closed successfully", response));
    }
}
