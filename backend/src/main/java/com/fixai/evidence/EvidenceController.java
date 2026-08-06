package com.fixai.evidence;

import com.fixai.domain.enums.EvidenceType;
import com.fixai.dto.common.ApiResponse;
import com.fixai.evidence.dto.EvidenceResponse;
import com.fixai.evidence.dto.EvidenceUploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/evidence")
@RequiredArgsConstructor
public class EvidenceController {

    private final EvidenceService evidenceService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<EvidenceUploadResponse>> uploadEvidence(
            @RequestParam("sessionId") UUID sessionId,
            @RequestParam("type") EvidenceType type,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {

        EvidenceUploadResponse response = evidenceService.uploadEvidence(sessionId, type, file, description);
        return ResponseEntity.ok(ApiResponse.ok("Evidence uploaded successfully", response));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<List<EvidenceResponse>>> getEvidenceBySession(@PathVariable UUID sessionId) {
        List<EvidenceResponse> responses = evidenceService.getEvidenceBySession(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Evidence fetched successfully", responses));
    }

    @DeleteMapping("/{evidenceId}")
    public ResponseEntity<ApiResponse<Void>> deleteEvidence(@PathVariable UUID evidenceId) {
        evidenceService.deleteEvidence(evidenceId);
        return ResponseEntity.ok(ApiResponse.ok("Evidence deleted successfully", null));
    }
}
