import React from 'react';
import { SearchX } from 'lucide-react';
import './EmptyState.css';

const EmptyState = ({ message = "No recipes found.", subMessage = "Try adjusting your search criteria." }) => {
  return (
    <div className="empty-state">
      <div className="empty-state-icon">
        <SearchX size={48} color="var(--primary)" />
      </div>
      <h3>{message}</h3>
      <p>{subMessage}</p>
    </div>
  );
};
export default EmptyState;
