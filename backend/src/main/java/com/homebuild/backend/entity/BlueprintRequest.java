package com.homebuild.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "blueprint_requests")
public class BlueprintRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double plotLengthFt;

    @Column(nullable = false)
    private Double plotWidthFt;

    @Column(nullable = false)
    private Double totalPlotAreaSqFt;

    @Column(nullable = false)
    private Integer floors;

    @Column(nullable = false)
    private Integer bedrooms;

    @Column(nullable = false)
    private Integer bathrooms;

    private String kitchenType;
    private Boolean livingRoomRequired = true;
    private Boolean parkingRequired = true;
    private Boolean balconyRequired = true;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal budget;

    private String preferredArchitecturalStyle;

    @Column(columnDefinition = "TEXT")
    private String specialRequirements;

    private String preferredOrientation;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public BlueprintRequest() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Double getPlotLengthFt() { return plotLengthFt; }
    public void setPlotLengthFt(Double plotLengthFt) { this.plotLengthFt = plotLengthFt; }
    public Double getPlotWidthFt() { return plotWidthFt; }
    public void setPlotWidthFt(Double plotWidthFt) { this.plotWidthFt = plotWidthFt; }
    public Double getTotalPlotAreaSqFt() { return totalPlotAreaSqFt; }
    public void setTotalPlotAreaSqFt(Double totalPlotAreaSqFt) { this.totalPlotAreaSqFt = totalPlotAreaSqFt; }
    public Integer getFloors() { return floors; }
    public void setFloors(Integer floors) { this.floors = floors; }
    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }
    public Integer getBathrooms() { return bathrooms; }
    public void setBathrooms(Integer bathrooms) { this.bathrooms = bathrooms; }
    public String getKitchenType() { return kitchenType; }
    public void setKitchenType(String kitchenType) { this.kitchenType = kitchenType; }
    public Boolean getLivingRoomRequired() { return livingRoomRequired; }
    public void setLivingRoomRequired(Boolean livingRoomRequired) { this.livingRoomRequired = livingRoomRequired; }
    public Boolean getParkingRequired() { return parkingRequired; }
    public void setParkingRequired(Boolean parkingRequired) { this.parkingRequired = parkingRequired; }
    public Boolean getBalconyRequired() { return balconyRequired; }
    public void setBalconyRequired(Boolean balconyRequired) { this.balconyRequired = balconyRequired; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getPreferredArchitecturalStyle() { return preferredArchitecturalStyle; }
    public void setPreferredArchitecturalStyle(String preferredArchitecturalStyle) { this.preferredArchitecturalStyle = preferredArchitecturalStyle; }
    public String getSpecialRequirements() { return specialRequirements; }
    public void setSpecialRequirements(String specialRequirements) { this.specialRequirements = specialRequirements; }
    public String getPreferredOrientation() { return preferredOrientation; }
    public void setPreferredOrientation(String preferredOrientation) { this.preferredOrientation = preferredOrientation; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
