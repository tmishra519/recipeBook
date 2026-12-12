package com.mendix.recipeBook.repository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Class to handle CRUD operations for categories
 */
@Repository
public class CategoryRepository {

    private final Set<String> categories;

    public CategoryRepository() {
        categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    }

    /**
     * Add categories to existing set of categories
     *
     * @param categoriesList - list of categories
     */
    public void addCategories(List<String> categoriesList) {
        categories.addAll(categoriesList);
    }

    /**
     * Get all categories
     *
     * @return - a set of distinct categories sorted alphabetically
     */
    public Set<String> getAllCategories() {
        return Set.copyOf(this.categories);
    }


}
