package com.homebuild.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "interior_designs")
public class InteriorDesign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String designName;

    @Column(nullable = false)
    private String roomType;

    @Column(nullable = false)
    private String interiorStyle;

    @Column(nullable = false)
    private String flooringType;

    @Column(nullable = false)
    private String flooringColour;

    @Column(nullable = false, length = 500)
    private String wallPaintColours;

    @Column(columnDefinition = "TEXT")
    private String furnitureRecommendations;

    @Column(columnDefinition = "TEXT")
    private String woodworkDesign;

    @Column(columnDefinition = "TEXT")
    private String lightingSuggestions;

    @Column(columnDefinition = "TEXT")
    private String decorSuggestions;

    @Column(columnDefinition = "TEXT")
    private String recommendedMaterials;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal minBudget;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal maxBudget;

    private String budgetRangeLabel;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String ceilingDetails;
    private String wallColorHex;
    private String ceilingColorHex;
    private String floorColorHex;
    private String woodColorHex;
    private String accentColorHex;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "interior_design_images", joinColumns = @JoinColumn(name = "design_id"))
    @Column(name = "image_url", length = 500)
    private List<String> designImageUrls = new ArrayList<>();

    public InteriorDesign() {}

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
    public String getCeilingDetails() { return ceilingDetails; }
    public void setCeilingDetails(String ceilingDetails) { this.ceilingDetails = ceilingDetails; }
    public String getWallColorHex() { return wallColorHex; }
    public void setWallColorHex(String wallColorHex) { this.wallColorHex = wallColorHex; }
    public String getCeilingColorHex() { return ceilingColorHex; }
    public void setCeilingColorHex(String ceilingColorHex) { this.ceilingColorHex = ceilingColorHex; }
    public String getFloorColorHex() { return floorColorHex; }
    public void setFloorColorHex(String floorColorHex) { this.floorColorHex = floorColorHex; }
    public String getWoodColorHex() { return woodColorHex; }
    public void setWoodColorHex(String woodColorHex) { this.woodColorHex = woodColorHex; }
    public String getAccentColorHex() { return accentColorHex; }
    public void setAccentColorHex(String accentColorHex) { this.accentColorHex = accentColorHex; }
    public List<String> getDesignImageUrls() { return designImageUrls; }
    public void setDesignImageUrls(List<String> designImageUrls) { this.designImageUrls = designImageUrls != null ? designImageUrls : new ArrayList<>(); }
}
