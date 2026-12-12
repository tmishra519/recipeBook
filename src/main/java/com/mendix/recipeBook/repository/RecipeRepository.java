package com.mendix.recipeBook.repository;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.exceptions.DuplicateRecipeNameException;
import com.mendix.recipeBook.service.RecipeReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Class to handle CRUD operations for Recipes
 */
@Repository
public class RecipeRepository {

    private final List<Recipe> recipeList;

    /**
     * Read recipes using the recipe reader service
     *
     * @param recipeReaderService - service to read XML files and load recipes
     */
    @Autowired
    public RecipeRepository(RecipeReaderService recipeReaderService) {
        recipeList = recipeReaderService.getAllRecipes();
    }


    /**
     * Get all recipes
     *
     * @return - Immutable list of all recipes
     */
    public List<Recipe> getAllRecipes() {
        return List.copyOf(this.recipeList);
    }


    /**
     * Check if recipe name is unique and save the recipe in an atomic operation
     *
     * @param recipe - Recipe to save
     * @return - Recipe that was saved
     * @throws DuplicateRecipeNameException - Exception thrown when a recipe is created with a duplicate name
     */
    public synchronized Recipe saveRecipe(Recipe recipe) throws DuplicateRecipeNameException {
        boolean hasUniqueName = getAllRecipes().stream().noneMatch(
                r -> r.getTitle().trim().equalsIgnoreCase(recipe.getTitle().trim()));
        if (!hasUniqueName) {
            throw new DuplicateRecipeNameException("This recipe already exists in the recipe book. " +
                    "Please provide a unique name");
        }

        this.recipeList.add(recipe);
        return this.recipeList.stream().filter(rec -> rec.getTitle().equalsIgnoreCase(recipe.getTitle()))
                .findFirst().orElseThrow();
    }
}
