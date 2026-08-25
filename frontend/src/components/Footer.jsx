import React from 'react';
import './Footer.css';

const Footer = () => {
  return (
    <footer className="footer">
      <div className="container footer-content">
        <p className="copyright">&copy; {new Date().getFullYear()} RecipeFinder. All rights reserved.</p>
      </div>
    </footer>
  );
};
export default Footer;