package com.fixai.domain;

import com.fixai.domain.enums.RepairDifficulty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "solution_guides")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolutionGuide extends BaseEntity {

    @Column(name = "repairable")
    private Boolean repairable;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty")
    private RepairDifficulty difficulty;

    @Column(name = "estimated_time_minutes")
    private Integer estimatedTimeMinutes;

    @Column(name = "estimated_cost_range")
    private String estimatedCostRange;

    @Column(name = "tools_required_json", columnDefinition = "TEXT")
    private String toolsRequiredJson;

    @Column(name = "safety_notes_json", columnDefinition = "TEXT")
    private String safetyNotesJson;

    @Column(name = "technician_required")
    private Boolean technicianRequired;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diagnosis_id", nullable = false)
    private Diagnosis diagnosis;

    @OneToMany(mappedBy = "solutionGuide", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SolutionStep> solutionSteps = new ArrayList<>();
}
