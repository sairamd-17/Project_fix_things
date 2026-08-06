package com.fixai.ai.orchestrator;

import com.fixai.ai.orchestrator.provider.DiagnosisData;
import com.fixai.domain.SolutionGuide;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisResult {
    private DiagnosisData diagnosisData;
    private SolutionGuide solutionGuide;
}
