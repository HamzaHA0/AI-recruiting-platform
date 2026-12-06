package com.recruitment.account.dto;

public class ProfileUpdateRequest {
    private String firstName;
    private String lastName;
    private String phone;
    private String experienceSummary;
    private String skills;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getExperienceSummary() { return experienceSummary; }
    public void setExperienceSummary(String experienceSummary) { this.experienceSummary = experienceSummary; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
}
