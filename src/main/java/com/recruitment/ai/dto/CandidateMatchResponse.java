package com.recruitment.ai.dto;

public class CandidateMatchResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String skills;
    private String experienceSummary;
    private float matchScore;

    public CandidateMatchResponse(Long id, String firstName, String lastName, String email,
                                  String phone, String skills, String experienceSummary, float matchScore) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.skills = skills;
        this.experienceSummary = experienceSummary;
        this.matchScore = matchScore;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getSkills() { return skills; }
    public String getExperienceSummary() { return experienceSummary; }
    public float getMatchScore() { return matchScore; }
}
