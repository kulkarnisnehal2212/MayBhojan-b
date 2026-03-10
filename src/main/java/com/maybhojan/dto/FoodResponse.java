package com.maybhojan.dto;

public class FoodResponse {

    private Long id;
    private String name;
    private String category;
    private String description;
    private Double price;
    private Boolean isAvailable;

    public FoodResponse(Long id, String name, String category,
                        String description, Double price, Boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    // getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public Double getPrice() { return price; }
    public Boolean getIsAvailable() { return isAvailable; }
}