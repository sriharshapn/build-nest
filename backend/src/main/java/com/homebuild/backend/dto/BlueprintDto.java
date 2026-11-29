package com.homebuild.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class BlueprintDto {

    private Long id;

    @NotBlank(message = "Blueprint name is required")
    private String blueprintName;

    @NotBlank(message = "Plot dimensions are required")
    private String plotDimensions;

    @NotNull(message = "Plot length is required")
    @Positive(message = "Plot length must be positive")
    private Double plotLengthFt;

    @NotNull(message = "Plot width is required")
    @Positive(message = "Plot width must be positive")
    private Double plotWidthFt;

    @NotNull(message = "Built-up area is required")
    @Positive(message = "Built-up area must be positive")
    private Double builtUpAreaSqFt;

    @NotNull(message = "Floors count is required")
    @Min(value = 1, message = "Floors must be at least 1")
    private Integer floors;

    @NotNull(message = "Bedrooms count is required")
    @Min(value = 1, message = "Bedrooms must be at least 1")
    private Integer bedrooms;

    @NotNull(message = "Bathrooms count is required")
    @Min(value = 1, message = "Bathrooms must be at least 1")
    private Integer bathrooms;

    private String kitchenType;
    private Boolean hasLivingRoom = true;
    private Boolean hasParking = true;
    private Boolean hasBalcony = true;
    private String preferredOrientation;
    private String roomLayoutDetails;

    @NotBlank(message = "Architectural style is required")
    private String architecturalStyle;

    @NotNull(message = "Estimated cost is required")
    @Positive(message = "Estimated cost must be positive")
    private BigDecimal estimatedCost;

    private String blueprintImageUrl;
    private String blueprintFileUrl;
    private String description;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBlueprintName() { return blueprintName; }
    public void setBlueprintName(String blueprintName) { this.blueprintName = blueprintName; }
    public String getPlotDimensions() { return plotDimensions; }
    public void setPlotDimensions(String plotDimensions) { this.plotDimensions = plotDimensions; }
    public Double getPlotLengthFt() { return plotLengthFt; }
    public void setPlotLengthFt(Double plotLengthFt) { this.plotLengthFt = plotLengthFt; }
    public Double getPlotWidthFt() { return plotWidthFt; }
    public void setPlotWidthFt(Double plotWidthFt) { this.plotWidthFt = plotWidthFt; }
    public Double getBuiltUpAreaSqFt() { return builtUpAreaSqFt; }
    public void setBuiltUpAreaSqFt(Double builtUpAreaSqFt) { this.builtUpAreaSqFt = builtUpAreaSqFt; }
    public Integer getFloors() { return floors; }
    public void setFloors(Integer floors) { this.floors = floors; }
    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }
    public Integer getBathrooms() { return bathrooms; }
    public void setBathrooms(Integer bathrooms) { this.bathrooms = bathrooms; }
    public String getKitchenType() { return kitchenType; }
    public void setKitchenType(String kitchenType) { this.kitchenType = kitchenType; }
    public Boolean getHasLivingRoom() { return hasLivingRoom; }
    public void setHasLivingRoom(Boolean hasLivingRoom) { this.hasLivingRoom = hasLivingRoom; }
    public Boolean getHasParking() { return hasParking; }
    public void setHasParking(Boolean hasParking) { this.hasParking = hasParking; }
    public Boolean getHasBalcony() { return hasBalcony; }
    public void setHasBalcony(Boolean hasBalcony) { this.hasBalcony = hasBalcony; }
    public String getPreferredOrientation() { return preferredOrientation; }
    public void setPreferredOrientation(String preferredOrientation) { this.preferredOrientation = preferredOrientation; }
    public String getRoomLayoutDetails() { return roomLayoutDetails; }
    public void setRoomLayoutDetails(String roomLayoutDetails) { this.roomLayoutDetails = roomLayoutDetails; }
    public String getArchitecturalStyle() { return architecturalStyle; }
    public void setArchitecturalStyle(String architecturalStyle) { this.architecturalStyle = architecturalStyle; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }
    public String getBlueprintImageUrl() { return blueprintImageUrl; }
    public void setBlueprintImageUrl(String blueprintImageUrl) { this.blueprintImageUrl = blueprintImageUrl; }
    public String getBlueprintFileUrl() { return blueprintFileUrl; }
    public void setBlueprintFileUrl(String blueprintFileUrl) { this.blueprintFileUrl = blueprintFileUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
