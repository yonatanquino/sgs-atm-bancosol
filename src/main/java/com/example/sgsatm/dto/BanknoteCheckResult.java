package com.example.sgsatm.dto;

public class BanknoteCheckResult {
    private final String status;
    private final String title;
    private final String reason;
    private final String recommendation;

    public BanknoteCheckResult(String status, String title, String reason, String recommendation) {
        this.status = status;
        this.title = title;
        this.reason = reason;
        this.recommendation = recommendation;
    }

    public String getStatus() { return status; }
    public String getTitle() { return title; }
    public String getReason() { return reason; }
    public String getRecommendation() { return recommendation; }
}
