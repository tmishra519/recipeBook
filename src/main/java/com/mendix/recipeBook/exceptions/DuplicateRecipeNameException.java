package com.mendix.recipeBook.exceptions;

/**
 * Custom Exception thrown when a new recipe is added with the same name as an existing recipe
 */
public class DuplicateRecipeNameException extends Exception {

    public DuplicateRecipeNameException(String message) {
        super(message);
    }
}
