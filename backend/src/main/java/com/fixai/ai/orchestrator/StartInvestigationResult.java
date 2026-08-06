package com.fixai.ai.orchestrator;

import com.fixai.ai.orchestrator.provider.DiagnosisData;
import com.fixai.ai.orchestrator.provider.InvestigationStepData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StartInvestigationResult {
    private String evidenceSynthesis;
    private List<InvestigationStepData> workflowSteps;
    private DiagnosisData diagnosisData;
}
