package com.fixai.repository;

import com.fixai.domain.InvestigationStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InvestigationStepRepository extends JpaRepository<InvestigationStep, UUID> {
    List<InvestigationStep> findBySessionIdOrderByStepNumberAsc(UUID sessionId);
}
