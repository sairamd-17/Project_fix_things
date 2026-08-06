package com.fixai.report;

import com.fixai.domain.DiagnosisSession;
import com.fixai.domain.Report;
import com.fixai.domain.User;
import com.fixai.exception.BadRequestException;
import com.fixai.exception.ResourceNotFoundException;
import com.fixai.report.dto.ReportResponse;
import com.fixai.report.pdf.PdfReportGenerator;
import com.fixai.repository.DiagnosisSessionRepository;
import com.fixai.repository.ReportRepository;
import com.fixai.repository.UserRepository;
import com.fixai.security.SecurityUtils;
import com.fixai.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final DiagnosisSessionRepository diagnosisSessionRepository;
    private final PdfReportGenerator pdfReportGenerator;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    private User getCurrentUser() {
        String email = securityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public ReportResponse generateReport(UUID sessionId) {
        User user = getCurrentUser();
        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        if (session.getDiagnosis() == null) {
            throw new BadRequestException("Cannot generate report for an un-diagnosed session");
        }

        byte[] pdfBytes = pdfReportGenerator.generatePdfBytes(session);
        String pdfUrl = fileStorageService.storeBytes(pdfBytes, "FixAI_Report_" + sessionId + ".pdf", "reports");

        Report report = session.getReport();
        if (report == null) {
            report = Report.builder()
                    .session(session)
                    .reportUrl(pdfUrl)
                    .summary(session.getDiagnosis().getDescription())
                    .generatedAt(LocalDateTime.now())
                    .build();
        } else {
            fileStorageService.deleteFile(report.getReportUrl());
            report.setReportUrl(pdfUrl);
            report.setSummary(session.getDiagnosis().getDescription());
            report.setGeneratedAt(LocalDateTime.now());
        }

        Report savedReport = reportRepository.save(report);
        session.setReport(savedReport);
        diagnosisSessionRepository.save(session);

        return ReportResponse.builder()
                .id(savedReport.getId())
                .sessionId(session.getId())
                .pdfUrl(savedReport.getReportUrl())
                .generatedAt(savedReport.getGeneratedAt())
                .fileSizeBytes((long) pdfBytes.length)
                .build();
    }

    @Transactional(readOnly = true)
    public ReportResponse getReportBySession(UUID sessionId) {
        User user = getCurrentUser();
        DiagnosisSession session = diagnosisSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnosis session not found with id: " + sessionId));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this session");
        }

        Report report = reportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found for session: " + sessionId));

        byte[] pdfBytes = null;
        try {
            pdfBytes = fileStorageService.loadFileAsBytes(report.getReportUrl());
        } catch (Exception e) {
            // Ignore file read error for size computation if file missing
        }

        return ReportResponse.builder()
                .id(report.getId())
                .sessionId(session.getId())
                .pdfUrl(report.getReportUrl())
                .generatedAt(report.getGeneratedAt())
                .fileSizeBytes(pdfBytes != null ? (long) pdfBytes.length : 0L)
                .build();
    }

    @Transactional(readOnly = true)
    public byte[] downloadReportPdf(UUID reportId) {
        User user = getCurrentUser();
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId));

        if (!report.getSession().getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: You do not own this report");
        }

        return fileStorageService.loadFileAsBytes(report.getReportUrl());
    }
}
