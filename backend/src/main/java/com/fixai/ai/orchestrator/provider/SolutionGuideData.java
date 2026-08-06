package com.fixai.ai.orchestrator.provider;

import com.fixai.domain.enums.RepairDifficulty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionGuideData {
    private Boolean repairable;
    private RepairDifficulty difficulty;
    private Integer estimatedTimeMinutes;
    private String estimatedCostRange;
    private List<String> toolsRequired;
    private List<String> safetyNotes;
    private Boolean technicianRequired;
    private List<SolutionStepData> steps;
}
