package com.fixai.ai.dto;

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
public class AIChatResponse {
    private UUID sessionId;
    private String reply;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
