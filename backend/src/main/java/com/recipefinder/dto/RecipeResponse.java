package com.recipefinder.dto;

import com.recipefinder.model.Nutrition;

import java.util.List;

public class RecipeResponse {
    private String id;
    private String title;
    private String description;
    private String imageUrl;
    private List<String> ingredients;
    private List<String> instructions;
    private String cookTime;
    private String prepTime;
    private String category;
    private String cuisine;
    private String diet;
    private String servings;
    private Double rating;
    private Nutrition nutrition;
    private Double matchPercentage; // Only set during ingredient match searches
    private List<String> matchedIngredients; // Ingredients the user already has
    private List<String> missingIngredients;  // Ingredients the user still needs

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<String> getIngredients() { return ingredients; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }

    public List<String> getInstructions() { return instructions; }
    public void setInstructions(List<String> instructions) { this.instructions = instructions; }

    public String getCookTime() { return cookTime; }
    public void setCookTime(String cookTime) { this.cookTime = cookTime; }

    public String getPrepTime() { return prepTime; }
    public void setPrepTime(String prepTime) { this.prepTime = prepTime; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getDiet() { return diet; }
    public void setDiet(String diet) { this.diet = diet; }

    public String getServings() { return servings; }
    public void setServings(String servings) { this.servings = servings; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Nutrition getNutrition() { return nutrition; }
    public void setNutrition(Nutrition nutrition) { this.nutrition = nutrition; }

    public Double getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(Double matchPercentage) { this.matchPercentage = matchPercentage; }

    public List<String> getMatchedIngredients() { return matchedIngredients; }
    public void setMatchedIngredients(List<String> matchedIngredients) { this.matchedIngredients = matchedIngredients; }

    public List<String> getMissingIngredients() { return missingIngredients; }
    public void setMissingIngredients(List<String> missingIngredients) { this.missingIngredients = missingIngredients; }
}
