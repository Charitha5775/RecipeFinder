import React from 'react';
import { Link } from 'react-router-dom';
import { ChefHat } from 'lucide-react';
import './NotFound.css';

const NotFound = () => {
  return (
    <div className="container page-container not-found">
      <ChefHat size={80} color="var(--primary)" />
      <h1>404</h1>
      <h2>Oops! Page not found</h2>
      <p>The page you are looking for doesn't exist or has been moved.</p>
      <Link to="/" className="btn-primary mt-4">Go Back Home</Link>
    </div>
  );
};
export default NotFound;
