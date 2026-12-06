package com.recruitment.job.dto;

import com.recruitment.job.entity.JobOffer;

public class JobSummaryResponse {
    private Long id;
    private String title;
    private String companyName;
    private String companyLocation;
    private String location;
    private String contractType;
    private String requiredSkills;
    private String createdAt;
    private String status;

    public static JobSummaryResponse from(JobOffer j) {
        JobSummaryResponse res = new JobSummaryResponse();
        res.id = j.getId();
        res.title = j.getTitle();
        res.companyName = j.getCompany().getName();
        res.companyLocation = j.getCompany().getLocation();
        res.location = j.getLocation();
        res.contractType = j.getContractType();
        res.requiredSkills = j.getRequiredSkills();
        res.createdAt = j.getCreatedAt() != null ? j.getCreatedAt().toLocalDate().toString() : "";
        res.status = j.getStatus() != null ? j.getStatus().name() : "";
        return res;
    }

    // Getters and Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanyLocation() { return companyLocation; }
    public void setCompanyLocation(String companyLocation) { this.companyLocation = companyLocation; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getContractType() { return contractType; }
    public void setContractType(String contractType) { this.contractType = contractType; }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
