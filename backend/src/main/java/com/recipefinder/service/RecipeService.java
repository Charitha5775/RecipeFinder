package com.recipefinder.service;

import com.recipefinder.dto.RecipeRequest;
import com.recipefinder.dto.RecipeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RecipeService {
    Page<RecipeResponse> getAllRecipes(Pageable pageable);
    Page<RecipeResponse> searchRecipes(String name, String diet, String category, Pageable pageable);
    List<RecipeResponse> searchByIngredients(List<String> ingredients);
    RecipeResponse getRecipeById(String id);
    RecipeResponse createRecipe(RecipeRequest recipeRequest);
    RecipeResponse updateRecipe(String id, RecipeRequest recipeRequest);
    void deleteRecipe(String id);
}
