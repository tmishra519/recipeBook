package com.mendix.recipeBook.domain;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IngredientList {

    String title;

    @Valid
    List<Ingredient> ingredients;
}
