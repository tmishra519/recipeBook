package com.mendix.recipeBook.repository;

import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;

/**
 * Class to handle CRUD operations for categories
 */
@Repository
public class CategoryRepository {

    private final HashSet<String> categories;

    public CategoryRepository() {
        categories = new HashSet<>();
    }

    /**
     * Add categories to existing hash set of categories
     * @param categoriesList - list of categories
     */
    public void addCategories(List<String> categoriesList) {
        categories.addAll(categoriesList);
    }

    /**
     * Get all categories
     * @return - a set of distinct categories
     */
    public HashSet<String> getAllCategories() {
        return this.categories;
    }


}
