package com.mendix.recipeBook.repository;

import com.mendix.recipeBook.domain.Recipe;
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

    @Autowired
    public RecipeRepository(RecipeReaderService recipeReaderService) {
        recipeList = recipeReaderService.getAllRecipes();
    }

    public List<Recipe> getAllRecipes() {
        return this.recipeList;
    }

    public Recipe saveRecipe(Recipe recipe) {
        this.recipeList.add(recipe);
        return this.recipeList.stream().filter(rec -> rec.getTitle().equalsIgnoreCase(recipe.getTitle()))
                .findFirst().orElseThrow();
    }
}
