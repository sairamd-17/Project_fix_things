package com.fixai.admin;

import com.fixai.admin.dto.AdminDashboardResponse;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.Feedback;
import com.fixai.domain.User;
import com.fixai.domain.enums.SessionStatus;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.FeedbackRepository;
import com.fixai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminDashboardResponse getDashboard() {
        long totalUsers = userRepository.count();
        long totalSessions = diagnosisSessionRepository.count();

        List<DiagnosisSession> sessions = diagnosisSessionRepository.findAll();
        long resolvedSessions = sessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.RESOLVED || s.getStatus() == SessionStatus.CLOSED)
                .count();

        double avgConfidence = sessions.stream()
                .filter(s -> s.getConfidenceScore() != null)
                .mapToDouble(DiagnosisSession::getConfidenceScore)
                .average()
                .orElse(0.0);

        List<Feedback> feedbacks = feedbackRepository.findAll();
        double avgRating = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);

        Map<String, Long> categoryBreakdown = sessions.stream()
                .filter(s -> s.getDeviceProfile() != null && s.getDeviceProfile().getDeviceType() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getDeviceProfile().getDeviceType(),
                        Collectors.counting()
                ));

        return AdminDashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalSessions(totalSessions)
                .resolvedSessions(resolvedSessions)
                .averageConfidenceScore(avgConfidence)
                .averageRating(avgRating)
                .categoryBreakdown(categoryBreakdown)
                .build();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
