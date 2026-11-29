package com.homebuild.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "blueprints")
public class Blueprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String blueprintName;

    @Column(nullable = false)
    private String plotDimensions;

    @Column(nullable = false)
    private Double plotLengthFt;

    @Column(nullable = false)
    private Double plotWidthFt;

    @Column(nullable = false)
    private Double builtUpAreaSqFt;

    @Column(nullable = false)
    private Integer floors;

    @Column(nullable = false)
    private Integer bedrooms;

    @Column(nullable = false)
    private Integer bathrooms;

    private String kitchenType;
    private Boolean hasLivingRoom = true;
    private Boolean hasParking = true;
    private Boolean hasBalcony = true;
    private String preferredOrientation;

    @Column(columnDefinition = "TEXT")
    private String roomLayoutDetails;

    @Column(nullable = false)
    private String architecturalStyle;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal estimatedCost;

    @Column(length = 500)
    private String blueprintImageUrl;

    @Column(length = 500)
    private String blueprintFileUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    public Blueprint() {}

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
