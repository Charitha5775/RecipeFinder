import axios from 'axios';

const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.response.use(response => {
  const cleanTitle = (recipe) => {
    if (recipe && typeof recipe.title === 'string') {
      recipe.title = recipe.title.replace(/\s*in hindi$/i, '').trim();
    }
  };

  if (response.data) {
    if (response.data.content && Array.isArray(response.data.content)) {
      response.data.content.forEach(cleanTitle);
    } else if (Array.isArray(response.data)) {
      response.data.forEach(cleanTitle);
    } else {
      cleanTitle(response.data);
    }
  }
  return response;
}, error => {
  return Promise.reject(error);
});

export const recipeAPI = {
  getAllRecipes: (page = 0, size = 12) => 
    api.get(`/recipes?page=${page}&size=${size}`),
    
  searchRecipes: (name = '', diet = '', category = '', page = 0, size = 12) => {
    let url = `/recipes/search?page=${page}&size=${size}`;
    if (name) url += `&name=${encodeURIComponent(name)}`;
    if (diet) url += `&diet=${encodeURIComponent(diet)}`;
    if (category) url += `&category=${encodeURIComponent(category)}`;
    return api.get(url);
  },
    
  searchByIngredients: (ingredients) => 
    api.post(`/recipes/by-ingredients`, { ingredients }),
    
  getRecipeById: (id) => 
    api.get(`/recipes/${id}`)
};

export default api;
