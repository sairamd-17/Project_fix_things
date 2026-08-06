package com.fixai.repository;

import com.fixai.domain.SolutionStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SolutionStepRepository extends JpaRepository<SolutionStep, UUID> {
    List<SolutionStep> findBySolutionGuideIdOrderByStepNumberAsc(UUID solutionGuideId);
}
