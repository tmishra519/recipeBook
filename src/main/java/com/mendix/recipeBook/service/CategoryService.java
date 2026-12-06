package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service to manage business logic related to categories
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Convert string to title case
     *
     * @param s - String to convert
     * @return - String s in title case
     */
    private static String convertToTitleCase(String s) {
        return Arrays.stream(s.toLowerCase().split("\\s+"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    /**
     * Get all categories
     *
     * @return - a list of distinct categories
     */
    public List<String> getAllCategories() {
        return categoryRepository.getAllCategories().stream().toList();
    }

    /**
     * Update categories based on a list of recipes
     *
     * @param recipes - Current list of in-memory recipes
     */
    public void updateCategories(List<Recipe> recipes) {
        categoryRepository.addCategories(recipes.stream()
                .flatMap(recipe -> recipe.getCategories()
                        .stream()
                        .map(CategoryService::convertToTitleCase))
                .toList());
    }

    /**
     * Update categories based on a list of categories
     *
     * @param categories - Categories to be added
     */
    public void addCategories(List<String> categories) {
        categoryRepository.addCategories(categories
                .stream()
                .map(CategoryService::convertToTitleCase)
                .toList());
    }
}
