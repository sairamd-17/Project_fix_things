package com.fixai.ai.orchestrator.provider;

import com.fixai.domain.enums.SeverityLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisData {
    private String primaryFault;
    private String description;
    private Double confidenceScore;
    private SeverityLevel severityLevel;
    private Boolean isRepairable;
}
