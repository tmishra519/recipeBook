package com.mendix.recipeBook.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for {@link CategoryService}
 */
@SpringBootTest
public class CategoryServiceTest {

    @Autowired
    CategoryService categoryService;

    @Test
    void shouldAddCategories() {
        int initialSize = categoryService.getAllCategories().size();
        categoryService.addCategories(List.of("DESSERTS", "CAKE", "SALAD", "CAKE"));
        assertEquals(initialSize + 3, categoryService.getAllCategories().size());
    }

    @Test
    void shouldAddCategoriesFromRecipeList() {
        categoryService.updateCategories(RecipeBookHelper.mockedRecipes());
        assertTrue(categoryService.getAllCategories().containsAll(
                List.of("Main Dish", "Chili", "Breakfast", "Desserts", "Pasta",
                        "Cakes", "Lunch", "Salads", "Vegetarian")
        ));
    }
}
