import { useState, useCallback } from 'react';
import { recipeAPI } from '../services/api';

export const useRecipes = () => {
  const [recipes, setRecipes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [totalPages, setTotalPages] = useState(0);

  const fetchRecipes = useCallback(async (page = 0) => {
    setLoading(true);
    setError(null);
    try {
      const response = await recipeAPI.getAllRecipes(page);
      setRecipes(response.data.content);
      setTotalPages(response.data.totalPages);
    } catch (err) {
      setError(err.message || 'Failed to fetch recipes');
    } finally {
      setLoading(false);
    }
  }, []);

  const searchRecipes = useCallback(async (name = '', diet = '', category = '', page = 0) => {
    if (!name.trim() && !diet && !category) {
      return fetchRecipes(page);
    }
    setLoading(true);
    setError(null);
    try {
      const response = await recipeAPI.searchRecipes(name, diet, category, page);
      setRecipes(response.data.content);
      setTotalPages(response.data.totalPages);
    } catch (err) {
      setError(err.message || 'Search failed');
    } finally {
      setLoading(false);
    }
  }, [fetchRecipes]);

  const searchByIngredients = useCallback(async (ingredients) => {
    setLoading(true);
    setError(null);
    try {
      const response = await recipeAPI.searchByIngredients(ingredients);
      setRecipes(response.data); // Return array directly
      setTotalPages(1);
    } catch (err) {
      setError(err.message || 'Ingredient search failed');
    } finally {
      setLoading(false);
    }
  }, []);

  return {
    recipes,
    loading,
    error,
    totalPages,
    fetchRecipes,
    searchRecipes,
    searchByIngredients
  };
};
