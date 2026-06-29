import React, { useContext, useState } from 'react';
import { GroceryContext } from '../context/GroceryContext';
import EmptyState from '../components/EmptyState';
import { Trash2, Plus, ShoppingBag, Check } from 'lucide-react';
import './Grocery.css';

const Grocery = () => {
  const { 
    groceryItems, 
    toggleGroceryItem, 
    removeGroceryItem, 
    clearGroceryList, 
    addCustomGroceryItem 
  } = useContext(GroceryContext);

  const [customItem, setCustomItem] = useState('');

  const handleAddCustom = (e) => {
    e.preventDefault();
    if (customItem.trim()) {
      addCustomGroceryItem(customItem);
      setCustomItem('');
    }
  };

  const hasItems = groceryItems.length > 0;

  return (
    <div className="container page-container grocery-page" style={{
      "--primary": "#10B981", 
      "--gradient-primary": "linear-gradient(135deg, #34D399 0%, #10B981 100%)", 
      "--shadow-hover": "0 20px 30px -5px rgba(16, 185, 129, 0.25)"
    }}>
      <div className="grocery-header">
        <div>
          <h1>Your Grocery List</h1>
          <p className="subtitle">Collect ingredients and check them off as you shop.</p>
        </div>
        {hasItems && (
          <button className="btn-outline clear-all-btn" onClick={clearGroceryList}>
            <Trash2 size={16} /> Clear List
          </button>
        )}
      </div>

      <div className="grocery-input-section glass">
        <form onSubmit={handleAddCustom} className="grocery-form">
          <input 
            type="text" 
            placeholder="Add custom item (e.g. Milk, Eggs, Bread)..." 
            value={customItem}
            onChange={(e) => setCustomItem(e.target.value)}
            className="input-field grocery-input"
          />
          <button type="submit" className="btn-primary add-item-btn">
            <Plus size={20} /> Add
          </button>
        </form>
      </div>

      {!hasItems ? (
        <EmptyState 
          message="Your Grocery List is Empty" 
          subMessage="Add ingredients from recipe details or add custom items above."
        />
      ) : (
        <div className="grocery-list-container">
          <div className="recipe-grocery-card glass" style={{ gridColumn: '1 / -1' }}>
            <ul className="grocery-checklist flat-list">
              {groceryItems.map(item => {
                const recipeCount = item.recipes?.length || 0;

                return (
                  <li key={item.id} className={`grocery-item ${item.completed ? 'completed' : ''}`}>
                    <label className="checkbox-container">
                      <input 
                        type="checkbox" 
                        checked={item.completed} 
                        onChange={() => toggleGroceryItem(item.id)}
                      />
                      <span className="checkmark">
                        {item.completed && <Check size={12} color="white" />}
                      </span>
                      <div className="item-details">
                        <span className="item-name">
                          {item.name} {recipeCount > 0 ? `(${recipeCount} recipe${recipeCount > 1 ? 's' : ''})` : ''}
                        </span>
                        {recipeCount > 0 && (
                          <div className="item-recipes-used">
                            <span style={{fontWeight: 600, display: 'block', marginBottom: '4px'}}>Used in:</span>
                            <ul style={{ margin: 0, paddingLeft: '20px', listStyleType: 'circle' }}>
                              {item.recipes.map((rName, i) => (
                                <li key={i}>{rName}</li>
                              ))}
                            </ul>
                          </div>
                        )}
                      </div>
                    </label>
                    <button 
                      className="delete-item-btn" 
                      onClick={() => removeGroceryItem(item.id)}
                      title="Remove item"
                    >
                      <Trash2 size={18} />
                    </button>
                  </li>
                );
              })}
            </ul>
          </div>
        </div>
      )}
    </div>
  );
};

export default Grocery;
