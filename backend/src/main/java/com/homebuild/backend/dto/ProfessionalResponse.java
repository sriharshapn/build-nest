package com.homebuild.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProfessionalResponse {
    private Long id;
    private String fullName;
    private String category;
    private String specialization;
    private Integer experienceYears;
    private String qualification;
    private String skills;
    private String description;
    private String contactNumber;
    private String email;
    private String city;
    private String location;
    private String serviceAreas;
    private String availabilityStatus;
    private BigDecimal hourlyRate;
    private BigDecimal dailyRate;
    private BigDecimal projectRate;
    private Double rating;
    private String profileImageUrl;
    private List<ProfessionalProjectDto> previousProjects;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getServiceAreas() { return serviceAreas; }
    public void setServiceAreas(String serviceAreas) { this.serviceAreas = serviceAreas; }
    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }
    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }
    public BigDecimal getProjectRate() { return projectRate; }
    public void setProjectRate(BigDecimal projectRate) { this.projectRate = projectRate; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public List<ProfessionalProjectDto> getPreviousProjects() { return previousProjects; }
    public void setPreviousProjects(List<ProfessionalProjectDto> previousProjects) { this.previousProjects = previousProjects; }
}
