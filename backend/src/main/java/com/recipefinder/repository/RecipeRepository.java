package com.recipefinder.repository;

import com.recipefinder.model.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RecipeRepository extends MongoRepository<Recipe, String> {
    
    // Search by title ignoring case
    @Query("{ 'title': { $regex: ?0, $options: 'i' } }")
    Page<Recipe> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Search by title, diet, and category
    @Query("{ 'title': { $regex: ?0, $options: 'i' }, 'diet': { $regex: ?1, $options: 'i' }, 'category': { $regex: ?2, $options: 'i' } }")
    Page<Recipe> searchWithFilters(String title, String diet, String category, Pageable pageable);
}
