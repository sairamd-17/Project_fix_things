package com.fixai.repository;

import com.fixai.domain.DiagnosisSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DiagnosisSessionRepository extends JpaRepository<DiagnosisSession, UUID>, JpaSpecificationExecutor<DiagnosisSession> {
    List<DiagnosisSession> findByUserId(UUID userId);
}
