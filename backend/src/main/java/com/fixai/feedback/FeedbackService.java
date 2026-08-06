package com.fixai.feedback;

import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.Feedback;
import com.fixai.domain.User;
import com.fixai.domain.enums.SessionStatus;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.feedback.dto.FeedbackRequest;
import com.fixai.feedback.dto.FeedbackResponse;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.FeedbackRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public FeedbackResponse submitFeedback(FeedbackRequest request) {
        User user = getCurrentUser();

        DiagnosisSession session = diagnosisSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + request.getSessionId()));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        Feedback feedback = session.getFeedback();
        if (feedback == null) {
            feedback = Feedback.builder()
                    .session(session)
                    .rating(request.getRating())
                    .comment(request.getComment())
                    .build();
        } else {
            feedback.setRating(request.getRating());
            feedback.setComment(request.getComment());
        }

        Feedback savedFeedback = feedbackRepository.save(feedback);
        session.setFeedback(savedFeedback);
        session.setStatus(SessionStatus.CLOSED);
        diagnosisSessionRepository.save(session);

        return FeedbackResponse.builder()
                .id(savedFeedback.getId())
                .sessionId(session.getId())
                .rating(savedFeedback.getRating())
                .comment(savedFeedback.getComment())
                .wasAccurate(request.getWasAccurate() != null ? request.getWasAccurate() : true)
                .createdAt(savedFeedback.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getFeedbackBySession(UUID sessionId) {
        User user = getCurrentUser();

        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        Feedback feedback = feedbackRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for session: " + sessionId));

        return FeedbackResponse.builder()
                .id(feedback.getId())
                .sessionId(session.getId())
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .wasAccurate(true)
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}
