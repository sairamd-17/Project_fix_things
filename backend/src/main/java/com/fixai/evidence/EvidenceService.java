package com.fixai.evidence;

import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.Evidence;
import com.fixai.domain.User;
import com.fixai.domain.enums.EvidenceType;
import com.fixai.domain.enums.SessionStatus;
import com.fixai.evidence.dto.EvidenceResponse;
import com.fixai.evidence.dto.EvidenceUploadResponse;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.EvidenceRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import com.fixai.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class EvidenceService {

    private final EvidenceRepository evidenceRepository;
    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public EvidenceUploadResponse uploadEvidence(UUID sessionId, EvidenceType type, MultipartFile file, String description) {
        User user = getCurrentUser();

        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        String fileUrl = fileStorageService.storeFile(file);

        Evidence evidence = Evidence.builder()
                .session(session)
                .type(type)
                .fileUrl(fileUrl)
                .originalName(file.getOriginalFilename())
                .fileSizeBytes(file.getSize())
                .mimeType(file.getContentType())
                .description(description)
                .build();

        if (session.getStatus() == SessionStatus.CREATED) {
            session.setStatus(SessionStatus.INVESTIGATING);
            diagnosisSessionRepository.save(session);
        }

        Evidence savedEvidence = evidenceRepository.save(evidence);

        return EvidenceUploadResponse.builder()
                .evidenceId(savedEvidence.getId())
                .sessionId(session.getId())
                .type(savedEvidence.getType())
                .fileUrl(savedEvidence.getFileUrl())
                .originalName(savedEvidence.getOriginalName())
                .fileSizeBytes(savedEvidence.getFileSizeBytes())
                .mimeType(savedEvidence.getMimeType())
                .createdAt(savedEvidence.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<EvidenceResponse> getEvidenceBySession(UUID sessionId) {
        User user = getCurrentUser();

        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        List<Evidence> evidences = evidenceRepository.findBySessionId(sessionId);

        return evidences.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void deleteEvidence(UUID evidenceId) {
        User user = getCurrentUser();

        Evidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence not found with id: " + evidenceId));

        if (!evidence.getSession().getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this evidence");
        }

        fileStorageService.deleteFile(evidence.getFileUrl());
        evidenceRepository.delete(evidence);
    }

    private EvidenceResponse mapToResponse(Evidence evidence) {
        return EvidenceResponse.builder()
                .evidenceId(evidence.getId())
                .sessionId(evidence.getSession().getId())
                .type(evidence.getType())
                .fileUrl(evidence.getFileUrl())
                .originalName(evidence.getOriginalName())
                .fileSizeBytes(evidence.getFileSizeBytes())
                .mimeType(evidence.getMimeType())
                .description(evidence.getDescription())
                .createdAt(evidence.getCreatedAt())
                .build();
    }
}
