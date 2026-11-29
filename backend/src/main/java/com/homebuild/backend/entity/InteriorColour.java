package com.homebuild.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "interior_colours")
public class InteriorColour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String colourName;

    @Column(nullable = false, length = 16)
    private String hexCode;

    @Column(nullable = false, length = 32)
    private String rgbValue;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String colourFamily;

    @Column(length = 500)
    private String description;

    private String suitableRoomTypes;
    private String recommendedStyles;

    public InteriorColour() {}

    public InteriorColour(String colourName, String hexCode, String rgbValue, String category,
                          String colourFamily, String description, String suitableRoomTypes, String recommendedStyles) {
        this.colourName = colourName;
        this.hexCode = hexCode;
        this.rgbValue = rgbValue;
        this.category = category;
        this.colourFamily = colourFamily;
        this.description = description;
        this.suitableRoomTypes = suitableRoomTypes;
        this.recommendedStyles = recommendedStyles;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getColourName() { return colourName; }
    public void setColourName(String colourName) { this.colourName = colourName; }
    public String getHexCode() { return hexCode; }
    public void setHexCode(String hexCode) { this.hexCode = hexCode; }
    public String getRgbValue() { return rgbValue; }
    public void setRgbValue(String rgbValue) { this.rgbValue = rgbValue; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getColourFamily() { return colourFamily; }
    public void setColourFamily(String colourFamily) { this.colourFamily = colourFamily; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSuitableRoomTypes() { return suitableRoomTypes; }
    public void setSuitableRoomTypes(String suitableRoomTypes) { this.suitableRoomTypes = suitableRoomTypes; }
    public String getRecommendedStyles() { return recommendedStyles; }
    public void setRecommendedStyles(String recommendedStyles) { this.recommendedStyles = recommendedStyles; }
}
