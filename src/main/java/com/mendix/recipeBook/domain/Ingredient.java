package com.mendix.recipeBook.domain;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ingredient {

    @NotBlank(message = "Ingredient name cannot be blank")
    String name;

    String unit;

    String quantity;
}
