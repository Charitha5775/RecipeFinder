import React, { useContext } from 'react';
import RecipeCard from '../components/RecipeCard';
import EmptyState from '../components/EmptyState';
import { FavoritesContext } from '../context/FavoritesContext';

const Favorites = () => {
  const { favorites } = useContext(FavoritesContext);

  return (
    <div className="container page-container" style={{
      "--primary": "#EC4899", 
      "--gradient-primary": "linear-gradient(135deg, #F472B6 0%, #EC4899 100%)", 
      "--shadow-hover": "0 20px 30px -5px rgba(236, 72, 153, 0.25)"
    }}>
      <h1 className="text-center mb-4">Your Favorite Recipes</h1>
      
      {favorites.length === 0 ? (
        <EmptyState 
          message="No favorites yet" 
          subMessage="Start exploring and save your favorite recipes!" 
        />
      ) : (
        <div className="grid-cards">
          {favorites.map(recipe => (
            <RecipeCard key={recipe.id} recipe={recipe} />
          ))}
        </div>
      )}
    </div>
  );
};
export default Favorites;
