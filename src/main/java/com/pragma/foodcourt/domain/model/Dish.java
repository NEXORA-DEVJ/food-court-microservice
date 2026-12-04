package com.pragma.foodcourt.domain.model;

public class Dish {

    private Long id;
    private String name;
    private Integer price;
    private String description;
    private String urlImage;
    private boolean active;
    private Long categoryId;
    private Long restaurantId;

    public Dish() {

        // Explicit no-arg constructor required for object instantiation and mapper bindings
    }

    public Long getId() {

        return id;
    }

    public void setId(Long id) {

        this.id = id;
    }

    public String getName() {

        return name;
    }

    public void setName(String name) {

        this.name = name;
    }

    public Integer getPrice() {

        return price;
    }

    public void setPrice(Integer price) {

        this.price = price;
    }

    public String getDescription() {

        return description;
    }

    public void setDescription(String description) {

        this.description = description;
    }

    public String getUrlImage() {

        return urlImage;
    }

    public void setUrlImage(String urlImage) {

        this.urlImage = urlImage;
    }

    public boolean isActive() {

        return active;
    }

    public void setActive(boolean active) {

        this.active = active;
    }

    public Long getCategoryId() {

        return categoryId;
    }

    public void setCategoryId(Long categoryId) {

        this.categoryId = categoryId;
    }

    public Long getRestaurantId() {

        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {

        this.restaurantId = restaurantId;
    }
}