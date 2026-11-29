package com.homebuild.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public class InteriorDesignDto {

    private Long id;

    @NotBlank(message = "Design name is required")
    private String designName;

    @NotBlank(message = "Room type is required")
    private String roomType;

    @NotBlank(message = "Interior style is required")
    private String interiorStyle;

    @NotBlank(message = "Flooring type is required")
    private String flooringType;

    @NotBlank(message = "Flooring colour is required")
    private String flooringColour;

    @NotBlank(message = "Wall paint colours are required")
    private String wallPaintColours;

    private String furnitureRecommendations;
    private String woodworkDesign;
    private String lightingSuggestions;
    private String decorSuggestions;
    private String recommendedMaterials;

    @NotNull(message = "Minimum budget is required")
    @Positive(message = "Minimum budget must be positive")
    private BigDecimal minBudget;

    @NotNull(message = "Maximum budget is required")
    @Positive(message = "Maximum budget must be positive")
    private BigDecimal maxBudget;

    private String budgetRangeLabel;
    private String description;
    private List<String> designImageUrls;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDesignName() { return designName; }
    public void setDesignName(String designName) { this.designName = designName; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getInteriorStyle() { return interiorStyle; }
    public void setInteriorStyle(String interiorStyle) { this.interiorStyle = interiorStyle; }
    public String getFlooringType() { return flooringType; }
    public void setFlooringType(String flooringType) { this.flooringType = flooringType; }
    public String getFlooringColour() { return flooringColour; }
    public void setFlooringColour(String flooringColour) { this.flooringColour = flooringColour; }
    public String getWallPaintColours() { return wallPaintColours; }
    public void setWallPaintColours(String wallPaintColours) { this.wallPaintColours = wallPaintColours; }
    public String getFurnitureRecommendations() { return furnitureRecommendations; }
    public void setFurnitureRecommendations(String furnitureRecommendations) { this.furnitureRecommendations = furnitureRecommendations; }
    public String getWoodworkDesign() { return woodworkDesign; }
    public void setWoodworkDesign(String woodworkDesign) { this.woodworkDesign = woodworkDesign; }
    public String getLightingSuggestions() { return lightingSuggestions; }
    public void setLightingSuggestions(String lightingSuggestions) { this.lightingSuggestions = lightingSuggestions; }
    public String getDecorSuggestions() { return decorSuggestions; }
    public void setDecorSuggestions(String decorSuggestions) { this.decorSuggestions = decorSuggestions; }
    public String getRecommendedMaterials() { return recommendedMaterials; }
    public void setRecommendedMaterials(String recommendedMaterials) { this.recommendedMaterials = recommendedMaterials; }
    public BigDecimal getMinBudget() { return minBudget; }
    public void setMinBudget(BigDecimal minBudget) { this.minBudget = minBudget; }
    public BigDecimal getMaxBudget() { return maxBudget; }
    public void setMaxBudget(BigDecimal maxBudget) { this.maxBudget = maxBudget; }
    public String getBudgetRangeLabel() { return budgetRangeLabel; }
    public void setBudgetRangeLabel(String budgetRangeLabel) { this.budgetRangeLabel = budgetRangeLabel; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getDesignImageUrls() { return designImageUrls; }
    public void setDesignImageUrls(List<String> designImageUrls) { this.designImageUrls = designImageUrls; }
}
