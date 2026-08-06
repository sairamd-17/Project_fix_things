package com.fixai.ai.orchestrator.provider;

import java.util.List;

public interface AIProvider {

    String analyzeEvidence(String deviceType, String brand, String model, String problemTitle, List<String> fileUrls, List<String> descriptions);

    List<InvestigationStepData> generateWorkflow(String deviceType, String problemTitle, String evidenceSummary);

    DiagnosisData evaluateDiagnosis(String deviceType, String problemTitle, List<CompletedStepData> steps);

    SolutionGuideData generateSolutionGuide(String primaryFault, String deviceType);

    String processChatMessage(String sessionContext, String userMessage);
}
