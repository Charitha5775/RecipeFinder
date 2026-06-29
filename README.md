# Recipe Finder

Recipe Finder is a comprehensive culinary companion that transforms how you discover, plan, and cook meals. By leveraging ingredient-based search and intelligent recipe matching, it helps you reduce food waste and find delicious meals you can cook with what you already have in your kitchen. 

## Key Features

🍳 **Ingredient-Based Search**
*   **Pantry Matching:** Input the ingredients you currently have, and the system will find recipes that match, minimizing your need for extra grocery trips.
*   **Missing Ingredients Tracking:** Clearly see which ingredients you have and which ones you're missing for a perfect match.

📖 **Comprehensive Recipe Details**
*   **Step-by-Step Instructions:** Clear, easy-to-follow cooking instructions.
*   **Nutritional Insights:** View detailed nutritional information (macros, calories) for each recipe to meet your dietary goals.

❤️ **Personalized Experience**
*   **Favorites System:** Save your go-to recipes for quick access later.
*   **Recently Viewed:** Never lose track of a recipe you were just looking at; the app automatically logs your viewing history.

🛒 **Smart Grocery Management**
*   **Integrated Grocery List:** Easily add missing ingredients from any recipe directly to your built-in grocery list for your next shopping trip.

🎨 **Modern, Responsive UI**
*   A beautiful, fluid interface built with React and custom CSS, ensuring a smooth experience across devices.

## Tech Stack

**Backend:**
*   **Java & Spring Boot:** Robust, high-performance REST API framework.
*   **Maven:** Dependency management and build tool.
*   **RESTful Architecture:** Clean separation of concerns for data retrieval and user management.

**Frontend:**
*   **React:** For building dynamic and interactive UI components.
*   **React Router:** For seamless single-page application navigation.
*   **Context API:** For global state management (e.g., Recently Viewed, Favorites).
*   **Vanilla CSS:** Custom-built styling system for a unique, modern aesthetic.

## Quick Start Guide

### Prerequisites
*   Java 17+ (or compatible JDK)
*   Node.js 18+
*   Maven

### Installation Steps

1. **Clone the repository**
   ```bash
   git clone <your-repository-url>
   cd RecipeFinder
   ```

2. **Run Backend Server**
   Open a terminal and navigate to the backend directory:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   *The backend will typically start on `http://localhost:8080`.*

3. **Install Dependencies & Start Frontend**
   Open a new terminal and navigate to the frontend directory:
   ```bash
   cd frontend
   npm install
   npm start
   ```
   *The frontend will typically start on `http://localhost:3000`.*

## API Endpoints (Example Structure)

*Note: The exact endpoints depend on your Spring Boot controllers.*

**Recipes:**
*   `GET /api/recipes/search` - Search recipes by name or keyword
*   `GET /api/recipes/findByIngredients` - Find recipes based on a list of ingredients
*   `GET /api/recipes/{id}` - Get full recipe details including nutrition and instructions

**User Data:**
*   `GET /api/favorites` - Retrieve saved favorite recipes
*   `POST /api/favorites` - Add a recipe to favorites
*   `GET /api/grocery` - Get the current grocery list items
*   `POST /api/grocery` - Add items to the grocery list

## Configuration Details

**API Keys:**
The system likely relies on an external recipe API (such as Spoonacular) to fetch recipe and nutritional data. 
*   Ensure your API key is set in the backend configuration file (e.g., `backend/src/main/resources/application.properties` or via environment variables).

## License

This project is licensed under the MIT License — see the `LICENSE` file for details.

© 2026 Charitha Vemuri

## Acknowledgments

*   Thanks to the robust Spring Boot ecosystem for the backend architecture.
*   Thanks to the open-source React community for the frontend tooling.
