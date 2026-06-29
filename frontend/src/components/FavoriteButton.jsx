import React, { useContext } from 'react';
import { Heart } from 'lucide-react';
import { FavoritesContext } from '../context/FavoritesContext';

const FavoriteButton = ({ recipe }) => {
  const { isFavorite, addFavorite, removeFavorite } = useContext(FavoritesContext);
  const favorite = isFavorite(recipe.id);

  const toggleFavorite = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (favorite) {
      removeFavorite(recipe.id);
    } else {
      addFavorite(recipe);
    }
  };

  return (
    <button 
      className={`favorite-action-btn ${favorite ? 'is-favorite' : ''}`}
      onClick={toggleFavorite} 
      aria-label="Toggle Favorite"
      style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        background: 'transparent',
        border: 'none',
        cursor: 'pointer',
      }}
    >
      <Heart 
        size={20} 
        color={favorite ? "#EF4444" : "currentColor"} 
        fill={favorite ? "#EF4444" : "none"}
        className="heart-icon"
        style={{ transition: 'all 0.3s ease' }}
      />
      <style>{`
        .favorite-action-btn {
          color: var(--text-light);
          transition: color 0.3s ease;
        }
        .favorite-action-btn:hover {
          color: #D81B60; /* Dark Pink */
        }
        .favorite-action-btn.is-favorite {
          color: #EF4444; /* Red */
        }
      `}</style>
    </button>
  );
};
export default FavoriteButton;
