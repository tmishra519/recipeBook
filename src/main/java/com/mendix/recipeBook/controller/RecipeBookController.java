package com.mendix.recipeBook.controller;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.exceptions.DuplicateRecipeNameException;
import com.mendix.recipeBook.service.RecipeService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing the recipe book application APIs
 */
@RestController
@RequestMapping("services/api/recipes")
public class RecipeBookController {

    private final RecipeService recipeService;

    @Autowired
    public RecipeBookController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    /**
     * Get recipes with support for filtering
     *
     * @param search     - keywords for search (nullable)
     * @param categories - keywords for searching across categories (nullable)
     * @return List of all recipes which match the keyword and category filters
     */
    @GetMapping("/all")
    public ResponseEntity<List<Recipe>> getRecipes(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> categories) {
        try {
            return ResponseEntity.ok().body(recipeService.getFilteredRecipes(categories, search));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }

    /**
     * Valdate and add a recipe to the in memory list
     *
     * @param recipe - new recipe to be added
     * @return - Ok() if created, otherwise error message
     */
    @PostMapping("/add")
    public ResponseEntity<String> addRecipe(@RequestBody Recipe recipe) {
        try {
            recipeService.addRecipe(recipe);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (ConstraintViolationException ex) {
            return ResponseEntity.badRequest()
                    .body(ex.getConstraintViolations()
                            .stream()
                            .map(ConstraintViolation::getMessage)
                            .toList().toString());
        } catch (DuplicateRecipeNameException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    /**
     * Fetch all categories based on the recipes currently loaded in the system
     */
    @GetMapping("/categories/all")
    public ResponseEntity<List<String>> getAllCategories() {
        try {
            return ResponseEntity.ok().body(recipeService.getAllCategories());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }

}
