package com.homebuild.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "custom_palettes")
public class CustomPalette {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String paletteName;

    private Long userId;
    private String roomType;
    private String interiorStyle;

    @Column(precision = 15, scale = 2)
    private BigDecimal budget;

    @Column(nullable = false, length = 16)
    private String wallsHex;

    @Column(nullable = false, length = 16)
    private String ceilingHex;

    @Column(nullable = false, length = 16)
    private String flooringHex;

    @Column(nullable = false, length = 16)
    private String doorsHex;

    @Column(nullable = false, length = 16)
    private String woodworkHex;

    @Column(nullable = false, length = 16)
    private String furnitureHex;

    @Column(nullable = false, length = 16)
    private String accentHex;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public CustomPalette() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPaletteName() { return paletteName; }
    public void setPaletteName(String paletteName) { this.paletteName = paletteName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getInteriorStyle() { return interiorStyle; }
    public void setInteriorStyle(String interiorStyle) { this.interiorStyle = interiorStyle; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getWallsHex() { return wallsHex; }
    public void setWallsHex(String wallsHex) { this.wallsHex = wallsHex; }
    public String getCeilingHex() { return ceilingHex; }
    public void setCeilingHex(String ceilingHex) { this.ceilingHex = ceilingHex; }
    public String getFlooringHex() { return flooringHex; }
    public void setFlooringHex(String flooringHex) { this.flooringHex = flooringHex; }
    public String getDoorsHex() { return doorsHex; }
    public void setDoorsHex(String doorsHex) { this.doorsHex = doorsHex; }
    public String getWoodworkHex() { return woodworkHex; }
    public void setWoodworkHex(String woodworkHex) { this.woodworkHex = woodworkHex; }
    public String getFurnitureHex() { return furnitureHex; }
    public void setFurnitureHex(String furnitureHex) { this.furnitureHex = furnitureHex; }
    public String getAccentHex() { return accentHex; }
    public void setAccentHex(String accentHex) { this.accentHex = accentHex; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
