package com.recruitment.job.dto;

import com.recruitment.job.entity.JobOffer;

public class JobDetailResponse {
    private Long id;
    private String title;
    private String description;
    private String companyName;
    private String companySector;
    private String companyWebsite;
    private String companyDescription;
    private String companyLocation;
    private String location;
    private String contractType;
    private String requiredSkills;
    private String createdAt;
    private String status;

    public static JobDetailResponse from(JobOffer j) {
        JobDetailResponse res = new JobDetailResponse();
        res.id = j.getId();
        res.title = j.getTitle();
        res.description = j.getDescription();
        res.companyName = j.getCompany().getName();
        res.companySector = j.getCompany().getSector();
        res.companyWebsite = j.getCompany().getWebsite();
        res.companyDescription = j.getCompany().getDescription();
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

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanySector() { return companySector; }
    public void setCompanySector(String companySector) { this.companySector = companySector; }

    public String getCompanyWebsite() { return companyWebsite; }
    public void setCompanyWebsite(String companyWebsite) { this.companyWebsite = companyWebsite; }

    public String getCompanyDescription() { return companyDescription; }
    public void setCompanyDescription(String companyDescription) { this.companyDescription = companyDescription; }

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
