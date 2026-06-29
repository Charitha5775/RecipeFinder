import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import SearchBar from '../components/SearchBar';
import RecipeCard from '../components/RecipeCard';
import LoadingSpinner from '../components/LoadingSpinner';
import { useRecipes } from '../hooks/useRecipes';
import './Home.css';

const DIETS = ['Vegetarian', 'Non Vegeterian', 'Vegan'];
const CATEGORIES = ['Lunch', 'Dinner', 'Breakfast', 'Side Dish'];

const Home = () => {
  const navigate = useNavigate();
  const { recipes, loading, fetchRecipes } = useRecipes();

  useEffect(() => {
    fetchRecipes(0);
  }, [fetchRecipes]);

  const handleSearch = (term) => {
    if (term.trim()) {
      navigate(`/search?q=${encodeURIComponent(term)}`);
    }
  };

  return (
    <div className="home-page">
      <section className="hero-section">
        <div className="container hero-content">
          <h1 className="hero-title" style={{ whiteSpace: 'nowrap', fontSize: 'clamp(1.5rem, 4vw, 3.5rem)' }}>Discover Your Next Favorite Meal</h1>
          <p className="hero-subtitle">
            Find matching recipes from available ingredients, save favorites,<br/>
            and build smart grocery lists in seconds.
          </p>
          <SearchBar onSearch={handleSearch} />
          
          <div className="quick-filters mt-4" style={{ display: 'flex', flexWrap: 'nowrap', gap: '0.5rem', justifyContent: 'center', overflowX: 'auto', paddingBottom: '10px' }}>
            {CATEGORIES.map(c => (
              <button 
                key={c} 
                className="hero-pill" 
                onClick={() => navigate(`/search?category=${encodeURIComponent(c)}`)}
              >
                {c}
              </button>
            ))}
            {DIETS.map(d => (
              <button 
                key={d} 
                className="hero-pill" 
                onClick={() => navigate(`/search?diet=${encodeURIComponent(d)}`)}
              >
                {d}
              </button>
            ))}
          </div>
        </div>
      </section>

      <section className="container page-container">
        <h2 className="section-title text-center">Popular Recipes</h2>
        {loading ? (
          <LoadingSpinner />
        ) : (
          <div className="grid-cards">
            {recipes.slice(0, 6).map(recipe => (
              <RecipeCard key={recipe.id} recipe={recipe} />
            ))}
          </div>
        )}
      </section>
    </div>
  );
};
export default Home;
