import React, { useState, useEffect } from 'react';
import { Search } from 'lucide-react';
import './SearchBar.css';

const SearchBar = ({ onSearch, initialValue = '' }) => {
  const [searchTerm, setSearchTerm] = useState(initialValue);

  // Sync with initialValue if it changes externally
  useEffect(() => {
    setSearchTerm(initialValue);
  }, [initialValue]);

  const handleSubmit = (e) => {
    e.preventDefault();
    onSearch(searchTerm);
  };

  return (
    <div className="search-bar-container">
      <form className="search-input-wrapper" onSubmit={handleSubmit} style={{ width: '100%', margin: 0, padding: 0, display: 'flex', alignItems: 'center' }}>
        <Search className="search-icon" size={20} color="var(--text-light)" />
        <input
          type="text"
          className="input-field search-input"
          placeholder="Search recipes by name... (e.g., Fried Rice)"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          style={{ width: '100%' }}
        />
        {/* Invisible submit button to handle Enter key */}
        <button type="submit" style={{ display: 'none' }}>Search</button>
      </form>
    </div>
  );
};
export default SearchBar;
