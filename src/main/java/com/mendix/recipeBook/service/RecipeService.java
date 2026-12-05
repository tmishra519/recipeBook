package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.exceptions.DuplicateRecipeNameException;
import com.mendix.recipeBook.repository.RecipeRepository;
import jakarta.annotation.PostConstruct;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;

    private final CategoryService categoryService;

    private final Validator validator;

    @Autowired
    public RecipeService(RecipeRepository recipeRepository, CategoryService categoryService) {
        this.recipeRepository = recipeRepository;
        this.categoryService = categoryService;
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @PostConstruct
    public void initialize() {
        categoryService.updateCategories(getAllRecipes());
    }

    public List<Recipe> getAllRecipes() {
        return recipeRepository.getAllRecipes();
    }

    public List<Recipe> getFilteredRecipes(List<String> categories, String search) {
        List<Recipe> results = getAllRecipes();
        if (categories != null && !categories.isEmpty()) {
            results = getRecipesFilteredByCategory(results, categories);
        }
        if (search != null && !search.trim().isEmpty()) {
            results = getRecipesFilteredByKeywords(results, search.toLowerCase());
        }
        return results;
    }

    public List<Recipe> getRecipesFilteredByCategory(List<Recipe> recipes,
                                                     List<String> categories) {
        return recipes.stream()
                .filter(recipe -> hasMatchingCategory(recipe, categories))
                .toList();
    }

    public List<Recipe> getRecipesFilteredByKeywords(List<Recipe> recipes, String search) {
        return recipes.stream()
                .filter(recipe -> recipe.getTitle().toLowerCase().contains(search)
                        || hasMatchingCategory(recipe, List.of(search))
                        || recipe.getDirections().stream().anyMatch(dir -> dir.toLowerCase().contains(search)))
                .toList();
    }

    private boolean hasMatchingCategory(Recipe recipe, List<String> categories) {
        return recipe.getCategories().stream()
                .anyMatch(recipeCategory -> categories.stream()
                        .anyMatch(c -> c.trim().equalsIgnoreCase(recipeCategory)));
    }

    public void addRecipe(Recipe recipe)
            throws ConstraintViolationException, DuplicateRecipeNameException {
        validateRecipe(recipe);
        recipeRepository.saveRecipe(recipe);
        categoryService.addCategories(recipe.getCategories());
    }

    public void validateRecipe(Recipe recipe) throws
            ConstraintViolationException, DuplicateRecipeNameException {
        Set<ConstraintViolation<Recipe>> violations =
                validator.validate(recipe);

        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        List<Recipe> existingRecipes = getAllRecipes();
        boolean hasUniqueName = existingRecipes.stream().noneMatch(
                r -> r.getTitle().equalsIgnoreCase(recipe.getTitle()));
        if (!hasUniqueName) {
            throw new DuplicateRecipeNameException("This recipe already exists in the recipe book. " +
                    "Please provide a unique name");
        }
    }

    public List<String> getAllCategories() {
        return categoryService.getAllCategories();
    }


}
