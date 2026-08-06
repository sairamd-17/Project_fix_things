package com.fixai.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "solution_steps")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolutionStep extends BaseEntity {

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "instruction", columnDefinition = "TEXT", nullable = false)
    private String instruction;

    @Column(name = "expected_result")
    private String expectedResult;

    @Column(name = "warning")
    private String warning;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solution_guide_id", nullable = false)
    private SolutionGuide solutionGuide;
}
