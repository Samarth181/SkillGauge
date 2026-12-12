package com.skillgauge.dto;

import java.time.LocalDateTime;
import java.util.List;

// All request/response shapes live here. We never return the User entity or the password hash.
public class Records {

    public record AuthRequest(String username, String password) {}

    public record AuthResponse(String token, String username, String role) {}

    // Full result shown on the analysis results page.
    public record AnalysisResponse(Long id, int readinessScore, List<String> matchedSkills,
                                   List<String> missingSkills, List<String> skillsToLearn,
                                   List<String> recommendations, String jobDescription,
                                   LocalDateTime createdAt) {}

    // Short version used by the history list.
    public record AnalysisSummary(Long id, int readinessScore, String jobPreview,
                                  LocalDateTime createdAt) {}

    public record UserResponse(Long id, String username, String role, LocalDateTime createdAt) {}

    public record AdminStats(long totalUsers, long totalAnalyses) {}

    public record ErrorResponse(int status, String message) {}
}
