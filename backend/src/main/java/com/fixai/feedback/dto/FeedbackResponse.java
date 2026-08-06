package com.fixai.feedback.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackResponse {
    private UUID id;
    private UUID sessionId;
    private Integer rating;
    private String comment;
    private Boolean wasAccurate;
    private LocalDateTime createdAt;
}
