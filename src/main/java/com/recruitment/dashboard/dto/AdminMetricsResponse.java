package com.recruitment.dashboard.dto;

public class AdminMetricsResponse {
    private long totalCandidates;
    private long totalRecruiters;
    private long activeJobPostings;
    private long totalApplications;
    private double aiMatchingEfficiency;

    public long getTotalCandidates() { return totalCandidates; }
    public void setTotalCandidates(long totalCandidates) { this.totalCandidates = totalCandidates; }

    public long getTotalRecruiters() { return totalRecruiters; }
    public void setTotalRecruiters(long totalRecruiters) { this.totalRecruiters = totalRecruiters; }

    public long getActiveJobPostings() { return activeJobPostings; }
    public void setActiveJobPostings(long activeJobPostings) { this.activeJobPostings = activeJobPostings; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public double getAiMatchingEfficiency() { return aiMatchingEfficiency; }
    public void setAiMatchingEfficiency(double aiMatchingEfficiency) { this.aiMatchingEfficiency = aiMatchingEfficiency; }
}
