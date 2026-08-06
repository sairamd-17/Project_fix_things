package com.fixai.session;

import com.fixai.device.dto.DeviceResponse;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.User;
import com.fixai.domain.enums.SessionStatus;
import com.fixai.domain.enums.SeverityLevel;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.repository.DeviceProfileRepository;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import com.fixai.session.dto.CreateSessionRequest;
import com.fixai.session.dto.SessionDetailResponse;
import com.fixai.session.dto.SessionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class SessionService {

    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final DeviceProfileRepository deviceProfileRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public SessionResponse createSession(CreateSessionRequest request) {
        User user = getCurrentUser();

        DeviceProfile deviceProfile = deviceProfileRepository.findById(request.getDeviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + request.getDeviceId()));

        if (!deviceProfile.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this device");
        }

        DiagnosisSession session = DiagnosisSession.builder()
                .user(user)
                .deviceProfile(deviceProfile)
                .problemTitle(request.getProblemTitle())
                .status(SessionStatus.CREATED)
                .confidenceScore(0.0)
                .severityLevel(SeverityLevel.LOW)
                .build();

        DiagnosisSession savedSession = diagnosisSessionRepository.save(session);
        return mapToResponse(savedSession);
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> getUserSessions() {
        User user = getCurrentUser();
        List<DiagnosisSession> sessions = diagnosisSessionRepository.findByUserId(user.getId());
        return sessions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SessionDetailResponse getSessionById(UUID sessionId) {
        User user = getCurrentUser();

        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        DeviceProfile device = session.getDeviceProfile();
        DeviceResponse deviceResponse = DeviceResponse.builder()
                .id(device.getId())
                .deviceType(device.getDeviceType())
                .brand(device.getBrand())
                .model(device.getModel())
                .purchaseYear(device.getPurchaseYear())
                .createdAt(device.getCreatedAt())
                .build();

        String summary = buildDeviceSummary(device);

        return SessionDetailResponse.builder()
                .id(session.getId())
                .deviceId(device.getId())
                .deviceSummary(summary)
                .problemTitle(session.getProblemTitle())
                .status(session.getStatus())
                .confidenceScore(session.getConfidenceScore())
                .severityLevel(session.getSeverityLevel())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .device(deviceResponse)
                .evidenceCount(session.getEvidences() != null ? session.getEvidences().size() : 0)
                .hasDiagnosis(session.getDiagnosis() != null)
                .hasReport(session.getReport() != null)
                .build();
    }

    public SessionResponse closeSession(UUID sessionId) {
        User user = getCurrentUser();

        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        session.setStatus(SessionStatus.CLOSED);
        DiagnosisSession updatedSession = diagnosisSessionRepository.save(session);
        return mapToResponse(updatedSession);
    }

    private SessionResponse mapToResponse(DiagnosisSession session) {
        DeviceProfile device = session.getDeviceProfile();
        String summary = buildDeviceSummary(device);

        return SessionResponse.builder()
                .id(session.getId())
                .deviceId(device != null ? device.getId() : null)
                .deviceSummary(summary)
                .problemTitle(session.getProblemTitle())
                .status(session.getStatus())
                .confidenceScore(session.getConfidenceScore())
                .severityLevel(session.getSeverityLevel())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .build();
    }

    private String buildDeviceSummary(DeviceProfile device) {
        if (device == null) {
            return "";
        }
        return device.getBrand() + " " + device.getModel() + " (" + device.getDeviceType() + ")";
    }
}
