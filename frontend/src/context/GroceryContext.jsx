import React, { createContext, useState, useEffect } from 'react';

export const GroceryContext = createContext();

export const GroceryProvider = ({ children }) => {
  const [groceryItems, setGroceryItems] = useState(() => {
    try {
      const saved = localStorage.getItem('groceryItems');
      return saved ? JSON.parse(saved) : [];
    } catch (e) {
      return [];
    }
  });

  useEffect(() => {
    localStorage.setItem('groceryItems', JSON.stringify(groceryItems));
  }, [groceryItems]);

  const addToGroceryList = (ingredients, recipeTitle) => {
    setGroceryItems(prev => {
      let updatedItems = [...prev];
      const title = recipeTitle || 'Manual Additions';

      ingredients.forEach(ing => {
        const normalizedName = ing.trim().toLowerCase();
        
        // Try to find an existing ingredient (case-insensitive match)
        const existingIndex = updatedItems.findIndex(
          item => item.name.toLowerCase() === normalizedName
        );

        if (existingIndex >= 0) {
          // Ingredient exists, update recipes list
          const existingItem = updatedItems[existingIndex];
          const newRecipes = [...(existingItem.recipes || [])];
          
          if (!newRecipes.includes(title)) {
            newRecipes.push(title);
          }
          
          updatedItems[existingIndex] = {
            ...existingItem,
            recipes: newRecipes
          };
        } else {
          // New ingredient
          updatedItems.push({
            id: `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
            name: ing.trim(),
            recipes: [title],
            completed: false
          });
        }
      });
      
      return updatedItems;
    });
  };

  const toggleGroceryItem = (id) => {
    setGroceryItems(prev => prev.map(item => 
      item.id === id ? { ...item, completed: !item.completed } : item
    ));
  };

  const removeGroceryItem = (id) => {
    setGroceryItems(prev => prev.filter(item => item.id !== id));
  };

  const clearGroceryList = () => {
    setGroceryItems([]);
  };

  const addCustomGroceryItem = (name) => {
    if (!name.trim()) return;
    addToGroceryList([name], 'Manual Additions');
  };

  return (
    <GroceryContext.Provider value={{ 
      groceryItems, 
      addToGroceryList, 
      toggleGroceryItem, 
      removeGroceryItem, 
      clearGroceryList,
      addCustomGroceryItem
    }}>
      {children}
    </GroceryContext.Provider>
  );
};
