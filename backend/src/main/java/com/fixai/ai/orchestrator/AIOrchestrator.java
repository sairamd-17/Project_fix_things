package com.fixai.ai.orchestrator;

import com.fixai.ai.orchestrator.provider.AIProvider;
import com.fixai.ai.orchestrator.provider.DiagnosisData;
import com.fixai.ai.orchestrator.provider.InvestigationStepData;
import com.fixai.ai.service.DiagnosisEngine;
import com.fixai.ai.service.MediaAnalysisService;
import com.fixai.ai.service.SolutionRecommendationService;
import com.fixai.ai.service.WorkflowGeneratorService;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.Diagnosis;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.InvestigationStep;
import com.fixai.domain.SolutionGuide;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AIOrchestrator {

    private final AIProvider aiProvider;
    private final MediaAnalysisService mediaAnalysisService;
    private final WorkflowGeneratorService workflowGeneratorService;
    private final DiagnosisEngine diagnosisEngine;
    private final SolutionRecommendationService solutionRecommendationService;

    public AIOrchestrator(@Qualifier("openAIProvider") AIProvider aiProvider,
                          MediaAnalysisService mediaAnalysisService,
                          WorkflowGeneratorService workflowGeneratorService,
                          DiagnosisEngine diagnosisEngine,
                          SolutionRecommendationService solutionRecommendationService) {
        this.aiProvider = aiProvider;
        this.mediaAnalysisService = mediaAnalysisService;
        this.workflowGeneratorService = workflowGeneratorService;
        this.diagnosisEngine = diagnosisEngine;
        this.solutionRecommendationService = solutionRecommendationService;
    }

    public StartInvestigationResult executeInitialInvestigation(DiagnosisSession session) {
        String synthesis = mediaAnalysisService.synthesizeEvidence(session);
        List<InvestigationStepData> steps = workflowGeneratorService.generateWorkflow(session, synthesis);
        DiagnosisData diagnosisData = diagnosisEngine.evaluateDiagnosis(session);

        return StartInvestigationResult.builder()
                .evidenceSynthesis(synthesis)
                .workflowSteps(steps)
                .diagnosisData(diagnosisData)
                .build();
    }

    public DiagnosisResult executeReevaluation(DiagnosisSession session) {
        DiagnosisData diagnosisData = diagnosisEngine.evaluateDiagnosis(session);

        List<InvestigationStep> steps = session.getInvestigationSteps();
        boolean allStepsProcessed = steps != null && !steps.isEmpty() &&
                steps.stream().allMatch(s -> Boolean.TRUE.equals(s.getIsCompleted()) || Boolean.TRUE.equals(s.getIsSkipped()));

        SolutionGuide solutionGuide = null;
        if (diagnosisData.getConfidenceScore() >= 85.0 || allStepsProcessed) {
            DeviceProfile device = session.getDeviceProfile();
            String deviceType = device != null ? device.getDeviceType() : "Generic Device";

            Diagnosis tempDiagnosis = session.getDiagnosis();
            if (tempDiagnosis == null) {
                tempDiagnosis = Diagnosis.builder()
                        .session(session)
                        .primaryFault(diagnosisData.getPrimaryFault())
                        .description(diagnosisData.getDescription())
                        .confidenceScore(diagnosisData.getConfidenceScore())
                        .severityLevel(diagnosisData.getSeverityLevel())
                        .isRepairable(diagnosisData.getIsRepairable())
                        .build();
            } else {
                tempDiagnosis.setPrimaryFault(diagnosisData.getPrimaryFault());
                tempDiagnosis.setDescription(diagnosisData.getDescription());
                tempDiagnosis.setConfidenceScore(diagnosisData.getConfidenceScore());
                tempDiagnosis.setSeverityLevel(diagnosisData.getSeverityLevel());
                tempDiagnosis.setIsRepairable(diagnosisData.getIsRepairable());
            }

            solutionGuide = solutionRecommendationService.generateSolutionGuide(tempDiagnosis, deviceType);
        }

        return DiagnosisResult.builder()
                .diagnosisData(diagnosisData)
                .solutionGuide(solutionGuide)
                .build();
    }

    public String processChat(DiagnosisSession session, String userMessage) {
        DeviceProfile device = session.getDeviceProfile();
        String deviceSummary = device != null ? device.getBrand() + " " + device.getModel() + " (" + device.getDeviceType() + ")" : "Unknown Device";
        long completedSteps = session.getInvestigationSteps() != null ?
                session.getInvestigationSteps().stream().filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).count() : 0;

        String context = "Device: " + deviceSummary + ", Title: " + session.getProblemTitle() +
                         ", Status: " + session.getStatus() + ", Completed Steps: " + completedSteps;

        return aiProvider.processChatMessage(context, userMessage);
    }
}
