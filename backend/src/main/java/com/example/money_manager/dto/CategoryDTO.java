package com.example.money_manager.dto;

public class CategoryDTO {
    private Long id;
    private String name;
    private String icon;
    private String color;

    public CategoryDTO() {}

    public CategoryDTO(Long id, String name, String icon, String color) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.color = color;
    }

    public static CategoryDTOBuilder builder() {
        return new CategoryDTOBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public static class CategoryDTOBuilder {
        private Long id;
        private String name;
        private String icon;
        private String color;

        public CategoryDTOBuilder id(Long id) { this.id = id; return this; }
        public CategoryDTOBuilder name(String name) { this.name = name; return this; }
        public CategoryDTOBuilder icon(String icon) { this.icon = icon; return this; }
        public CategoryDTOBuilder color(String color) { this.color = color; return this; }
        public CategoryDTO build() { return new CategoryDTO(id, name, icon, color); }
    }
}
