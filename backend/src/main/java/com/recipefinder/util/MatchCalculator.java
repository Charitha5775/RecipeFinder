package com.recipefinder.util;

import java.util.List;

public class MatchCalculator {
    public static double calculateMatchPercentage(List<String> recipeIngredients, List<String> availableIngredients) {
        if (recipeIngredients == null || recipeIngredients.isEmpty()) return 0.0;
        if (availableIngredients == null || availableIngredients.isEmpty()) return 0.0;
        
        long matchCount = recipeIngredients.stream()
            .filter(recipeIng -> availableIngredients.stream()
                .anyMatch(avail -> recipeIng.toLowerCase().contains(avail.toLowerCase())))
            .count();
            
        return Math.round(((double) matchCount / recipeIngredients.size()) * 100.0 * 100.0) / 100.0;
    }
}
