package com.recruitment.ai.dto;

public class JobMatchResponse {
    private Long id;
    private String title;
    private String description;
    private String requiredSkills;
    private String location;
    private String contractType;
    private String companyName;
    private float matchScore;

    public JobMatchResponse(Long id, String title, String description, String requiredSkills,
                            String location, String contractType, String companyName, float matchScore) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.requiredSkills = requiredSkills;
        this.location = location;
        this.contractType = contractType;
        this.companyName = companyName;
        this.matchScore = matchScore;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getRequiredSkills() { return requiredSkills; }
    public String getLocation() { return location; }
    public String getContractType() { return contractType; }
    public String getCompanyName() { return companyName; }
    public float getMatchScore() { return matchScore; }
}
