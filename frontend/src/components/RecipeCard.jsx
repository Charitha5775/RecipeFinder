import React from 'react';
import { Link } from 'react-router-dom';
import { Clock, Flame } from 'lucide-react';
import FavoriteButton from './FavoriteButton';
import './RecipeCard.css';

const RecipeCard = ({ recipe }) => {
  return (
    <div className="recipe-card glass">
      <div className="recipe-card-image">
        <img 
          src={recipe.imageUrl || "https://images.unsplash.com/photo-1495521821757-a1efb6729352?auto=format&fit=crop&q=80&w=800"} 
          alt={recipe.title} 
          loading="lazy"
        />
        <div className="recipe-card-favorite">
          <FavoriteButton recipe={recipe} />
        </div>
        {recipe.matchPercentage > 0 && (
          <div className="match-badge">
            {recipe.matchPercentage}% Match
          </div>
        )}
      </div>
      <div className="recipe-card-content">
        <div className="recipe-card-meta">
          <span className="category-badge">{recipe.category || 'General'}</span>
          <span className="cuisine-badge">{recipe.cuisine || 'Global'}</span>
        </div>
        <Link to={`/recipe/${recipe.id}`}>
          <h3 className="recipe-card-title">{recipe.title}</h3>
        </Link>
        <div className="recipe-card-details">
          {recipe.cookTime && (
            <span className="detail-item"><Clock size={16} /> {recipe.cookTime}</span>
          )}
          {recipe.nutrition && recipe.nutrition.calories && (
            <span className="detail-item"><Flame size={16} /> {recipe.nutrition.calories} kcal</span>
          )}
        </div>
      </div>
    </div>
  );
};
export default RecipeCard;
