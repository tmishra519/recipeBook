package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Recipe;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class RecipeServiceTest {

    @Autowired
    RecipeService recipeService;

    @Test
    void shouldFilterByCategory() {
        List<Recipe> mockedRecipes = RecipeServiceHelper.mockedRecipes();
        assertEquals(2, recipeService.getRecipesFilteredByCategory(mockedRecipes,
                List.of("Main Dish")).size());
        //Case-insensitive
        assertEquals(2, recipeService.getRecipesFilteredByCategory(mockedRecipes,
                List.of("main dish")).size());
        assertEquals(0, recipeService.getRecipesFilteredByCategory(mockedRecipes,
                List.of("Seafood")).size());

    }

    @Test
    void shouldFilterByKeywords() {
        List<Recipe> mockedRecipes = RecipeServiceHelper.mockedRecipes();
        assertEquals(2, recipeService.getRecipesFilteredByKeywords(mockedRecipes,
                "Main Dish").size());
        //Case-insensitive
        assertEquals(2, recipeService.getRecipesFilteredByKeywords(mockedRecipes,
                "main dish").size());
        assertEquals(0, recipeService.getRecipesFilteredByKeywords(mockedRecipes,
                "Seafood").size());

        //Directions
        assertEquals(4, recipeService.getRecipesFilteredByKeywords(mockedRecipes,
                "add").size());

        assertEquals(0, recipeService.getRecipesFilteredByKeywords(mockedRecipes,
                "multiplication").size());

        //Title
        assertEquals(1, recipeService.getRecipesFilteredByKeywords(mockedRecipes,
                "greek").size());
    }

    @Test
    void shouldThrowExceptionOnBlankTitleWhenAddingRecipe() {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().getFirst();
        recipe.setTitle("  ");
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnBlankYieldWhenAddingRecipe() {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().getFirst();
        recipe.setYield("  ");
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnEmptyCategoriesWhenAddingRecipe() {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().getFirst();
        recipe.setCategories(new ArrayList<>());
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnEmptyIngredientsWhenAddingRecipe() {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().getFirst();
        recipe.setIngredientsList(new ArrayList<>());
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnEmptyDirectionsWhenAddingRecipe() {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().getFirst();
        recipe.setDirections(new ArrayList<>());
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));

    }

    @Test
    void shouldPostValidRecipe() throws Exception {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().get(3);
        int initialSize = recipeService.getAllRecipes().size();
        recipeService.addRecipe(recipe);
        assertEquals(initialSize + 1, recipeService.getAllRecipes().size());
    }

    @Test
    void shouldThrowExceptionOnDuplicateName() {
        Recipe recipe = RecipeServiceHelper.mockedRecipes().get(1);
        assertDoesNotThrow(() -> recipeService.addRecipe(recipe));
        assertThrows(Exception.class, () -> recipeService.addRecipe(recipe));
    }
}
