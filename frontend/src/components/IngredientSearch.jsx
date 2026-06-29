import React, { useState } from 'react';
import { Plus, X, UtensilsCrossed } from 'lucide-react';
import './IngredientSearch.css';

const IngredientSearch = ({ onSearch }) => {
  const [inputValue, setInputValue] = useState('');
  const [ingredients, setIngredients] = useState([]);

  const handleAdd = (e) => {
    e.preventDefault();
    if (inputValue.trim() && !ingredients.includes(inputValue.trim().toLowerCase())) {
      setIngredients([...ingredients, inputValue.trim().toLowerCase()]);
      setInputValue('');
    }
  };

  const handleRemove = (item) => {
    setIngredients(ingredients.filter(i => i !== item));
  };

  const handleSearch = () => {
    if (ingredients.length > 0) {
      onSearch(ingredients);
    }
  };

  return (
    <div className="ingredient-search">
      <form onSubmit={handleAdd} className="ingredient-form">
        <input
          type="text"
          className="input-field ingredient-input"
          placeholder="Add an ingredient (e.g., tomato, rice)"
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
        />
        <button type="submit" className="btn-primary add-btn">
          <Plus size={20} /> Add
        </button>
      </form>
      
      <div className="ingredient-tags">
        {ingredients.map(ing => (
          <span key={ing} className="ingredient-tag">
            {ing}
            <button onClick={() => handleRemove(ing)} className="remove-tag">
              <X size={14} />
            </button>
          </span>
        ))}
      </div>

      <div className="ingredient-action">
        <button 
          className="btn-primary search-btn" 
          onClick={handleSearch}
          disabled={ingredients.length === 0}
        >
          <UtensilsCrossed size={20} /> Find Matching Recipes
        </button>
      </div>
    </div>
  );
};
export default IngredientSearch;
