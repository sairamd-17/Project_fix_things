package com.fixai.ai.service;

import com.fixai.ai.orchestrator.provider.AIProvider;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.Evidence;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MediaAnalysisService {

    private final AIProvider aiProvider;

    public MediaAnalysisService(@Qualifier("openAIProvider") AIProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    public String synthesizeEvidence(DiagnosisSession session) {
        DeviceProfile device = session.getDeviceProfile();
        String deviceType = device != null ? device.getDeviceType() : "Generic Device";
        String brand = device != null ? device.getBrand() : "Generic Brand";
        String model = device != null ? device.getModel() : "Generic Model";

        List<Evidence> evidences = session.getEvidences();
        List<String> fileUrls = evidences != null ? evidences.stream().map(Evidence::getFileUrl).collect(Collectors.toList()) : Collections.emptyList();
        List<String> descriptions = evidences != null ? evidences.stream().map(e -> e.getDescription() != null ? e.getDescription() : "").collect(Collectors.toList()) : Collections.emptyList();

        return aiProvider.analyzeEvidence(deviceType, brand, model, session.getProblemTitle(), fileUrls, descriptions);
    }
}
