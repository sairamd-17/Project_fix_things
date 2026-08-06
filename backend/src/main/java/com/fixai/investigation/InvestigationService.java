package com.fixai.investigation;

import com.fixai.ai.orchestrator.AIOrchestrator;
import com.fixai.ai.orchestrator.DiagnosisResult;
import com.fixai.domain.Diagnosis;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.InvestigationStep;
import com.fixai.domain.SolutionGuide;
import com.fixai.domain.User;
import com.fixai.domain.enums.SessionStatus;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.investigation.dto.InvestigationPlanResponse;
import com.fixai.investigation.dto.StepProgressRequest;
import com.fixai.investigation.dto.StepResponse;
import com.fixai.repository.DiagnosisRepository;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.InvestigationStepRepository;
import com.fixai.repository.SolutionGuideRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class InvestigationService {

    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final InvestigationStepRepository investigationStepRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final SolutionGuideRepository solutionGuideRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final AIOrchestrator aiOrchestrator;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public InvestigationPlanResponse getPlan(UUID sessionId) {
        User user = getCurrentUser();
        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        List<InvestigationStep> steps = investigationStepRepository.findBySessionIdOrderByStepNumberAsc(sessionId);
        List<StepResponse> stepResponses = steps.stream()
                .map(this::mapToStepResponse)
                .collect(Collectors.toList());

        long completedCount = steps.stream().filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).count();

        return InvestigationPlanResponse.builder()
                .sessionId(session.getId())
                .status(session.getStatus())
                .confidenceScore(session.getConfidenceScore())
                .completedStepsCount((int) completedCount)
                .totalStepsCount(steps.size())
                .steps(stepResponses)
                .build();
    }

    public InvestigationPlanResponse updateStepProgress(UUID stepId, StepProgressRequest request) {
        User user = getCurrentUser();
        InvestigationStep step = investigationStepRepository.findById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Investigation step not found with id: " + stepId));

        DiagnosisSession session = step.getSession();
        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        if (request.getIsCompleted() != null) {
            step.setIsCompleted(request.getIsCompleted());
        }
        if (request.getIsSkipped() != null) {
            step.setIsSkipped(request.getIsSkipped());
        }
        if (request.getResultNote() != null) {
            step.setResultNote(request.getResultNote());
        }

        investigationStepRepository.save(step);

        DiagnosisResult result = aiOrchestrator.executeReevaluation(session);

        session.setConfidenceScore(result.getDiagnosisData().getConfidenceScore());
        session.setSeverityLevel(result.getDiagnosisData().getSeverityLevel());

        Diagnosis diagnosis = session.getDiagnosis();
        if (diagnosis == null) {
            diagnosis = Diagnosis.builder()
                    .session(session)
                    .primaryFault(result.getDiagnosisData().getPrimaryFault())
                    .description(result.getDiagnosisData().getDescription())
                    .confidenceScore(result.getDiagnosisData().getConfidenceScore())
                    .severityLevel(result.getDiagnosisData().getSeverityLevel())
                    .isRepairable(result.getDiagnosisData().getIsRepairable())
                    .build();
            session.setDiagnosis(diagnosis);
        } else {
            diagnosis.setPrimaryFault(result.getDiagnosisData().getPrimaryFault());
            diagnosis.setDescription(result.getDiagnosisData().getDescription());
            diagnosis.setConfidenceScore(result.getDiagnosisData().getConfidenceScore());
            diagnosis.setSeverityLevel(result.getDiagnosisData().getSeverityLevel());
            diagnosis.setIsRepairable(result.getDiagnosisData().getIsRepairable());
        }
        diagnosisRepository.save(diagnosis);

        if (result.getSolutionGuide() != null) {
            SolutionGuide guide = result.getSolutionGuide();
            guide.setDiagnosis(diagnosis);
            solutionGuideRepository.save(guide);
            session.setStatus(SessionStatus.RESOLVED);
        }

        diagnosisSessionRepository.save(session);

        return getPlan(session.getId());
    }

    public InvestigationPlanResponse skipStep(UUID stepId) {
        return updateStepProgress(stepId, StepProgressRequest.builder()
                .isCompleted(false)
                .isSkipped(true)
                .build());
    }

    private StepResponse mapToStepResponse(InvestigationStep step) {
        return StepResponse.builder()
                .id(step.getId())
                .stepNumber(step.getStepNumber())
                .title(step.getTitle())
                .description(step.getDescription())
                .isCompleted(step.getIsCompleted())
                .isSkipped(step.getIsSkipped())
                .resultNote(step.getResultNote())
                .build();
    }
}
