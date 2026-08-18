package com.recipefinder.service.impl;

import com.recipefinder.dto.RecipeRequest;
import com.recipefinder.dto.RecipeResponse;
import com.recipefinder.exception.ResourceNotFoundException;
import com.recipefinder.model.Recipe;
import com.recipefinder.repository.RecipeRepository;
import com.recipefinder.service.RecipeService;
import com.recipefinder.util.MatchCalculator;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;

    public RecipeServiceImpl(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Override
    public Page<RecipeResponse> getAllRecipes(Pageable pageable) {
        return recipeRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public Page<RecipeResponse> searchRecipes(String name, String diet, String category, Pageable pageable) {
        String searchName = name == null ? "" : name;
        String searchDiet = diet == null ? "" : diet;
        String searchCategory = category == null ? "" : category;
        return recipeRepository.searchWithFilters(searchName, searchDiet, searchCategory, pageable).map(this::mapToResponse);
    }

    @Override
    public List<RecipeResponse> searchByIngredients(List<String> ingredients) {
        List<Recipe> allRecipes = recipeRepository.findAll();

        // Normalise the user's ingredient list to lowercase for comparison
        Set<String> userIngs = ingredients.stream()
                .map(i -> i.trim().toLowerCase())
                .collect(Collectors.toSet());

        return allRecipes.stream()
                .map(recipe -> {
                    RecipeResponse response = mapToResponse(recipe);
                    double matchPercentage = MatchCalculator.calculateMatchPercentage(recipe.getIngredients(), ingredients);
                    response.setMatchPercentage(matchPercentage);

                    // Split recipe ingredients into matched vs missing
                    List<String> recipeIngs = recipe.getIngredients();
                    if (recipeIngs != null) {
                        List<String> matched = recipeIngs.stream()
                                .filter(ri -> userIngs.stream()
                                        .anyMatch(ui -> ri.toLowerCase().contains(ui) || ui.contains(ri.toLowerCase())))
                                .collect(Collectors.toList());
                        List<String> missing = recipeIngs.stream()
                                .filter(ri -> userIngs.stream()
                                        .noneMatch(ui -> ri.toLowerCase().contains(ui) || ui.contains(ri.toLowerCase())))
                                .collect(Collectors.toList());
                        response.setMatchedIngredients(matched);
                        response.setMissingIngredients(missing);
                    }
                    return response;
                })
                .filter(response -> response.getMatchPercentage() > 0)
                .sorted(Comparator.comparing(RecipeResponse::getMatchPercentage).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public RecipeResponse getRecipeById(String id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + id));
        return mapToResponse(recipe);
    }

    @Override
    public RecipeResponse createRecipe(RecipeRequest request) {
        Recipe recipe = new Recipe();
        updateRecipeFromRequest(recipe, request);
        Recipe savedRecipe = recipeRepository.save(recipe);
        return mapToResponse(savedRecipe);
    }

    @Override
    public RecipeResponse updateRecipe(String id, RecipeRequest request) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + id));
        updateRecipeFromRequest(recipe, request);
        Recipe updatedRecipe = recipeRepository.save(recipe);
        return mapToResponse(updatedRecipe);
    }

    @Override
    public void deleteRecipe(String id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + id));
        recipeRepository.delete(recipe);
    }

    private void updateRecipeFromRequest(Recipe recipe, RecipeRequest request) {
        recipe.setTitle(request.getTitle());
        recipe.setImageUrl(request.getImageUrl());
        recipe.setIngredients(request.getIngredients());
        recipe.setInstructions(request.getInstructions());
        recipe.setCookTime(request.getCookTime());
        recipe.setCategory(request.getCategory());
        recipe.setCuisine(request.getCuisine());
        recipe.setNutrition(request.getNutrition());
    }

    private RecipeResponse mapToResponse(Recipe recipe) {
        RecipeResponse response = new RecipeResponse();
        response.setId(recipe.getId());
        response.setTitle(recipe.getTitle());
        response.setDescription(recipe.getDescription());
        response.setImageUrl(recipe.getImageUrl());
        response.setIngredients(recipe.getIngredients());
        if (recipe.getInstructions() != null) {
            response.setInstructions(recipe.getInstructions().stream()
                    .map(inst -> inst.replace("\u00A0", " ").replace("\\xa0", " ").trim())
                    .collect(java.util.stream.Collectors.toList()));
        } else {
            response.setInstructions(null);
        }
        response.setCookTime(recipe.getCookTime());
        response.setPrepTime(recipe.getPrepTime());
        response.setCategory(recipe.getCategory());
        response.setCuisine(recipe.getCuisine());
        response.setDiet(recipe.getDiet());
        response.setServings(recipe.getServings());
        response.setRating(recipe.getRating());
        response.setNutrition(recipe.getNutrition());
        response.setMatchPercentage(0.0);
        return response;
    }
}
