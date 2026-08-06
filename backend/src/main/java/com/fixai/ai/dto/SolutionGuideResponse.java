package com.fixai.ai.dto;

import com.fixai.domain.enums.RepairDifficulty;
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
public class SolutionGuideResponse {
    private UUID id;
    private Boolean repairable;
    private RepairDifficulty difficulty;
    private Integer estimatedTimeMinutes;
    private String estimatedCostRange;
    private List<String> toolsRequired;
    private List<String> safetyNotes;
    private Boolean technicianRequired;
    private List<SolutionStepDto> steps;
}
