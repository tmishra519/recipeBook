package com.mendix.recipeBook.repository;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.service.RecipeReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecipeRepository {

    private final List<Recipe> recipeList;

    @Autowired
    public RecipeRepository(RecipeReaderService recipeReaderService) {
        recipeList = recipeReaderService.getAllRecipes();
    }

    public List<Recipe> getAllRecipes () {
        return this.recipeList;
    }

    public void saveRecipe(Recipe recipe){
        this.recipeList.add(recipe);
    }
}
