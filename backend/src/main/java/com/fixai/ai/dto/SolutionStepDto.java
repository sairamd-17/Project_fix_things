package com.fixai.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolutionStepDto {
    private Integer stepNumber;
    private String instruction;
    private String expectedResult;
    private String warning;
}
