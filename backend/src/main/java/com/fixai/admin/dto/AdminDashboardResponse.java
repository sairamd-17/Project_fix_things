package com.fixai.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private Long totalUsers;
    private Long totalSessions;
    private Long resolvedSessions;
    private Double averageConfidenceScore;
    private Double averageRating;
    private Map<String, Long> categoryBreakdown;
}
