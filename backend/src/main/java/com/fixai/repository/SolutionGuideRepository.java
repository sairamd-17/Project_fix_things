package com.fixai.repository;

import com.fixai.domain.SolutionGuide;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SolutionGuideRepository extends JpaRepository<SolutionGuide, UUID> {
    Optional<SolutionGuide> findByDiagnosisId(UUID diagnosisId);
}
