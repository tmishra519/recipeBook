package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Recipe;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
//@TestPropertySource(locations = "classpath:application.properties")
public class RecipeReaderServiceTest {

    @Autowired
    RecipeReaderService recipeReaderService;

    @Test
    void shouldLoadRecipes(){
        List<Recipe> recipeList = recipeReaderService.getAllRecipes();
        assertFalse(recipeList.isEmpty());
        assertEquals(3, recipeList.size());
        List<String> titles = recipeList.stream().map(Recipe::getTitle).toList();
        assertTrue(titles.containsAll
                (List.of("30 Minute Chili","Amaretto Cake","Another Zucchini Dish")));
    }

    @Test
    void shouldParseCategories(){
        Recipe chilliRecipe = getRecipeByName("30 Minute Chili");
        assertNotNull(chilliRecipe);
        assertTrue(chilliRecipe.getCategories().containsAll(List.of("Main dish","Chili")));
    }

    @Test
    void shouldParseIngredients(){
        Recipe cakeRecipe = getRecipeByName("Amaretto Cake");
        assertNotNull(cakeRecipe);
        assertEquals(2,cakeRecipe.getIngredientsList().size());
        assertEquals("GLAZE", cakeRecipe.getIngredientsList().get(1).getTitle());
    }

    private Recipe getRecipeByName(String name){
        return recipeReaderService.getAllRecipes().stream()
                .filter(r -> r.getTitle().equals(name))
                .findAny()
                .orElse(null);
    }
}
