package com.fixai.investigation;

import com.fixai.dto.common.ApiResponse;
import com.fixai.investigation.dto.InvestigationPlanResponse;
import com.fixai.investigation.dto.StepProgressRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/investigation")
@RequiredArgsConstructor
public class InvestigationController {

    private final InvestigationService investigationService;

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<InvestigationPlanResponse>> getPlan(@PathVariable UUID sessionId) {
        InvestigationPlanResponse response = investigationService.getPlan(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Investigation plan fetched successfully", response));
    }

    @PutMapping("/step/{stepId}")
    public ResponseEntity<ApiResponse<InvestigationPlanResponse>> updateStepProgress(@PathVariable UUID stepId,
                                                                                      @RequestBody StepProgressRequest request) {
        InvestigationPlanResponse response = investigationService.updateStepProgress(stepId, request);
        return ResponseEntity.ok(ApiResponse.ok("Step progress updated successfully", response));
    }

    @PutMapping("/step/{stepId}/skip")
    public ResponseEntity<ApiResponse<InvestigationPlanResponse>> skipStep(@PathVariable UUID stepId) {
        InvestigationPlanResponse response = investigationService.skipStep(stepId);
        return ResponseEntity.ok(ApiResponse.ok("Step skipped successfully", response));
    }
}
