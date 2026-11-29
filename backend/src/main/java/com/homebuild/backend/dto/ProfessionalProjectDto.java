package com.homebuild.backend.dto;

import java.math.BigDecimal;

public class ProfessionalProjectDto {
    private Long id;
    private String projectTitle;
    private String city;
    private Integer completionYear;
    private BigDecimal projectValue;
    private String summary;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Integer getCompletionYear() { return completionYear; }
    public void setCompletionYear(Integer completionYear) { this.completionYear = completionYear; }
    public BigDecimal getProjectValue() { return projectValue; }
    public void setProjectValue(BigDecimal projectValue) { this.projectValue = projectValue; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
