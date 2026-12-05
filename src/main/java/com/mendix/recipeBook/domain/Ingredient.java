package com.mendix.recipeBook.domain;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Ingredient {

    @NotBlank(message = "Ingredient name cannot be blank")
    String name;

    String unit;

    String quantity;
}
