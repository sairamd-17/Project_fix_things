package com.fixai.ai.dto;

import com.fixai.domain.enums.SessionStatus;
import com.fixai.domain.enums.SeverityLevel;
import com.fixai.investigation.dto.StepResponse;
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
public class StartInvestigationResponse {
    private UUID sessionId;
    private SessionStatus status;
    private Double confidenceScore;
    private SeverityLevel severityLevel;
    private List<StepResponse> steps;
}
