import React, { useEffect, useState, useContext } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Clock, Flame, Tag, MapPin, ChevronLeft, ShoppingCart } from 'lucide-react';
import { recipeAPI } from '../services/api';
import { RecentlyViewedContext } from '../context/RecentlyViewedContext';
import { GroceryContext } from '../context/GroceryContext';
import FavoriteButton from '../components/FavoriteButton';
import LoadingSpinner from '../components/LoadingSpinner';
import './RecipeDetails.css';

const RecipeDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [recipe, setRecipe] = useState(null);
  const [loading, setLoading] = useState(true);
  const { addRecentlyViewed } = useContext(RecentlyViewedContext);
  const { addToGroceryList } = useContext(GroceryContext);

  // Checkbox selection — none selected by default (user picks what they need)
  const [selectedIngs, setSelectedIngs] = useState({});
  const [addedFeedback, setAddedFeedback] = useState(false);

  useEffect(() => {
    window.scrollTo(0, 0);
    const fetchRecipe = async () => {
      try {
        const response = await recipeAPI.getRecipeById(id);
        setRecipe(response.data);
        addRecentlyViewed(response.data);
        // Start with nothing selected — user chooses what to add
        setSelectedIngs({});
      } catch (err) {
        console.error("Failed to fetch recipe", err);
      } finally {
        setLoading(false);
      }
    };
    fetchRecipe();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const handleToggleIngredient = (idx) => {
    setSelectedIngs(prev => ({ ...prev, [idx]: !prev[idx] }));
  };

  const handleSelectAll = () => {
    if (!recipe || !recipe.ingredients) return;
    const allChecked = recipe.ingredients.every((_, idx) => selectedIngs[idx]);
    const nextState = {};
    recipe.ingredients.forEach((_, idx) => {
      nextState[idx] = !allChecked;
    });
    setSelectedIngs(nextState);
  };

  const handleAddToGrocery = () => {
    if (!recipe || !recipe.ingredients) return;
    const toAdd = recipe.ingredients.filter((_, idx) => selectedIngs[idx]);
    if (toAdd.length === 0) return;
    addToGroceryList(toAdd, recipe.title);
    setAddedFeedback(true);
    // Uncheck all after adding
    setSelectedIngs({});
    setTimeout(() => setAddedFeedback(false), 2500);
  };

  const selectedCount = recipe
    ? recipe.ingredients
      ? recipe.ingredients.filter((_, idx) => selectedIngs[idx]).length
      : 0
    : 0;

  const allChecked = recipe && recipe.ingredients &&
    recipe.ingredients.length > 0 &&
    recipe.ingredients.every((_, idx) => selectedIngs[idx]);

  if (loading) return <div className="page-container"><LoadingSpinner /></div>;
  if (!recipe) return <div className="page-container text-center"><h2>Recipe not found</h2></div>;

  return (
    <div className="container page-container recipe-details-page">
      <button className="back-btn" onClick={() => navigate(-1)}>
        <ChevronLeft size={20} /> Back
      </button>

      <div className="recipe-hero">
        <img src={recipe.imageUrl || "https://images.unsplash.com/photo-1495521821757-a1efb6729352?auto=format&fit=crop&q=80&w=1200"} alt={recipe.title} />
        <div className="recipe-hero-overlay">
          <div className="recipe-title-wrapper">
            <h1>{recipe.title}</h1>
            <div className="recipe-actions">
              <FavoriteButton recipe={recipe} />
            </div>
          </div>
          <div className="recipe-meta-tags">
            {recipe.category && <span><Tag size={16} /> {recipe.category}</span>}
            {recipe.cuisine && <span><MapPin size={16} /> {recipe.cuisine}</span>}
            {recipe.diet && <span><Tag size={16} /> {recipe.diet}</span>}
            {recipe.rating && <span>⭐ {recipe.rating}/5</span>}
          </div>
          <div className="recipe-meta-tags" style={{marginTop: '10px'}}>
            {recipe.prepTime && <span><Clock size={16} /> Prep: {recipe.prepTime}</span>}
            {recipe.cookTime && <span><Clock size={16} /> Cook: {recipe.cookTime}</span>}
            {recipe.servings && <span>🍴 {recipe.servings}</span>}
          </div>
        </div>
      </div>

      <div className="recipe-content-grid">
        {recipe.description && (
          <div className="recipe-description glass" style={{gridColumn: '1 / -1', marginBottom: '20px'}}>
            <h2>About this Recipe</h2>
            <p style={{lineHeight: '1.6'}}>{recipe.description}</p>
          </div>
        )}

        {/* Ingredients with checkboxes */}
        <div className="recipe-ingredients glass">
          {/* Header row */}
          <div className="ing-header">
            <h2 style={{ margin: 0 }}>Ingredients</h2>
            <button
              className="btn-primary ing-add-btn"
              onClick={handleAddToGrocery}
              disabled={selectedCount === 0}
              style={{
                background: addedFeedback ? '#2e7d32' : 'var(--gradient-primary)',
                opacity: selectedCount === 0 ? 0.45 : 1,
                padding: '8px 16px',
                fontSize: '0.88rem',
                borderRadius: 'var(--radius-md)',
                display: 'flex',
                alignItems: 'center',
                gap: '6px',
                transition: 'all 0.25s ease'
              }}
            >
              <ShoppingCart size={15} />
              {addedFeedback
                ? 'Added! ✓'
                : selectedCount > 0
                  ? `Add ${selectedCount} to Grocery`
                  : 'Add to Grocery'}
            </button>
          </div>

          {/* Select-all toggle */}
          {recipe.ingredients && recipe.ingredients.length > 0 && (
            <div className="ing-select-all-row">
              <button className="ing-select-all-btn" onClick={handleSelectAll}>
                {allChecked ? 'Deselect All' : 'Select All'}
              </button>
              {selectedCount > 0 && (
                <span className="ing-selected-hint">{selectedCount} selected</span>
              )}
            </div>
          )}

          {/* Ingredient list with native checkboxes */}
          <ul className="ingredients-checklist">
            {recipe.ingredients && recipe.ingredients.map((ing, idx) => (
              <li key={idx} className="ing-check-item">
                <label className="ing-label">
                  <input
                    type="checkbox"
                    checked={!!selectedIngs[idx]}
                    onChange={() => handleToggleIngredient(idx)}
                    className="ing-checkbox"
                  />
                  <span className="ing-name">{ing}</span>
                </label>
              </li>
            ))}
          </ul>
        </div>

        <div className="recipe-instructions glass">
          <h2>Instructions</h2>
          <ol>
            {recipe.instructions && recipe.instructions.map((inst, idx) => (
              <li key={idx}>{inst}</li>
            ))}
          </ol>
        </div>

        {recipe.nutrition && (
          <div className="recipe-nutrition glass">
            <h2>Nutrition Information</h2>
            <div className="nutrition-grid">
              <div className="nutrition-item">
                <Flame size={24} color="var(--primary)" />
                <strong>{recipe.nutrition.calories}</strong>
                <span>Calories</span>
              </div>
              <div className="nutrition-item">
                <strong>{recipe.nutrition.protein}</strong>
                <span>Protein</span>
              </div>
              <div className="nutrition-item">
                <strong>{recipe.nutrition.fat}</strong>
                <span>Fat</span>
              </div>
              <div className="nutrition-item">
                <strong>{recipe.nutrition.carbohydrates}</strong>
                <span>Carbs</span>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
export default RecipeDetails;
