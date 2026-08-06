package com.fixai.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fixai.ai.orchestrator.provider.AIProvider;
import com.fixai.ai.orchestrator.provider.SolutionGuideData;
import com.fixai.ai.orchestrator.provider.SolutionStepData;
import com.fixai.domain.Diagnosis;
import com.fixai.domain.SolutionGuide;
import com.fixai.domain.SolutionStep;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class SolutionRecommendationService {

    private final AIProvider aiProvider;
    private final ObjectMapper objectMapper;

    public SolutionRecommendationService(@Qualifier("openAIProvider") AIProvider aiProvider,
                                         ObjectMapper objectMapper) {
        this.aiProvider = aiProvider;
        this.objectMapper = objectMapper;
    }

    public SolutionGuide generateSolutionGuide(Diagnosis diagnosis, String deviceType) {
        SolutionGuideData data = aiProvider.generateSolutionGuide(diagnosis.getPrimaryFault(), deviceType);

        String toolsJson = "[]";
        String safetyJson = "[]";
        try {
            if (data.getToolsRequired() != null) {
                toolsJson = objectMapper.writeValueAsString(data.getToolsRequired());
            }
            if (data.getSafetyNotes() != null) {
                safetyJson = objectMapper.writeValueAsString(data.getSafetyNotes());
            }
        } catch (Exception e) {
            log.error("Error serializing tools or safety notes to JSON", e);
        }

        SolutionGuide guide = SolutionGuide.builder()
                .diagnosis(diagnosis)
                .repairable(data.getRepairable())
                .difficulty(data.getDifficulty())
                .estimatedTimeMinutes(data.getEstimatedTimeMinutes())
                .estimatedCostRange(data.getEstimatedCostRange())
                .toolsRequiredJson(toolsJson)
                .safetyNotesJson(safetyJson)
                .technicianRequired(data.getTechnicianRequired())
                .solutionSteps(new ArrayList<>())
                .build();

        if (data.getSteps() != null) {
            for (SolutionStepData stepData : data.getSteps()) {
                SolutionStep step = SolutionStep.builder()
                        .solutionGuide(guide)
                        .stepNumber(stepData.getStepNumber())
                        .instruction(stepData.getInstruction())
                        .expectedResult(stepData.getExpectedResult())
                        .warning(stepData.getWarning())
                        .build();
                guide.getSolutionSteps().add(step);
            }
        }

        return guide;
    }
}
