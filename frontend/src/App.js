import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { FavoritesProvider } from './context/FavoritesContext';
import { RecentlyViewedProvider } from './context/RecentlyViewedContext';
import { GroceryProvider } from './context/GroceryContext';

import Navbar from './components/Navbar';
import Footer from './components/Footer';

import Home from './pages/Home';
import SearchRecipe from './pages/SearchRecipe';
import IngredientRecipeSearch from './pages/IngredientRecipeSearch';
import RecipeDetails from './pages/RecipeDetails';
import Favorites from './pages/Favorites';
import RecentlyViewed from './pages/RecentlyViewed';
import Grocery from './pages/Grocery';
import NotFound from './pages/NotFound';

function App() {
  return (
    <FavoritesProvider>
      <RecentlyViewedProvider>
        <GroceryProvider>
          <Router>
            <div className="app-container" style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
              <Navbar />
              <main style={{ flex: 1 }}>
                <Routes>
                  <Route path="/" element={<Home />} />
                  <Route path="/search" element={<SearchRecipe />} />
                  <Route path="/ingredient-search" element={<IngredientRecipeSearch />} />
                  <Route path="/recipe/:id" element={<RecipeDetails />} />
                  <Route path="/favorites" element={<Favorites />} />
                  <Route path="/recently-viewed" element={<RecentlyViewed />} />
                  <Route path="/grocery" element={<Grocery />} />
                  <Route path="*" element={<NotFound />} />
                </Routes>
              </main>
              <Footer />
            </div>
          </Router>
        </GroceryProvider>
      </RecentlyViewedProvider>
    </FavoritesProvider>
  );
}

export default App;
