package com.fixai.ai.orchestrator.provider;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Component("openAIProvider")
public class OpenAIProvider implements AIProvider {

    @Value("${openai.api-key:}")
    private String apiKey;

    private final AIProvider fallbackProvider;

    public OpenAIProvider(@Qualifier("mockAIProvider") AIProvider fallbackProvider) {
        this.fallbackProvider = fallbackProvider;
    }

    private boolean isApiKeyConfigured() {
        return StringUtils.hasText(apiKey) && !apiKey.equalsIgnoreCase("none") && !apiKey.contains("YOUR_KEY");
    }

    @Override
    public String analyzeEvidence(String deviceType, String brand, String model, String problemTitle, List<String> fileUrls, List<String> descriptions) {
        if (!isApiKeyConfigured()) {
            log.info("OpenAI API key not configured. Delegating analyzeEvidence to MockAIProvider.");
            return fallbackProvider.analyzeEvidence(deviceType, brand, model, problemTitle, fileUrls, descriptions);
        }
        // Fallback placeholder if API key is provided but direct OpenAI call is not enabled
        return fallbackProvider.analyzeEvidence(deviceType, brand, model, problemTitle, fileUrls, descriptions);
    }

    @Override
    public List<InvestigationStepData> generateWorkflow(String deviceType, String problemTitle, String evidenceSummary) {
        if (!isApiKeyConfigured()) {
            log.info("OpenAI API key not configured. Delegating generateWorkflow to MockAIProvider.");
            return fallbackProvider.generateWorkflow(deviceType, problemTitle, evidenceSummary);
        }
        return fallbackProvider.generateWorkflow(deviceType, problemTitle, evidenceSummary);
    }

    @Override
    public DiagnosisData evaluateDiagnosis(String deviceType, String problemTitle, List<CompletedStepData> steps) {
        if (!isApiKeyConfigured()) {
            log.info("OpenAI API key not configured. Delegating evaluateDiagnosis to MockAIProvider.");
            return fallbackProvider.evaluateDiagnosis(deviceType, problemTitle, steps);
        }
        return fallbackProvider.evaluateDiagnosis(deviceType, problemTitle, steps);
    }

    @Override
    public SolutionGuideData generateSolutionGuide(String primaryFault, String deviceType) {
        if (!isApiKeyConfigured()) {
            log.info("OpenAI API key not configured. Delegating generateSolutionGuide to MockAIProvider.");
            return fallbackProvider.generateSolutionGuide(primaryFault, deviceType);
        }
        return fallbackProvider.generateSolutionGuide(primaryFault, deviceType);
    }

    @Override
    public String processChatMessage(String sessionContext, String userMessage) {
        if (!isApiKeyConfigured()) {
            log.info("OpenAI API key not configured. Delegating processChatMessage to MockAIProvider.");
            return fallbackProvider.processChatMessage(sessionContext, userMessage);
        }
        return fallbackProvider.processChatMessage(sessionContext, userMessage);
    }
}
