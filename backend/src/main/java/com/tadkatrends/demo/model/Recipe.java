package com.tadkatrends.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "hero_ingredient", length = 80)
    private String heroIngredient;

    @Column(name = "meal_time", length = 50)
    private String mealTime;

    @Column(name = "cuisine_style", length = 50)
    private String cuisineStyle;

    @Column(name = "diet", length = 30)
    private String diet;

    @Column(name = "spice_level", length = 40)
    private String spiceLevel;

    @Column(name = "prep_time")
    private Integer prepTime = 15;

    @Column(name = "cook_time")
    private Integer cookTime = 20;

    private Integer calories = 300;

    @JsonIgnore
    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructionsText;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    private Boolean featured = false;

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

    public String getTitle() {
        return name;
    }

    public void setTitle(String title) {
        this.name = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHeroIngredient() {
        return heroIngredient;
    }

    public void setHeroIngredient(String heroIngredient) {
        this.heroIngredient = heroIngredient;
    }

    public String getMealTime() {
        return mealTime;
    }

    public void setMealTime(String mealTime) {
        this.mealTime = mealTime;
    }

    public String getCuisineStyle() {
        return cuisineStyle;
    }

    public void setCuisineStyle(String cuisineStyle) {
        this.cuisineStyle = cuisineStyle;
    }

    public String getDiet() {
        return diet;
    }

    public void setDiet(String diet) {
        this.diet = diet;
    }

    public String getSpiceLevel() {
        return spiceLevel;
    }

    public void setSpiceLevel(String spiceLevel) {
        this.spiceLevel = spiceLevel;
    }

    public Integer getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(Integer prepTime) {
        this.prepTime = prepTime;
    }

    public Integer getCookTime() {
        return cookTime;
    }

    public void setCookTime(Integer cookTime) {
        this.cookTime = cookTime;
    }

    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public String getInstructionsText() {
        return instructionsText;
    }

    public void setInstructionsText(String instructionsText) {
        this.instructionsText = instructionsText;
    }

    // Exposes "instructions" as a List<String> for frontend .map()
    @Transient
    public List<String> getInstructions() {
        if (instructionsText != null && !instructionsText.isBlank()) {
            return Arrays.stream(instructionsText.split("\\.\\s+|\\r?\\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        return List.of(
                "Prepare and chop all fresh ingredients.",
                "Cook with aromatic spices until done.",
                "Garnish and serve hot.");
    }

    public void setInstructions(Object rawInstructions) {
        if (rawInstructions instanceof List<?> list) {
            this.instructionsText = list.stream().map(String::valueOf).collect(Collectors.joining(". "));
        } else if (rawInstructions != null) {
            this.instructionsText = String.valueOf(rawInstructions);
        }
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImage() {
        return imageUrl;
    }

    public void setImage(String image) {
        this.imageUrl = image;
    }

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }

    @Transient
    public List<Map<String, String>> getIngredients() {
        return List.of(
                Map.of("item", heroIngredient != null ? heroIngredient : "Main Ingredient", "qty", "250g"),
                Map.of("item", "Indian Tadka Spices & Oil", "qty", "2 tbsp"),
                Map.of("item", "Fresh Herbs & Seasoning", "qty", "To taste"));
    }
}
