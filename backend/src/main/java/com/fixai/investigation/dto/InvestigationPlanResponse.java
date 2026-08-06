package com.fixai.investigation.dto;

import com.fixai.domain.enums.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestigationPlanResponse {
    private UUID sessionId;
    private SessionStatus status;
    private Double confidenceScore;
    private Integer completedStepsCount;
    private Integer totalStepsCount;
    private List<StepResponse> steps;
}
