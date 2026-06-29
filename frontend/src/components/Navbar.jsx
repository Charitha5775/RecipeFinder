import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { ChefHat, Heart, History, Search, UtensilsCrossed, ShoppingCart } from 'lucide-react';
import './Navbar.css';

const Navbar = () => {
  const location = useLocation();

  const isActive = (path) => location.pathname === path ? 'active' : '';

  return (
    <nav className="navbar glass">
      <div className="container nav-content">
        <Link to="/" className="nav-brand">
          <ChefHat size={32} color="var(--primary)" />
          <span>RecipeFinder</span>
        </Link>
        <div className="nav-links">
          <Link to="/" className={`nav-link nav-link-search ${isActive('/')}`}>
            <Search size={18} /> Search
          </Link>
          <Link to="/ingredient-search" className={`nav-link nav-link-ingredients ${isActive('/ingredient-search')}`}>
            <UtensilsCrossed size={18} /> By Ingredients
          </Link>
          <Link to="/favorites" className={`nav-link nav-link-favorites ${isActive('/favorites')}`}>
            <Heart size={18} /> Favorites
          </Link>
          <Link to="/recently-viewed" className={`nav-link nav-link-history ${isActive('/recently-viewed')}`}>
            <History size={18} /> History
          </Link>
          <Link to="/grocery" className={`nav-link nav-link-grocery ${isActive('/grocery')}`}>
            <ShoppingCart size={18} /> Grocery
          </Link>
        </div>
      </div>
    </nav>
  );
};
export default Navbar;
