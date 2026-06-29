import React, { useContext } from 'react';
import RecipeCard from '../components/RecipeCard';
import EmptyState from '../components/EmptyState';
import { RecentlyViewedContext } from '../context/RecentlyViewedContext';

const RecentlyViewed = () => {
  const { recentlyViewed, clearRecentlyViewed } = useContext(RecentlyViewedContext);

  return (
    <div className="container page-container" style={{
      "--primary": "#3B82F6", 
      "--gradient-primary": "linear-gradient(135deg, #60A5FA 0%, #3B82F6 100%)", 
      "--shadow-hover": "0 20px 30px -5px rgba(59, 130, 246, 0.25)"
    }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem', flexWrap: 'wrap', gap: '15px' }}>
        <h1 style={{ margin: 0 }}>Recently Viewed</h1>
        {recentlyViewed.length > 0 && (
          <button 
            className="btn-outline clear-history-btn" 
            onClick={clearRecentlyViewed}
            style={{ padding: '8px 18px', fontSize: '0.95rem', borderColor: '#EF4444', color: '#EF4444' }}
            onMouseEnter={(e) => { e.target.style.background = '#EF4444'; e.target.style.color = 'white'; }}
            onMouseLeave={(e) => { e.target.style.background = 'transparent'; e.target.style.color = '#EF4444'; }}
          >
            Clear History
          </button>
        )}
      </div>
      
      {recentlyViewed.length === 0 ? (
        <EmptyState 
          message="No history" 
          subMessage="Recipes you view will appear here." 
        />
      ) : (
        <div className="grid-cards">
          {recentlyViewed.map(recipe => (
            <RecipeCard key={recipe.id} recipe={recipe} />
          ))}
        </div>
      )}
    </div>
  );
};
export default RecentlyViewed;
