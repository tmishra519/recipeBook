package com.mendix.recipeBook.controller;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ResponseEntity<String> addRecipe(@Valid @RequestBody Recipe recipe) throws Exception {
        recipeService.addRecipe(recipe);
        return ResponseEntity.ok("Ok");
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
