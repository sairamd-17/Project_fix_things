package com.fixai.ai.dto;

import com.fixai.domain.enums.SeverityLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisResponse {
    private UUID id;
    private String primaryFault;
    private String description;
    private Double confidenceScore;
    private SeverityLevel severityLevel;
    private Boolean isRepairable;
    private SolutionGuideResponse solutionGuide;
}
