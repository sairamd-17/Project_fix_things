package com.fixai.report;

import com.fixai.dto.common.ApiResponse;
import com.fixai.report.dto.ReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate/{sessionId}")
    public ResponseEntity<ApiResponse<ReportResponse>> generateReport(@PathVariable UUID sessionId) {
        ReportResponse response = reportService.generateReport(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Report generated successfully", response));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<ReportResponse>> getReportBySession(@PathVariable UUID sessionId) {
        ReportResponse response = reportService.getReportBySession(sessionId);
        return ResponseEntity.ok(ApiResponse.ok("Report fetched successfully", response));
    }

    @GetMapping("/download/{reportId}")
    public ResponseEntity<byte[]> downloadReportPdf(@PathVariable UUID reportId) {
        byte[] pdfBytes = reportService.downloadReportPdf(reportId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=FixAI_Diagnostic_Report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
