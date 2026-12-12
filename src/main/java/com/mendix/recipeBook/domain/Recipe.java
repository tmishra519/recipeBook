package com.mendix.recipeBook.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

@Data
public class Recipe {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Yield should not be blank")
    private String yield;

    @NotEmpty(message = "At least one category is required")
    private List<@NotBlank(message = "Category cannot be blank") String> categories;

    @NotEmpty(message = "At least one ingredient is required")
    @Valid
    private List<@NotNull @Valid IngredientList> ingredientsList;

    @NotEmpty(message = "At least one step is required")
    private List<String> directions;

    //Time defaults to "Unknown"
    private String totalTime = "Unknown";

}
