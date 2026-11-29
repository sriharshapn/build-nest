package com.homebuild.backend.dto;

import com.homebuild.backend.entity.InteriorDesign;

/**
 * Frontend-compatible DTO matching the Roomwright combination structure
 * (including wall, ceiling, flooring, woodwork, furniture, lighting, and hex swatches).
 */
public class CombinationViewDto {
    private Long id;
    private String name;
    private String room;
    private String style;
    private String description;
    private String wall;
    private String ceiling;
    private String flooring;
    private String woodwork;
    private String furniture;
    private String lighting;
    private String c_wall;
    private String c_ceiling;
    private String c_floor;
    private String c_wood;
    private String c_accent;

    public static CombinationViewDto from(InteriorDesign d) {
        CombinationViewDto dto = new CombinationViewDto();
        dto.setId(d.getId());
        dto.setName(d.getDesignName());
        dto.setRoom(formatRoom(d.getRoomType()));
        dto.setStyle(formatStyle(d.getInteriorStyle()));
        dto.setDescription(d.getDescription());
        dto.setWall(d.getWallPaintColours());
        dto.setCeiling(d.getCeilingDetails() != null ? d.getCeilingDetails() : "Flat POP ceiling with cove lighting");
        dto.setFlooring(d.getFlooringColour() + " " + d.getFlooringType().toLowerCase());
        dto.setWoodwork(d.getWoodworkDesign());
        dto.setFurniture(d.getFurnitureRecommendations());
        dto.setLighting(d.getLightingSuggestions());
        dto.setC_wall(d.getWallColorHex() != null ? d.getWallColorHex() : "#d9d4cc");
        dto.setC_ceiling(d.getCeilingColorHex() != null ? d.getCeilingColorHex() : "#f4f2ee");
        dto.setC_floor(d.getFloorColorHex() != null ? d.getFloorColorHex() : "#b9a58c");
        dto.setC_wood(d.getWoodColorHex() != null ? d.getWoodColorHex() : "#8a6a4a");
        dto.setC_accent(d.getAccentColorHex() != null ? d.getAccentColorHex() : "#2f6f6a");
        return dto;
    }

    private static String formatRoom(String roomType) {
        if (roomType == null) return "Living room";
        return switch (roomType.toUpperCase()) {
            case "LIVING_ROOM" -> "Living room";
            case "BEDROOM" -> "Bedroom";
            case "KITCHEN" -> "Kitchen";
            case "BATHROOM" -> "Bathroom";
            case "DINING_ROOM" -> "Dining room";
            default -> roomType;
        };
    }

    private static String formatStyle(String style) {
        if (style == null || style.isBlank()) return "Modern";
        String lower = style.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getWall() { return wall; }
    public void setWall(String wall) { this.wall = wall; }
    public String getCeiling() { return ceiling; }
    public void setCeiling(String ceiling) { this.ceiling = ceiling; }
    public String getFlooring() { return flooring; }
    public void setFlooring(String flooring) { this.flooring = flooring; }
    public String getWoodwork() { return woodwork; }
    public void setWoodwork(String woodwork) { this.woodwork = woodwork; }
    public String getFurniture() { return furniture; }
    public void setFurniture(String furniture) { this.furniture = furniture; }
    public String getLighting() { return lighting; }
    public void setLighting(String lighting) { this.lighting = lighting; }
    public String getC_wall() { return c_wall; }
    public void setC_wall(String c_wall) { this.c_wall = c_wall; }
    public String getC_ceiling() { return c_ceiling; }
    public void setC_ceiling(String c_ceiling) { this.c_ceiling = c_ceiling; }
    public String getC_floor() { return c_floor; }
    public void setC_floor(String c_floor) { this.c_floor = c_floor; }
    public String getC_wood() { return c_wood; }
    public void setC_wood(String c_wood) { this.c_wood = c_wood; }
    public String getC_accent() { return c_accent; }
    public void setC_accent(String c_accent) { this.c_accent = c_accent; }
}
