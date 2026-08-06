package com.fixai.investigation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StepProgressRequest {
    private Boolean isCompleted;
    private Boolean isSkipped;
    private String resultNote;
}
