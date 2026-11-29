package com.homebuild.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class InteriorRecommendationRequest {

    @NotBlank(message = "Room type is required")
    private String roomType;

    private String roomDimensions;
    private String flooringType;
    private String flooringColour;
    private String wallColourPreference;
    private String furniturePreference;
    private String woodworkPreference;

    @NotNull(message = "Budget is required")
    @Positive(message = "Budget must be positive")
    private BigDecimal budget;

    private String interiorStyle;
    private String preferredMaterials;
    private String additionalRequirements;

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getRoomDimensions() { return roomDimensions; }
    public void setRoomDimensions(String roomDimensions) { this.roomDimensions = roomDimensions; }
    public String getFlooringType() { return flooringType; }
    public void setFlooringType(String flooringType) { this.flooringType = flooringType; }
    public String getFlooringColour() { return flooringColour; }
    public void setFlooringColour(String flooringColour) { this.flooringColour = flooringColour; }
    public String getWallColourPreference() { return wallColourPreference; }
    public void setWallColourPreference(String wallColourPreference) { this.wallColourPreference = wallColourPreference; }
    public String getFurniturePreference() { return furniturePreference; }
    public void setFurniturePreference(String furniturePreference) { this.furniturePreference = furniturePreference; }
    public String getWoodworkPreference() { return woodworkPreference; }
    public void setWoodworkPreference(String woodworkPreference) { this.woodworkPreference = woodworkPreference; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getInteriorStyle() { return interiorStyle; }
    public void setInteriorStyle(String interiorStyle) { this.interiorStyle = interiorStyle; }
    public String getPreferredMaterials() { return preferredMaterials; }
    public void setPreferredMaterials(String preferredMaterials) { this.preferredMaterials = preferredMaterials; }
    public String getAdditionalRequirements() { return additionalRequirements; }
    public void setAdditionalRequirements(String additionalRequirements) { this.additionalRequirements = additionalRequirements; }
}
