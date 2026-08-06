package com.fixai.investigation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StepResponse {
    private UUID id;
    private Integer stepNumber;
    private String title;
    private String description;
    private Boolean isCompleted;
    private Boolean isSkipped;
    private String resultNote;
}
