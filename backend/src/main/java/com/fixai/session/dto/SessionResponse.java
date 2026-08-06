package com.fixai.session.dto;

import com.fixai.domain.enums.SessionStatus;
import com.fixai.domain.enums.SeverityLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {

    private UUID id;
    private UUID deviceId;
    private String deviceSummary;
    private String problemTitle;
    private SessionStatus status;
    private Double confidenceScore;
    private SeverityLevel severityLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
