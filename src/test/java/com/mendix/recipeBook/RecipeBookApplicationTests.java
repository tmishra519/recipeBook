package com.mendix.recipeBook;

import com.mendix.recipeBook.controller.RecipeBookController;
import com.mendix.recipeBook.domain.Recipe;
import com.mendix.recipeBook.exceptions.DuplicateRecipeNameException;
import com.mendix.recipeBook.service.RecipeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * NOTE: Generated using Chatgpt
 */
@WebMvcTest(RecipeBookController.class)
class RecipeBookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    private static final String BASE_URL = "/services/api/recipes";

    // --------------------------------------------------
    // GET ALL RECIPES
    // --------------------------------------------------

    @Test
    void shouldReturnRecipesWhenNoFiltersAreProvided() throws Exception {

        when(recipeService.getFilteredRecipes(null, null))
                .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(content().json("[]"));

        verify(recipeService).getFilteredRecipes(null, null);
    }


    // --------------------------------------------------
    // GET RECIPES WITH FILTERS
    // --------------------------------------------------

    @Test
    void shouldPassSearchAndCategoryFiltersToService() throws Exception {

        List<String> categories = List.of(
                "DESSERTS",
                "VEGETARIAN"
        );

        when(recipeService.getFilteredRecipes(categories, "chocolate"))
                .thenReturn(List.of());

        mockMvc.perform(get(BASE_URL)
                        .param("search", "chocolate")
                        .param("categories", "DESSERTS", "VEGETARIAN")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(recipeService).getFilteredRecipes(
                categories,
                "chocolate"
        );
    }


    // --------------------------------------------------
    // GET ALL CATEGORIES
    // --------------------------------------------------

    @Test
    void shouldReturnAllCategories() throws Exception {

        when(recipeService.getAllCategories())
                .thenReturn(List.of(
                        "DESSERTS",
                        "TROPICAL",
                        "VEGETARIAN"
                ));

        mockMvc.perform(get(BASE_URL + "/categories")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0]").value("DESSERTS"))
                .andExpect(jsonPath("$[1]").value("TROPICAL"))
                .andExpect(jsonPath("$[2]").value("VEGETARIAN"));

        verify(recipeService).getAllCategories();
    }


    // --------------------------------------------------
    // POST NEW RECIPE
    // --------------------------------------------------

    @Test
    void shouldCreateRecipeAndReturnCreatedRecipeInResponseBody()
            throws Exception {

        String recipeJson = """
                {
                  "title": "Mango Coconut Rice Pudding",
                  "yield": "4 servings",
                  "categories": ["DESSERTS", "TROPICAL"],
                  "ingredientsList": [],
                  "directions": [
                    "Cook the rice.",
                    "Add coconut milk and mango."
                  ]
                }
                """;

        Recipe savedRecipe = new Recipe();

        savedRecipe.setTitle("Mango Coconut Rice Pudding");
        savedRecipe.setYield("4 servings");
        savedRecipe.setCategories(List.of("DESSERTS", "TROPICAL"));
        savedRecipe.setIngredientsList(List.of());
        savedRecipe.setDirections(List.of(
                "Cook the rice.",
                "Add coconut milk and mango."
        ));

        when(recipeService.addRecipe(any(Recipe.class)))
                .thenReturn(savedRecipe);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(recipeJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title")
                        .value("Mango Coconut Rice Pudding"))
                .andExpect(jsonPath("$.yield")
                        .value("4 servings"))
                .andExpect(jsonPath("$.categories[0]")
                        .value("DESSERTS"))
                .andExpect(jsonPath("$.categories[1]")
                        .value("TROPICAL"));

        verify(recipeService).addRecipe(any(Recipe.class));
    }


    // --------------------------------------------------
    // POST DUPLICATE RECIPE
    // --------------------------------------------------

    @Test
    void shouldReturnConflictWhenRecipeNameAlreadyExists()
            throws Exception {

        String recipeJson = """
                {
                  "title": "Mango Coconut Rice Pudding",
                  "yield": "4 servings",
                  "categories": ["DESSERTS", "TROPICAL"],
                  "ingredientsList": [],
                  "directions": ["Cook the rice."]
                }
                """;

        doThrow(new DuplicateRecipeNameException(
                "This recipe already exists in the recipe book. " +
                        "Please provide a unique name"))
                .when(recipeService).addRecipe(any(Recipe.class));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(recipeJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }


    // --------------------------------------------------
    // POST UNSUPPORTED CONTENT TYPE
    // --------------------------------------------------

    @Test
    void shouldRejectPostRequestWithUnsupportedContentType()
            throws Exception {

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("not JSON"))
                .andExpect(status().isUnsupportedMediaType());
    }

}
