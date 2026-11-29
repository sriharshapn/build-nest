package com.homebuild.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "custom_floor_plans")
public class CustomFloorPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String planName;

    private Long userId;
    private Long blueprintId;

    private Double plotLengthFt;
    private Double plotWidthFt;
    private Double totalAreaSqFt;
    private Integer floors = 1;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String planJson;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String roomMetadataJson;

    @Column(precision = 15, scale = 2)
    private BigDecimal estimatedBudgetInr;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public CustomFloorPlan() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getBlueprintId() { return blueprintId; }
    public void setBlueprintId(Long blueprintId) { this.blueprintId = blueprintId; }
    public Double getPlotLengthFt() { return plotLengthFt; }
    public void setPlotLengthFt(Double plotLengthFt) { this.plotLengthFt = plotLengthFt; }
    public Double getPlotWidthFt() { return plotWidthFt; }
    public void setPlotWidthFt(Double plotWidthFt) { this.plotWidthFt = plotWidthFt; }
    public Double getTotalAreaSqFt() { return totalAreaSqFt; }
    public void setTotalAreaSqFt(Double totalAreaSqFt) { this.totalAreaSqFt = totalAreaSqFt; }
    public Integer getFloors() { return floors; }
    public void setFloors(Integer floors) { this.floors = floors; }
    public String getPlanJson() { return planJson; }
    public void setPlanJson(String planJson) { this.planJson = planJson; }
    public String getRoomMetadataJson() { return roomMetadataJson; }
    public void setRoomMetadataJson(String roomMetadataJson) { this.roomMetadataJson = roomMetadataJson; }
    public BigDecimal getEstimatedBudgetInr() { return estimatedBudgetInr; }
    public void setEstimatedBudgetInr(BigDecimal estimatedBudgetInr) { this.estimatedBudgetInr = estimatedBudgetInr; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
