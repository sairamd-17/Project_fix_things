package com.fixai.ai.orchestrator.provider;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompletedStepData {
    private Integer stepNumber;
    private String title;
    private Boolean isCompleted;
    private Boolean isSkipped;
    private String resultNote;
}
