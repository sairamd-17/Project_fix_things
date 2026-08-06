package com.fixai.report.pdf;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fixai.domain.DeviceProfile;
import com.fixai.domain.Diagnosis;
import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.Evidence;
import com.fixai.domain.SolutionGuide;
import com.fixai.domain.SolutionStep;
import com.fixai.exception.FileStorageException;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PdfReportGenerator {

    private final ObjectMapper objectMapper;

    public byte[] generatePdfBytes(DiagnosisSession session) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLUE);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            // 1. Header Banner
            Paragraph title = new Paragraph("FixAI Diagnostic & Repair Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph meta = new Paragraph("Session ID: " + session.getId() + " | Generated: " +
                    (session.getUpdatedAt() != null ? session.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "N/A"), normalFont);
            meta.setAlignment(Element.ALIGN_CENTER);
            meta.setSpacingAfter(15);
            document.add(meta);

            // 2. Device Information
            document.add(new Paragraph("1. Device Specifications", headerFont));
            DeviceProfile device = session.getDeviceProfile();
            PdfPTable deviceTable = new PdfPTable(2);
            deviceTable.setWidthPercentage(100);
            deviceTable.setSpacingBefore(5);
            deviceTable.setSpacingAfter(15);

            deviceTable.addCell(new PdfPCell(new Phrase("Device Type", boldFont)));
            deviceTable.addCell(new PdfPCell(new Phrase(device != null ? device.getDeviceType() : "N/A", normalFont)));
            deviceTable.addCell(new PdfPCell(new Phrase("Brand & Model", boldFont)));
            deviceTable.addCell(new PdfPCell(new Phrase(device != null ? device.getBrand() + " " + device.getModel() : "N/A", normalFont)));
            deviceTable.addCell(new PdfPCell(new Phrase("Purchase Year", boldFont)));
            deviceTable.addCell(new PdfPCell(new Phrase(device != null && device.getPurchaseYear() != null ? String.valueOf(device.getPurchaseYear()) : "N/A", normalFont)));
            document.add(deviceTable);

            // 3. Problem Overview
            document.add(new Paragraph("2. Problem Overview", headerFont));
            PdfPTable problemTable = new PdfPTable(2);
            problemTable.setWidthPercentage(100);
            problemTable.setSpacingBefore(5);
            problemTable.setSpacingAfter(15);

            problemTable.addCell(new PdfPCell(new Phrase("Problem Title", boldFont)));
            problemTable.addCell(new PdfPCell(new Phrase(session.getProblemTitle(), normalFont)));
            problemTable.addCell(new PdfPCell(new Phrase("Status & Severity", boldFont)));
            problemTable.addCell(new PdfPCell(new Phrase(session.getStatus() + " | " + session.getSeverityLevel(), normalFont)));
            problemTable.addCell(new PdfPCell(new Phrase("Confidence Score", boldFont)));
            problemTable.addCell(new PdfPCell(new Phrase(String.format("%.1f%%", session.getConfidenceScore()), normalFont)));
            document.add(problemTable);

            // 4. Evidence Summary
            document.add(new Paragraph("3. Evidence Checklist", headerFont));
            List<Evidence> evidences = session.getEvidences();
            if (evidences != null && !evidences.isEmpty()) {
                PdfPTable evidenceTable = new PdfPTable(3);
                evidenceTable.setWidthPercentage(100);
                evidenceTable.setSpacingBefore(5);
                evidenceTable.setSpacingAfter(15);

                evidenceTable.addCell(new PdfPCell(new Phrase("Type", boldFont)));
                evidenceTable.addCell(new PdfPCell(new Phrase("Original Filename", boldFont)));
                evidenceTable.addCell(new PdfPCell(new Phrase("Description", boldFont)));

                for (Evidence e : evidences) {
                    evidenceTable.addCell(new PdfPCell(new Phrase(e.getType().name(), normalFont)));
                    evidenceTable.addCell(new PdfPCell(new Phrase(e.getOriginalName() != null ? e.getOriginalName() : "N/A", normalFont)));
                    evidenceTable.addCell(new PdfPCell(new Phrase(e.getDescription() != null ? e.getDescription() : "-", normalFont)));
                }
                document.add(evidenceTable);
            } else {
                Paragraph noEvidence = new Paragraph("No media evidence items were uploaded for this session.", normalFont);
                noEvidence.setSpacingAfter(15);
                document.add(noEvidence);
            }

            // 5. Diagnostic Conclusion
            Diagnosis diagnosis = session.getDiagnosis();
            document.add(new Paragraph("4. Diagnostic Conclusion", headerFont));
            if (diagnosis != null) {
                Paragraph diagPara = new Paragraph();
                diagPara.add(new Chunk("Primary Fault: ", boldFont));
                diagPara.add(new Chunk(diagnosis.getPrimaryFault() + "\n", normalFont));
                diagPara.add(new Chunk("Description: ", boldFont));
                diagPara.add(new Chunk((diagnosis.getDescription() != null ? diagnosis.getDescription() : "N/A") + "\n", normalFont));
                diagPara.setSpacingAfter(15);
                document.add(diagPara);
            } else {
                Paragraph noDiag = new Paragraph("No diagnosis evaluated yet.", normalFont);
                noDiag.setSpacingAfter(15);
                document.add(noDiag);
            }

            // 6. Repair Solution Guide
            if (diagnosis != null && diagnosis.getSolutionGuide() != null) {
                SolutionGuide guide = diagnosis.getSolutionGuide();
                document.add(new Paragraph("5. Solution Recommendation Guide", headerFont));

                Paragraph guideMeta = new Paragraph();
                guideMeta.add(new Chunk("Repairable: ", boldFont));
                guideMeta.add(new Chunk((Boolean.TRUE.equals(guide.getRepairable()) ? "Yes (DIY)" : "No (Technician Required)") + "\n", normalFont));
                guideMeta.add(new Chunk("Difficulty: ", boldFont));
                guideMeta.add(new Chunk((guide.getDifficulty() != null ? guide.getDifficulty().name() : "N/A") + "\n", normalFont));
                guideMeta.add(new Chunk("Estimated Time: ", boldFont));
                guideMeta.add(new Chunk((guide.getEstimatedTimeMinutes() != null ? guide.getEstimatedTimeMinutes() + " mins" : "N/A") + "\n", normalFont));
                guideMeta.add(new Chunk("Estimated Cost: ", boldFont));
                guideMeta.add(new Chunk((guide.getEstimatedCostRange() != null ? guide.getEstimatedCostRange() : "N/A") + "\n", normalFont));
                guideMeta.setSpacingAfter(10);
                document.add(guideMeta);

                List<String> tools = parseJsonList(guide.getToolsRequiredJson());
                if (!tools.isEmpty()) {
                    Paragraph toolsPara = new Paragraph();
                    toolsPara.add(new Chunk("Tools Required: ", boldFont));
                    toolsPara.add(new Chunk(String.join(", ", tools) + "\n", normalFont));
                    document.add(toolsPara);
                }

                List<String> safety = parseJsonList(guide.getSafetyNotesJson());
                if (!safety.isEmpty()) {
                    Paragraph safetyPara = new Paragraph();
                    safetyPara.add(new Chunk("Safety Precautions: ", boldFont));
                    safetyPara.add(new Chunk(String.join("; ", safety) + "\n", normalFont));
                    safetyPara.setSpacingAfter(10);
                    document.add(safetyPara);
                }

                if (guide.getSolutionSteps() != null && !guide.getSolutionSteps().isEmpty()) {
                    document.add(new Paragraph("Step-by-Step Instructions:", boldFont));
                    for (SolutionStep step : guide.getSolutionSteps()) {
                        Paragraph stepP = new Paragraph();
                        stepP.add(new Chunk("Step " + step.getStepNumber() + ": ", boldFont));
                        stepP.add(new Chunk(step.getInstruction() + "\n", normalFont));
                        if (StringUtils.hasText(step.getExpectedResult())) {
                            stepP.add(new Chunk("Expected Result: " + step.getExpectedResult() + "\n", normalFont));
                        }
                        if (StringUtils.hasText(step.getWarning())) {
                            stepP.add(new Chunk("Warning: " + step.getWarning() + "\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.RED)));
                        }
                        stepP.setSpacingAfter(5);
                        document.add(stepP);
                    }
                }
            }

            // 7. Footer
            Paragraph footer = new Paragraph("\nDisclaimer: This is an AI-generated diagnostic report. Consult a certified professional technician prior to undertaking hazardous equipment maintenance.",
                    FontFactory.getFont(FontFactory.HELVETICA, 8, Font.ITALIC, Color.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate PDF report for session {}", session.getId(), e);
            throw new FileStorageException("Could not generate PDF diagnostic report", e);
        }
    }

    private List<String> parseJsonList(String json) {
        if (!StringUtils.hasText(json)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
