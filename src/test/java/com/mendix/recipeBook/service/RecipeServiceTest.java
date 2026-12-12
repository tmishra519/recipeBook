package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.exceptions.DuplicateRecipeNameException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.mendix.recipeBook.service.RecipeBookHelper.validRecipe;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Note : Some tests are generated using ChatGPT
 */
@SpringBootTest
public class RecipeServiceTest {

    @Autowired
    RecipeService recipeService;

    @Test
    void shouldFilterByCategory() {
        List<Recipe> mockedRecipes = RecipeBookHelper.mockedRecipes();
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
        List<Recipe> mockedRecipes = RecipeBookHelper.mockedRecipes();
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
        Recipe recipe = RecipeBookHelper.mockedRecipes().getFirst();
        recipe.setTitle("  ");
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnBlankYieldWhenAddingRecipe() {
        Recipe recipe = RecipeBookHelper.mockedRecipes().getFirst();
        recipe.setYield("  ");
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnEmptyCategoriesWhenAddingRecipe() {
        Recipe recipe = RecipeBookHelper.mockedRecipes().getFirst();
        recipe.setCategories(new ArrayList<>());
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnEmptyIngredientsWhenAddingRecipe() {
        Recipe recipe = RecipeBookHelper.mockedRecipes().getFirst();
        recipe.setIngredientsList(new ArrayList<>());
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldThrowExceptionOnEmptyDirectionsWhenAddingRecipe() {
        Recipe recipe = RecipeBookHelper.mockedRecipes().getFirst();
        recipe.setDirections(new ArrayList<>());
        assertThrows(ConstraintViolationException.class, () -> recipeService.addRecipe(recipe));

    }

    @Test
    void shouldPostValidRecipe() throws Exception {
        Recipe recipe = RecipeBookHelper.mockedRecipes().get(3);
        int initialSize = recipeService.getAllRecipes().size();
        recipeService.addRecipe(recipe);
        assertEquals(initialSize + 1, recipeService.getAllRecipes().size());
    }

    @Test
    void shouldThrowExceptionOnDuplicateName() {
        Recipe recipe = RecipeBookHelper.mockedRecipes().get(1);
        assertDoesNotThrow(() -> recipeService.addRecipe(recipe));
        assertThrows(Exception.class, () -> recipeService.addRecipe(recipe));
    }

    // 1. Reject blank category values
    @Test
    void shouldRejectBlankCategoryValue() {
        Recipe recipe = validRecipe();
        recipe.setCategories(List.of("Dinner", " "));

        assertThrows(ConstraintViolationException.class,
                () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldRejectBlankIngredientName() {
        Recipe recipe = validRecipe();

        recipe.getIngredientsList()
                .getFirst()
                .getIngredients()
                .getFirst()
                .setName(" ");

        assertThrows(ConstraintViolationException.class,
                () -> recipeService.addRecipe(recipe));
    }

    @Test
    void shouldRejectNullRecipe() {
        assertThrows(IllegalArgumentException.class,
                () -> recipeService.addRecipe(null));
    }

    @Test
    void shouldSearchByIngredientName() {
        List<Recipe> recipes = RecipeBookHelper.mockedRecipes();

        List<Recipe> results =
                recipeService.getRecipesFilteredByKeywords(
                        recipes, "Kidney beans");

        assertEquals(1, results.size());
        assertEquals("60 Minute Chili",
                results.getFirst().getTitle());
    }

    @Test
    void shouldDefaultTotalTimeToUnknown() {
        Recipe recipe = new Recipe();

        assertEquals("Unknown", recipe.getTotalTime());
    }

    @Test
    void shouldAllowCustomTotalTime() {
        Recipe recipe = new Recipe();
        recipe.setTotalTime("45 minutes");

        assertEquals("45 minutes", recipe.getTotalTime());
    }

    @Test
    void shouldRejectDuplicateNameIgnoringCaseAndWhitespace()
            throws Exception {

        String uniqueTitle = "Recipe test " + UUID.randomUUID();

        Recipe first = validRecipe();
        first.setTitle(uniqueTitle);

        recipeService.addRecipe(first);

        Recipe duplicate = validRecipe();
        duplicate.setTitle("  " + uniqueTitle.toUpperCase() + "  ");

        assertThrows(DuplicateRecipeNameException.class,
                () -> recipeService.addRecipe(duplicate));
    }
}
