package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Ingredient;
import com.mendix.recipeBook.domain.IngredientList;
import com.mendix.recipeBook.domain.Recipe;

import java.util.List;
import java.util.UUID;

/**
 * Class with helper methods to test the recipe book accplication
 */
public class RecipeBookHelper {

    /**
     * Method to mock recipe data
     * Note: Generated using ChatGPT
     * @return - List of 5 recipe objects
     */
    public static List<Recipe> mockedRecipes() {
        Recipe chili = new Recipe();
        chili.setTitle("60 Minute Chili");
        chili.setYield("6 servings");
        chili.setCategories(List.of("Main dish", "Chili"));
        chili.setIngredientsList(List.of(
                new IngredientList("Chili", List.of(
                        new Ingredient("Ground beef", "pound", "1"),
                        new Ingredient("Kidney beans", "can", "2"),
                        new Ingredient("Tomato sauce", "can", "1"),
                        new Ingredient("Chili powder", "tablespoon", "2")
                ))
        ));
        chili.setDirections(List.of(
                "Brown the ground beef in a large pot.",
                "Add beans, tomato sauce and chili powder.",
                "Simmer for 20 minutes.",
                "Serve hot."
        ));

        Recipe pancakes = new Recipe();
        pancakes.setTitle("Classic Pancakes");
        pancakes.setYield("4 servings");
        pancakes.setCategories(List.of("Breakfast", "Desserts"));
        pancakes.setIngredientsList(List.of(
                new IngredientList("Pancakes", List.of(
                        new Ingredient("Flour", "cup", "1.5"),
                        new Ingredient("Milk", "cup", "1.25"),
                        new Ingredient("Egg", "piece", "1"),
                        new Ingredient("Baking powder", "teaspoon", "3"),
                        new Ingredient("Sugar", "tablespoon", "1")
                ))
        ));
        pancakes.setDirections(List.of(
                "Mix the dry ingredients.",
                "Whisk together milk and egg.",
                "Combine wet and dry ingredients.",
                "Cook pancakes on a greased pan until golden brown."
        ));

        Recipe pasta = new Recipe();
        pasta.setTitle("Creamy Garlic Pasta");
        pasta.setYield("4 servings");
        pasta.setCategories(List.of("Main dish", "Pasta"));
        pasta.setIngredientsList(List.of(
                new IngredientList("Pasta", List.of(
                        new Ingredient("Pasta", "gram", "400"),
                        new Ingredient("Garlic", "clove", "4"),
                        new Ingredient("Cream", "ml", "200"),
                        new Ingredient("Parmesan", "gram", "100")
                ))
        ));
        pasta.setDirections(List.of(
                "Cook pasta according to package instructions.",
                "Sauté minced garlic in a pan.",
                "Add cream and Parmesan.",
                "Mix in the cooked pasta and serve."
        ));

        Recipe cake = new Recipe();
        cake.setTitle("Chocolate Cake");
        cake.setYield("8 servings");
        cake.setCategories(List.of("Desserts", "Cakes"));
        cake.setIngredientsList(List.of(
                new IngredientList("Cake", List.of(
                        new Ingredient("Flour", "gram", "200"),
                        new Ingredient("Sugar", "gram", "200"),
                        new Ingredient("Cocoa powder", "gram", "50"),
                        new Ingredient("Eggs", "piece", "2"),
                        new Ingredient("Butter", "gram", "150")
                )),
                new IngredientList("Frosting", List.of(
                        new Ingredient("Dark chocolate", "gram", "100"),
                        new Ingredient("Cream", "ml", "100")
                ))
        ));
        cake.setDirections(List.of(
                "Preheat oven to 180°C.",
                "Mix flour, sugar and cocoa powder.",
                "Add eggs and melted butter.",
                "Bake for 30 minutes.",
                "Prepare frosting and spread over the cooled cake."
        ));

        Recipe salad = new Recipe();
        salad.setTitle("Greek Salad");
        salad.setYield("2 servings");
        salad.setCategories(List.of("Lunch", "Salads", "Vegetarian"));
        salad.setIngredientsList(List.of(
                new IngredientList("Salad", List.of(
                        new Ingredient("Tomatoes", "piece", "2"),
                        new Ingredient("Cucumber", "piece", "1"),
                        new Ingredient("Red onion", "piece", "0.5"),
                        new Ingredient("Feta cheese", "gram", "100"),
                        new Ingredient("Olives", "gram", "50")
                ))
        ));
        salad.setDirections(List.of(
                "Chop the tomatoes and cucumber.",
                "Slice the red onion.",
                "Combine vegetables and olives.",
                "Add crumbled feta cheese and serve."
        ));

        return List.of(chili, pancakes, pasta, cake, salad);
    }

    /**
     * Create a valid recipe
     * @return - Mock valid recipe
     */
    public static Recipe validRecipe() {
        Recipe recipe = new Recipe();

        recipe.setTitle("Recipe test " + UUID.randomUUID());
        recipe.setYield("4 servings");
        recipe.setCategories(List.of("Dinner"));

        recipe.setIngredientsList(List.of(
                new IngredientList("Main", List.of(
                        new Ingredient("Kidney beans", "can", "1")
                ))
        ));

        recipe.setDirections(List.of(
                "Prepare ingredients",
                "Cook and serve"
        ));

        return recipe;
    }
}
