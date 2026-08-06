package com.fixai.ai.orchestrator.provider;

import com.fixai.domain.enums.RepairDifficulty;
import com.fixai.domain.enums.SeverityLevel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component("mockAIProvider")
public class MockAIProvider implements AIProvider {

    @Override
    public String analyzeEvidence(String deviceType, String brand, String model, String problemTitle, List<String> fileUrls, List<String> descriptions) {
        StringBuilder synthesis = new StringBuilder();
        synthesis.append("Device Target: ").append(brand).append(" ").append(model).append(" (").append(deviceType).append("). ");
        synthesis.append("Reported Problem: '").append(problemTitle).append("'. ");
        synthesis.append("Evidence Items Received: ").append(fileUrls != null ? fileUrls.size() : 0).append(". ");
        if (descriptions != null && !descriptions.isEmpty()) {
            synthesis.append("User Notes: ").append(String.join("; ", descriptions)).append(". ");
        }
        synthesis.append("Initial AI Diagnostic Analysis: Multimodal scan identifies potential hardware/system anomaly associated with ").append(deviceType).append(".");
        return synthesis.toString();
    }

    @Override
    public List<InvestigationStepData> generateWorkflow(String deviceType, String problemTitle, String evidenceSummary) {
        List<InvestigationStepData> steps = new ArrayList<>();
        String normalizedType = deviceType != null ? deviceType.toLowerCase() : "";

        if (normalizedType.contains("laptop") || normalizedType.contains("computer")) {
            steps.add(new InvestigationStepData(1, "Power & AC Adapter Inspection", "Verify charging LED status and test outlet connectivity. Re-seat power cable firmly."));
            steps.add(new InvestigationStepData(2, "Hardware RAM Reseat Check", "Disconnect battery power, remove bottom panel, and unclip RAM modules to inspect for corrosion."));
            steps.add(new InvestigationStepData(3, "Display & External Output Test", "Connect an external monitor via HDMI to determine if issue is GPU/Screen or System Motherboard."));
        } else if (normalizedType.contains("car") || normalizedType.contains("vehicle") || normalizedType.contains("auto")) {
            steps.add(new InvestigationStepData(1, "Battery Voltage & Terminal Inspection", "Check for corrosion on battery terminals and verify voltage reading using a multimeter."));
            steps.add(new InvestigationStepData(2, "Fuse Box & Relay Verification", "Locate primary engine fuse box and check ignition and starter relay fuses for blown filaments."));
            steps.add(new InvestigationStepData(3, "Alternator Charge Test", "Start engine and verify battery voltage rises to 13.8V-14.4V while idling."));
        } else if (normalizedType.contains("washing") || normalizedType.contains("washer") || normalizedType.contains("appliance")) {
            steps.add(new InvestigationStepData(1, "Drain Hose & Filter Check", "Inspect bottom access door filter for lint or foreign object blockages. Ensure hose is not kinked."));
            steps.add(new InvestigationStepData(2, "Door Lock Mechanism Test", "Inspect door latch connection and digital error code displays during cycle initialization."));
            steps.add(new InvestigationStepData(3, "Belt & Impeller Inspection", "Unplug power, remove back panel, and inspect drive belt tension."));
        } else {
            steps.add(new InvestigationStepData(1, "Basic Power Cycle & Isolation", "Disconnect main power for 60 seconds and observe status indicator LEDs upon reconnection."));
            steps.add(new InvestigationStepData(2, "Component Visual Inspection", "Check external housing and connections for physical damage, burnt odor, or loose wiring."));
            steps.add(new InvestigationStepData(3, "Functional Diagnostic Test", "Attempt primary operational mode and record error codes or unusual sounds."));
        }

        return steps;
    }

    @Override
    public DiagnosisData evaluateDiagnosis(String deviceType, String problemTitle, List<CompletedStepData> steps) {
        long completedCount = steps != null ? steps.stream().filter(s -> Boolean.TRUE.equals(s.getIsCompleted())).count() : 0;
        long totalCount = steps != null ? steps.size() : 0;

        double confidence = totalCount > 0 ? Math.min(95.0, 40.0 + ((double) completedCount / totalCount) * 55.0) : 40.0;
        String normalizedType = deviceType != null ? deviceType.toLowerCase() : "";

        String fault;
        String description;
        SeverityLevel severity;
        boolean repairable = true;

        if (normalizedType.contains("laptop") || normalizedType.contains("computer")) {
            fault = "RAM Channel Fault / Memory Contact Oxidation";
            description = "Memory module contact pins have developed mild oxidation or poor seating, preventing POST initialization.";
            severity = SeverityLevel.MEDIUM;
        } else if (normalizedType.contains("car") || normalizedType.contains("vehicle")) {
            fault = "Battery Terminal Corrosion & Charge Degradation";
            description = "High resistance across battery terminals causing insufficient cranking amperage during ignition.";
            severity = SeverityLevel.HIGH;
        } else if (normalizedType.contains("washing") || normalizedType.contains("washer")) {
            fault = "Drain Pump Filter Blockage";
            description = "Debris accumulation in lower drain filter pump cavity restricting water discharge.";
            severity = SeverityLevel.LOW;
        } else {
            fault = "Primary Power Supply Anomaly";
            description = "Inconsistent voltage regulation across power input sub-circuit causing intermittent shutdown.";
            severity = SeverityLevel.MEDIUM;
        }

        return DiagnosisData.builder()
                .primaryFault(fault)
                .description(description)
                .confidenceScore(confidence)
                .severityLevel(severity)
                .isRepairable(repairable)
                .build();
    }

    @Override
    public SolutionGuideData generateSolutionGuide(String primaryFault, String deviceType) {
        List<SolutionStepData> solutionSteps = new ArrayList<>();
        solutionSteps.add(SolutionStepData.builder()
                .stepNumber(1)
                .instruction("Disconnect all power sources and ground yourself using an anti-static wrist strap or metal surface touch.")
                .expectedResult("Device completely powered down and safe for handling.")
                .warning("Always ensure main power plug or battery is disconnected before servicing internal components.")
                .build());

        solutionSteps.add(SolutionStepData.builder()
                .stepNumber(2)
                .instruction("Access target compartment and clean contact terminals using isopropyl alcohol (99%) and a soft lint-free brush.")
                .expectedResult("Terminals free of oxidation, dust, and debris.")
                .warning("Do not use water or harsh solvents on electrical contacts.")
                .build());

        solutionSteps.add(SolutionStepData.builder()
                .stepNumber(3)
                .instruction("Re-seat target component firmly until retaining clips click into locked position and reassemble housing.")
                .expectedResult("Component securely latched with clean fitment.")
                .warning("Do not force component into socket; ensure keying alignment aligns with slot.")
                .build());

        return SolutionGuideData.builder()
                .repairable(true)
                .difficulty(RepairDifficulty.EASY)
                .estimatedTimeMinutes(25)
                .estimatedCostRange("$10 - $30")
                .toolsRequired(Arrays.asList("Phillips Screwdriver #1", "Isopropyl Alcohol 99%", "Microfiber Cloth", "Multimeter"))
                .safetyNotes(Arrays.asList("Disconnect power prior to maintenance", "Wear safety glasses when handling battery or chemicals", "Keep small parts organized"))
                .technicianRequired(false)
                .steps(solutionSteps)
                .build();
    }

    @Override
    public String processChatMessage(String sessionContext, String userMessage) {
        return "FixAI Assistant: Based on your session context (" + sessionContext + "), I recommend completing the active investigation step. " +
               "Regarding your query '" + userMessage + "', ensure safety precautions are followed and report any observations in the step result notes.";
    }
}
