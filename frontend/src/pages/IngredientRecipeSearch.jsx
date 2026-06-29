import React, { useState, useContext } from 'react';
import { Link } from 'react-router-dom';
import IngredientSearch from '../components/IngredientSearch';
import LoadingSpinner from '../components/LoadingSpinner';
import { useRecipes } from '../hooks/useRecipes';
import { GroceryContext } from '../context/GroceryContext';
import { CheckCircle, XCircle, ShoppingCart, ChevronDown, ChevronUp } from 'lucide-react';
import './IngredientRecipeSearch.css';

const IngredientResultCard = ({ recipe }) => {
  const { addToGroceryList } = useContext(GroceryContext);
  const [expanded, setExpanded] = useState(false);
  const [addedFeedback, setAddedFeedback] = useState(false);

  // Local state for checkboxes
  const [selectedMissing, setSelectedMissing] = useState({});

  const matched = recipe.matchedIngredients || [];
  const missing = recipe.missingIngredients || [];

  const toggleMissing = (idx) => {
    setSelectedMissing(prev => ({ ...prev, [idx]: !prev[idx] }));
  };

  const toggleAll = () => {
    const allSelected = missing.length > 0 && missing.every((_, idx) => selectedMissing[idx]);
    const next = {};
    missing.forEach((_, idx) => { next[idx] = !allSelected; });
    setSelectedMissing(next);
  };

  const handleAddToGrocery = () => {
    const toAdd = missing.filter((_, idx) => selectedMissing[idx]);
    if (toAdd.length === 0) return;
    
    addToGroceryList(toAdd, recipe.title);
    setAddedFeedback(true);
    
    // We do NOT clear the checkboxes here, so the user can see what they just added.
    setTimeout(() => setAddedFeedback(false), 2500);
  };

  const selectedCount = missing.filter((_, idx) => selectedMissing[idx]).length;
  const allSelected = missing.length > 0 && missing.every((_, idx) => selectedMissing[idx]);

  return (
    <div className="ingredient-result-card glass">
      <div className="irc-header">
        <img
          src={recipe.imageUrl || 'https://images.unsplash.com/photo-1495521821757-a1efb6729352?auto=format&fit=crop&q=80&w=400'}
          alt={recipe.title}
          className="irc-thumb"
        />
        <div className="irc-header-info">
          <div className="irc-meta-row">
            <span className="irc-match-badge" style={{
              background: recipe.matchPercentage >= 80 ? '#2e7d32' :
                          recipe.matchPercentage >= 50 ? '#e65100' : '#b71c1c'
            }}>
              {Math.round(recipe.matchPercentage)}% Match
            </span>
            {recipe.category && <span className="irc-cat-badge">{recipe.category}</span>}
          </div>
          <Link to={`/recipe/${recipe.id}`} className="irc-title">{recipe.title}</Link>
          <p className="irc-summary">
            <span className="have-count">✓ {matched.length} you have</span>
            &nbsp;·&nbsp;
            <span className="need-count">✗ {missing.length} needed</span>
          </p>
        </div>
        <button className="irc-expand-btn" onClick={() => setExpanded(e => !e)}>
          {expanded ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
        </button>
      </div>

      {expanded && (
        <div className="irc-body">
          {matched.length > 0 && (
            <div className="irc-section">
              <h4 className="irc-section-title have">
                <CheckCircle size={16} /> You Have ({matched.length})
              </h4>
              <ul className="irc-ing-list">
                {matched.map((ing, idx) => (
                  <li key={idx} className="irc-ing-item have">
                    <CheckCircle size={14} color="#2e7d32" style={{ flexShrink: 0, marginTop: 2 }} />
                    <span>{ing}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}

          {missing.length > 0 && (
            <div className="irc-section">
              <div className="irc-missing-header">
                <h4 className="irc-section-title need" style={{ margin: 0 }}>
                  <XCircle size={16} /> Still Need ({missing.length})
                </h4>
                <div className="irc-missing-controls">
                  <button className="irc-toggle-all-btn" onClick={toggleAll}>
                    {allSelected ? 'Deselect All' : 'Select All'}
                  </button>
                  {selectedCount > 0 && (
                    <span className="irc-selected-badge">{selectedCount} selected</span>
                  )}
                </div>
              </div>

              <ul className="irc-ing-list">
                {missing.map((ing, idx) => (
                  <li key={idx} className={`irc-ing-item missing-item ${selectedMissing[idx] ? 'is-selected' : ''}`}>
                    {/* The label wrapping makes the whole row clickable */}
                    <label className="irc-missing-label" style={{ cursor: 'pointer', display: 'flex', width: '100%' }}>
                      <input
                        type="checkbox"
                        checked={!!selectedMissing[idx]}
                        onChange={() => toggleMissing(idx)}
                        className="irc-ing-checkbox"
                        style={{ cursor: 'pointer' }}
                      />
                      <span className="irc-ing-text">{ing}</span>
                    </label>
                  </li>
                ))}
              </ul>

              <button
                className="btn-primary irc-add-btn"
                onClick={handleAddToGrocery}
                disabled={selectedCount === 0 || addedFeedback}
                style={{
                  background: addedFeedback ? '#2e7d32' : 'var(--gradient-primary)',
                  marginTop: '1rem',
                  padding: '9px 20px',
                  fontSize: '0.9rem',
                  borderRadius: 'var(--radius-md)',
                  display: 'flex',
                  alignItems: 'center',
                  gap: '8px',
                  opacity: selectedCount === 0 ? 0.45 : 1,
                  transition: 'all 0.25s ease'
                }}
              >
                <ShoppingCart size={16} />
                {addedFeedback
                  ? `Added! ✓`
                  : selectedCount > 0
                    ? `Add ${selectedCount} to Grocery`
                    : 'Select items to add'}
              </button>
            </div>
          )}

          {missing.length === 0 && (
            <p className="irc-perfect-match">🎉 You have all the ingredients for this recipe!</p>
          )}
        </div>
      )}
    </div>
  );
};

const IngredientRecipeSearch = () => {
  const { recipes, loading, searchByIngredients, error } = useRecipes();
  const [searched, setSearched] = useState(false);

  const handleSearch = (ingredients) => {
    setSearched(true);
    searchByIngredients(ingredients);
  };

  return (
    <div className="container page-container">
      <h1 className="text-center mb-4">Search by Ingredients</h1>
      <p className="text-center mb-4" style={{ color: 'var(--text-light)' }}>
        Enter the ingredients you have — we'll find matching recipes and show what's missing.
      </p>

      <IngredientSearch onSearch={handleSearch} />

      <div className="mt-4">
        {loading ? (
          <LoadingSpinner />
        ) : error ? (
          <p className="error-text">{error}</p>
        ) : searched && recipes.length === 0 ? (
          <p className="text-center" style={{ color: 'var(--text-light)', marginTop: '2rem' }}>
            No matching recipes found. Try adding more ingredients.
          </p>
        ) : recipes.length > 0 ? (
          <div className="ingredient-results-list">
            {recipes.map((recipe, i) => (
              <IngredientResultCard key={recipe.id || i} recipe={recipe} />
            ))}
          </div>
        ) : null}
      </div>
    </div>
  );
};

export default IngredientRecipeSearch;
