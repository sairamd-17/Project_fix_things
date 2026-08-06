package com.fixai.ai.orchestrator.provider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionStepData {
    private Integer stepNumber;
    private String instruction;
    private String expectedResult;
    private String warning;
}
