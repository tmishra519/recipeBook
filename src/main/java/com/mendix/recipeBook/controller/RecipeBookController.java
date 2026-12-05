package com.mendix.recipeBook.controller;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.exceptions.DuplicateRecipeNameException;
import com.mendix.recipeBook.service.RecipeService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recipes")
public class RecipeBookController {

    private final RecipeService recipeService;

    @Autowired
    public RecipeBookController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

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

    @PostMapping("/add")
    public ResponseEntity<String> addRecipe(@RequestBody Recipe recipe) throws Exception {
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

    @GetMapping("/categories/all")
    public ResponseEntity<List<String>> getAllCategories() {
        try {
            return ResponseEntity.ok().body(recipeService.getAllCategories());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }

}
