import React from 'react';
import { Heart } from 'lucide-react';
import './Footer.css';

const Footer = () => {
  return (
    <footer className="footer">
      <div className="container footer-content">
        <p>
          Made with <Heart size={16} color="var(--primary)" fill="var(--primary)" style={{ verticalAlign: 'middle', margin: '0 4px' }} /> 
          for food lovers
        </p>
        <p className="copyright">&copy; {new Date().getFullYear()} RecipeFinder. All rights reserved.</p>
      </div>
    </footer>
  );
};
export default Footer;
