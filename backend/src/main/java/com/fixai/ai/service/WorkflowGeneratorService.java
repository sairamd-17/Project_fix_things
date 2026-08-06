package com.fixai.ai.service;

import com.fixai.ai.orchestrator.provider.AIProvider;
import com.fixai.ai.orchestrator.provider.InvestigationStepData;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.DiagnosisSession;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkflowGeneratorService {

    private final AIProvider aiProvider;

    public WorkflowGeneratorService(@Qualifier("openAIProvider") AIProvider aiProvider) {
        this.aiProvider = aiProvider;
    }

    public List<InvestigationStepData> generateWorkflow(DiagnosisSession session, String evidenceSynthesis) {
        DeviceProfile device = session.getDeviceProfile();
        String deviceType = device != null ? device.getDeviceType() : "Generic Device";

        return aiProvider.generateWorkflow(deviceType, session.getProblemTitle(), evidenceSynthesis);
    }
}
