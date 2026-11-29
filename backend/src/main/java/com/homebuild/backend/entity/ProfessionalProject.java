package com.homebuild.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "professional_projects")
public class ProfessionalProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String projectTitle;

    @Column(nullable = false)
    private String city;

    private Integer completionYear;

    @Column(precision = 15, scale = 2)
    private BigDecimal projectValue;

    @Column(length = 500)
    private String summary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professional_id", nullable = false)
    private Professional professional;

    public ProfessionalProject() {}

    public ProfessionalProject(String projectTitle, String city, Integer completionYear, BigDecimal projectValue, String summary) {
        this.projectTitle = projectTitle;
        this.city = city;
        this.completionYear = completionYear;
        this.projectValue = projectValue;
        this.summary = summary;
    }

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
    public Professional getProfessional() { return professional; }
    public void setProfessional(Professional professional) { this.professional = professional; }
}
