package com.fixai.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fixai.ai.dto.AIChatRequest;
import com.fixai.ai.dto.AIChatResponse;
import com.fixai.ai.dto.DiagnosisResponse;
import com.fixai.ai.dto.SolutionGuideResponse;
import com.fixai.ai.dto.SolutionStepDto;
import com.fixai.ai.dto.StartInvestigationResponse;
import com.fixai.ai.orchestrator.AIOrchestrator;
import com.fixai.ai.orchestrator.StartInvestigationResult;
import com.fixai.ai.orchestrator.provider.InvestigationStepData;
import com.fixai.domain.Diagnosis;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.InvestigationStep;
import com.fixai.domain.SolutionGuide;
import com.fixai.domain.SolutionStep;
import com.fixai.domain.User;
import com.fixai.domain.enums.SessionStatus;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.investigation.dto.StepResponse;
import com.fixai.repository.DiagnosisRepository;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.InvestigationStepRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AIService {

    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final InvestigationStepRepository investigationStepRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final AIOrchestrator aiOrchestrator;
    private final ObjectMapper objectMapper;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public StartInvestigationResponse startInvestigation(UUID sessionId) {
        User user = getCurrentUser();
        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        StartInvestigationResult result = aiOrchestrator.executeInitialInvestigation(session);

        if (session.getInvestigationSteps() != null && !session.getInvestigationSteps().isEmpty()) {
            investigationStepRepository.deleteAll(session.getInvestigationSteps());
            session.getInvestigationSteps().clear();
        }

        List<InvestigationStep> createdSteps = new ArrayList<>();
        if (result.getWorkflowSteps() != null) {
            for (InvestigationStepData stepData : result.getWorkflowSteps()) {
                InvestigationStep step = InvestigationStep.builder()
                        .session(session)
                        .stepNumber(stepData.getStepNumber())
                        .title(stepData.getTitle())
                        .description(stepData.getDescription())
                        .isCompleted(false)
                        .isSkipped(false)
                        .build();
                createdSteps.add(investigationStepRepository.save(step));
            }
        }

        if (session.getDiagnosis() == null && result.getDiagnosisData() != null) {
            Diagnosis diagnosis = Diagnosis.builder()
                    .session(session)
                    .primaryFault(result.getDiagnosisData().getPrimaryFault())
                    .description(result.getDiagnosisData().getDescription())
                    .confidenceScore(result.getDiagnosisData().getConfidenceScore())
                    .severityLevel(result.getDiagnosisData().getSeverityLevel())
                    .isRepairable(result.getDiagnosisData().getIsRepairable())
                    .build();
            Diagnosis savedDiagnosis = diagnosisRepository.save(diagnosis);
            session.setDiagnosis(savedDiagnosis);
        }

        session.setStatus(SessionStatus.INVESTIGATING);
        if (result.getDiagnosisData() != null) {
            session.setConfidenceScore(result.getDiagnosisData().getConfidenceScore());
            session.setSeverityLevel(result.getDiagnosisData().getSeverityLevel());
        }
        diagnosisSessionRepository.save(session);

        List<StepResponse> stepResponses = createdSteps.stream()
                .map(s -> StepResponse.builder()
                        .id(s.getId())
                        .stepNumber(s.getStepNumber())
                        .title(s.getTitle())
                        .description(s.getDescription())
                        .isCompleted(s.getIsCompleted())
                        .isSkipped(s.getIsSkipped())
                        .resultNote(s.getResultNote())
                        .build())
                .collect(Collectors.toList());

        return StartInvestigationResponse.builder()
                .sessionId(session.getId())
                .status(session.getStatus())
                .confidenceScore(session.getConfidenceScore())
                .severityLevel(session.getSeverityLevel())
                .steps(stepResponses)
                .build();
    }

    @Transactional(readOnly = true)
    public DiagnosisResponse getDiagnosis(UUID sessionId) {
        User user = getCurrentUser();
        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        Diagnosis diagnosis = session.getDiagnosis();
        if (diagnosis == null) {
            throw new ResourceNotFoundException("Diagnosis not yet available for session: " + sessionId);
        }

        SolutionGuideResponse guideResponse = null;
        SolutionGuide guide = diagnosis.getSolutionGuide();
        if (guide != null) {
            List<String> tools = parseJsonList(guide.getToolsRequiredJson());
            List<String> safety = parseJsonList(guide.getSafetyNotesJson());

            List<SolutionStepDto> stepDtos = Collections.emptyList();
            if (guide.getSolutionSteps() != null) {
                stepDtos = guide.getSolutionSteps().stream()
                        .map(s -> SolutionStepDto.builder()
                                .stepNumber(s.getStepNumber())
                                .instruction(s.getInstruction())
                                .expectedResult(s.getExpectedResult())
                                .warning(s.getWarning())
                                .build())
                        .collect(Collectors.toList());
            }

            guideResponse = SolutionGuideResponse.builder()
                    .id(guide.getId())
                    .repairable(guide.getRepairable())
                    .difficulty(guide.getDifficulty())
                    .estimatedTimeMinutes(guide.getEstimatedTimeMinutes())
                    .estimatedCostRange(guide.getEstimatedCostRange())
                    .toolsRequired(tools)
                    .safetyNotes(safety)
                    .technicianRequired(guide.getTechnicianRequired())
                    .steps(stepDtos)
                    .build();
        }

        return DiagnosisResponse.builder()
                .id(diagnosis.getId())
                .primaryFault(diagnosis.getPrimaryFault())
                .description(diagnosis.getDescription())
                .confidenceScore(diagnosis.getConfidenceScore())
                .severityLevel(diagnosis.getSeverityLevel())
                .isRepairable(diagnosis.getIsRepairable())
                .solutionGuide(guideResponse)
                .build();
    }

    public AIChatResponse chat(AIChatRequest request) {
        User user = getCurrentUser();
        DiagnosisSession session = diagnosisSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + request.getSessionId()));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        String reply = aiOrchestrator.processChat(session, request.getMessage());

        return AIChatResponse.builder()
                .sessionId(session.getId())
                .reply(reply)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private List<String> parseJsonList(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.error("Failed to parse JSON string to List<String>: {}", json, e);
            return Collections.emptyList();
        }
    }
}
