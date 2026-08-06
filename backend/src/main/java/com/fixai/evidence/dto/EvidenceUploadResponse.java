package com.fixai.evidence.dto;

import com.fixai.domain.enums.EvidenceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class EvidenceUploadResponse {

    private UUID evidenceId;
    private UUID sessionId;
    private EvidenceType type;
    private String fileUrl;
    private String originalName;
    private Long fileSizeBytes;
    private String mimeType;
    private LocalDateTime createdAt;
}
