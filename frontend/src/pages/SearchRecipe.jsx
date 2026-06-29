import React, { useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import SearchBar from '../components/SearchBar';
import RecipeCard from '../components/RecipeCard';
import Pagination from '../components/Pagination';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import { useRecipes } from '../hooks/useRecipes';

const DIETS = ['Vegetarian', 'Non Vegeterian', 'Vegan', 'High Protein Vegetarian', 'Diabetic Friendly'];
const CATEGORIES = ['Lunch', 'Dinner', 'Breakfast', 'Side Dish', 'Main Course', 'Dessert'];

const SearchRecipe = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const query = searchParams.get('q') || '';
  const diet = searchParams.get('diet') || '';
  const category = searchParams.get('category') || '';
  const page = parseInt(searchParams.get('page') || '0', 10);
  
  const { recipes, loading, totalPages, searchRecipes } = useRecipes();

  useEffect(() => {
    searchRecipes(query, diet, category, page);
  }, [query, diet, category, page, searchRecipes]);

  const handleSearch = useCallback((term) => {
    setSearchParams({ q: term, diet, category, page: 0 });
  }, [setSearchParams, diet, category]);

  const handlePageChange = (newPage) => {
    setSearchParams({ q: query, diet, category, page: newPage });
  };

  const handleDietToggle = (selectedDiet) => {
    const newDiet = diet === selectedDiet ? '' : selectedDiet;
    setSearchParams({ q: query, diet: newDiet, category, page: 0 });
  };

  const handleCategoryToggle = (selectedCat) => {
    const newCat = category === selectedCat ? '' : selectedCat;
    setSearchParams({ q: query, diet, category: newCat, page: 0 });
  };




  return (
    <div className="container page-container">
      <h1 className="text-center mb-4">Search Recipes</h1>
      <SearchBar onSearch={handleSearch} initialValue={query} />

      <div className="filters-section mt-4 mb-4">
        <div className="filter-group mb-3">
          <h4 style={{fontSize: '0.9rem', color: 'var(--text-light)', marginBottom: '10px'}}>Diet</h4>
          <div className="pills-container">
            {DIETS.map(d => (
              <button 
                key={d} 
                className={`pill-btn ${diet === d ? 'active' : ''}`}
                onClick={() => handleDietToggle(d)}
              >
                {d}
              </button>
            ))}
          </div>
        </div>
        
        <div className="filter-group">
          <h4 style={{fontSize: '0.9rem', color: 'var(--text-light)', marginBottom: '10px'}}>Course</h4>
          <div className="pills-container">
            {CATEGORIES.map(c => (
              <button 
                key={c} 
                className={`pill-btn ${category === c ? 'active' : ''}`}
                onClick={() => handleCategoryToggle(c)}
              >
                {c}
              </button>
            ))}
          </div>
        </div>
      </div>
      
      {loading ? (
        <LoadingSpinner />
      ) : recipes.length === 0 ? (
        <EmptyState />
      ) : (
        <>
          <div className="grid-cards">
            {recipes.map(recipe => (
              <RecipeCard key={recipe.id} recipe={recipe} />
            ))}
          </div>
          <Pagination 
            currentPage={page} 
            totalPages={totalPages} 
            onPageChange={handlePageChange} 
          />
        </>
      )}
    </div>
  );
};
export default SearchRecipe;
