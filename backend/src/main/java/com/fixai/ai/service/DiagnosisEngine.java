package com.fixai.ai.service;

import com.fixai.ai.orchestrator.provider.AIProvider;
import com.fixai.ai.orchestrator.provider.CompletedStepData;
import com.fixai.ai.orchestrator.provider.DiagnosisData;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.InvestigationStep;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DiagnosisEngine {

    private final AIProvider aiProvider;

    public DiagnosisEngine(@Qualifier("openAIProvider") AIProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    public DiagnosisData evaluateDiagnosis(DiagnosisSession session) {
        DeviceProfile device = session.getDeviceProfile();
        String deviceType = device != null ? device.getDeviceType() : "Generic Device";

        List<InvestigationStep> steps = session.getInvestigationSteps();
        List<CompletedStepData> completedSteps = steps != null ? steps.stream()
                .map(s -> CompletedStepData.builder()
                        .stepNumber(s.getStepNumber())
                        .title(s.getTitle())
                        .isCompleted(s.getIsCompleted())
                        .isSkipped(s.getIsSkipped())
                        .resultNote(s.getResultNote())
                        .build())
                .collect(Collectors.toList()) : Collections.emptyList();

        return aiProvider.evaluateDiagnosis(deviceType, session.getProblemTitle(), completedSteps);
    }
}
