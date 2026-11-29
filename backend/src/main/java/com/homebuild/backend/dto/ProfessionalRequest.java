package com.homebuild.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public class ProfessionalRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Specialization is required")
    private String specialization;

    @NotNull(message = "Experience in years is required")
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceYears;

    private String qualification;
    private String skills;
    private String description;

    @NotBlank(message = "Contact number is required")
    private String contactNumber;

    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "Location is required")
    private String location;

    private String serviceAreas;
    private String availabilityStatus = "AVAILABLE";

    @Positive(message = "Hourly rate must be positive")
    private BigDecimal hourlyRate;

    @Positive(message = "Daily rate must be positive")
    private BigDecimal dailyRate;

    @Positive(message = "Project rate must be positive")
    private BigDecimal projectRate;

    @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating cannot exceed 5.0")
    private Double rating = 4.5;

    private String profileImageUrl;
    private List<ProfessionalProjectDto> previousProjects;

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
