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

/**
 * Service to handle business logic related to recipes
 */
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

    /**
     * Get all recipes
     *
     * @return - A list of recipes available in the application
     */
    public List<Recipe> getAllRecipes() {
        return recipeRepository.getAllRecipes();
    }

    /**
     * Filter recipes based on categories and search keywords
     *
     * @param categories - list of categories
     * @param search     - keyword to search across recipe title, categories and directions
     * @return - All available recipes filtered on the above criteria
     */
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

    /**
     * Filter recipes based on category
     *
     * @param recipes    - list of recipes to filter
     * @param categories - list of categories to filter on
     * @return - list of recipes where at least one category matches a category in the category search list
     */
    public List<Recipe> getRecipesFilteredByCategory(List<Recipe> recipes,
                                                     List<String> categories) {
        return recipes.stream()
                .filter(recipe -> hasMatchingCategory(recipe, categories))
                .toList();
    }

    /**
     * @param recipes - list of recipes to filter
     * @param search  - keyword to search on
     * @return - All recipes with the keyword in title, category or directions
     */
    public List<Recipe> getRecipesFilteredByKeywords(List<Recipe> recipes, String search) {
        return recipes.stream()
                .filter(recipe -> recipe.getTitle().toLowerCase().contains(search)
                        || hasMatchingCategory(recipe, List.of(search))
                        || recipe.getDirections().stream().anyMatch(dir -> dir.toLowerCase().contains(search)))
                .toList();
    }

    /**
     * Match a recipe's categories against a list of categories
     *
     * @param recipe     - recipe to match
     * @param categories - list of categories
     * @return - true if recipe contains atleast one category in the list of categories, false otherwise
     */
    private boolean hasMatchingCategory(Recipe recipe, List<String> categories) {
        return recipe.getCategories().stream()
                .anyMatch(recipeCategory -> categories.stream()
                        .anyMatch(c -> c.trim().equalsIgnoreCase(recipeCategory)));
    }

    /**
     * Validate and add a recipe to the available recipes
     *
     * @param recipe - Recipe to add
     * @throws ConstraintViolationException - Exception thrown when an invalid field in provided
     * @throws DuplicateRecipeNameException - Exception thrown when a recipe is created with a duplicate name
     */
    public Recipe addRecipe(Recipe recipe)
            throws ConstraintViolationException, DuplicateRecipeNameException {
        validateRecipe(recipe);
        Recipe savedRecipe = recipeRepository.saveRecipe(recipe);
        categoryService.addCategories(recipe.getCategories());
        return savedRecipe;
    }

    /**
     * Validate recipe against field constraints and with duplication checks
     *
     * @param recipe - Recipe to validate
     * @throws ConstraintViolationException - Exception thrown when an invalid field in provided
     * @throws DuplicateRecipeNameException - Exception thrown when a recipe is created with a duplicate name
     */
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

    /**
     * Method to get all categories
     *
     * @return - Distinct categories as a list
     */
    public List<String> getAllCategories() {
        return categoryService.getAllCategories();
    }


}
