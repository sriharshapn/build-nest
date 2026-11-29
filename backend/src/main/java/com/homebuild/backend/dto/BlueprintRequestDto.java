package com.homebuild.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class BlueprintRequestDto {

    @NotNull(message = "Plot length is required")
    @Positive(message = "Plot length must be positive")
    private Double plotLengthFt;

    @NotNull(message = "Plot width is required")
    @Positive(message = "Plot width must be positive")
    private Double plotWidthFt;

    @Positive(message = "Total plot area must be positive")
    private Double totalPlotAreaSqFt;

    @NotNull(message = "Number of floors is required")
    @Min(value = 1, message = "Floors must be at least 1")
    @Max(value = 10, message = "Floors cannot exceed 10")
    private Integer floors;

    @NotNull(message = "Number of bedrooms is required")
    @Min(value = 1, message = "Bedrooms must be at least 1")
    private Integer bedrooms;

    @NotNull(message = "Number of bathrooms is required")
    @Min(value = 1, message = "Bathrooms must be at least 1")
    private Integer bathrooms;

    private String kitchenType;
    private Boolean livingRoomRequired = true;
    private Boolean parkingRequired = true;
    private Boolean balconyRequired = true;

    @NotNull(message = "Budget is required")
    @Positive(message = "Budget must be positive")
    private BigDecimal budget;

    private String preferredArchitecturalStyle;
    private String specialRequirements;
    private String preferredOrientation;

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
}
