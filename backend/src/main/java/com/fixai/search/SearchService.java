package com.fixai.search;

import com.fixai.domain.DeviceProfile;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.User;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.UserRepository;
import com.fixai.search.dto.SessionSearchRequest;
import com.fixai.search.dto.SessionSearchResponse;
import com.fixai.security.SecurityUtils;
import com.fixai.session.dto.SessionResponse;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SearchService {

    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public SessionSearchResponse searchSessions(SessionSearchRequest request) {
        User user = getCurrentUser();

        Specification<DiagnosisSession> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. User Scoping
            predicates.add(cb.equal(root.get("user").get("id"), user.getId()));

            // Join device profile
            Join<DiagnosisSession, DeviceProfile> deviceJoin = root.join("deviceProfile", JoinType.LEFT);

            // 2. Keyword Filter (problemTitle or deviceProfile.model)
            if (StringUtils.hasText(request.getKeyword())) {
                String pattern = "%" + request.getKeyword().toLowerCase() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("problemTitle")), pattern);
                Predicate modelLike = cb.like(cb.lower(deviceJoin.get("model")), pattern);
                predicates.add(cb.or(titleLike, modelLike));
            }

            // 3. Status Filter
            if (request.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }

            // 4. Device Type Filter
            if (StringUtils.hasText(request.getDeviceType())) {
                predicates.add(cb.equal(cb.lower(deviceJoin.get("deviceType")), request.getDeviceType().toLowerCase()));
            }

            // 5. Severity Filter
            if (request.getSeverity() != null) {
                predicates.add(cb.equal(root.get("severityLevel"), request.getSeverity()));
            }

            // 6. Date Range Filter
            if (request.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), request.getStartDate().atStartOfDay()));
            }
            if (request.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), request.getEndDate().atTime(LocalTime.MAX)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        List<DiagnosisSession> sessions = diagnosisSessionRepository.findAll(spec);

        List<SessionResponse> sessionResponses = sessions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return SessionSearchResponse.builder()
                .sessions(sessionResponses)
                .totalResults(sessionResponses.size())
                .build();
    }

    private SessionResponse mapToResponse(DiagnosisSession session) {
        DeviceProfile device = session.getDeviceProfile();
        String summary = device != null ? device.getBrand() + " " + device.getModel() + " (" + device.getDeviceType() + ")" : "";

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
}
