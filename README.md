# RecipeBook

NOTE: Initial draft generated with ChatGPT then edited

A REST API for managing and searching recipes, built with Java 21 and
Spring Boot. The application exposes endpoints for retrieving recipes,
filtering them by keywords and categories, adding recipes, and retrieving
distinct categories.

## Technology stack

-   **Java:** 21
-   **Spring Boot:** 4.2.0
-   **Build:** Maven
-   **Web:** Spring Boot Web
-   **Validation:** Spring Boot Starter Validation
-   **API documentation:** Springdoc OpenAPI / Swagger UI
-   **Testing:** Spring Boot Starter Test (JUnit 5)
-   **Boilerplate reduction:** Lombok

## Prerequisites

-   JDK 21
-   Maven, or the Maven Wrapper included with the project
-   IntelliJ IDEA (optional)

## Getting started

### Build and test

On Windows:

``` powershell
.\mvnw.cmd clean test
```

On macOS or Linux:

``` bash
./mvnw clean test
```

Alternatively, if Maven is installed globally, run `mvn clean test`.

### Run the application

On Windows:

``` powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

``` bash
./mvnw spring-boot:run
```

The examples below assume the application runs on port `8080`. Adjust
the URLs if your configuration uses another port.

## API

Base path:

``` text
/services/api/recipes
```

### Get recipes

``` http
GET /services/api/recipes/all
```

Returns recipes with optional keyword and category filters.

  ------------------------------------------------------------------------
  Parameter                                 Required Description
  --------------------- ---------------------------- ---------------------
  `search`                                        No Keyword used to
                                                     filter recipes.

  `categories`                                    No One or more category
                                                     values used to filter
                                                     recipes.
  ------------------------------------------------------------------------

Example:

``` http
GET http://localhost:8080/services/api/recipes/all?search=almond
Accept: application/json
```

Example with multiple categories:

``` http
GET http://localhost:8080/services/api/recipes/all?categories=chili,cakes
Accept: application/json
```

### Add a recipe

``` http
POST /services/api/recipes/add
Content-Type: application/json
```

Adds a recipe. The request body must be JSON matching the `Recipe`
model.

Example:

``` http
POST http://localhost:8080/services/api/recipes/add
Content-Type: application/json
Accept: application/json

{
  "title": "Roasted Mediterranean Vegetable Couscous",
  "yield": "4 servings",
  "categories": ["VEGETABLES", "VEGETARIAN", "LUNCH"],
  "ingredientsList": [
    {
      "title": "Roasted Vegetables",
      "ingredients": [
        {"name": "Zucchini", "unit": "piece", "quantity": "1"},
        {"name": "Red bell pepper", "unit": "piece", "quantity": "1"}
      ]
    }
  ],
  "directions": [
    "Preheat the oven to 200°C.",
    "Chop the vegetables.",
    "Roast until tender.",
    "Serve warm."
  ]
}
```

Current controller responses:

  -----------------------------------------------------------------------
  Status                              Meaning
  ----------------------------------- -----------------------------------
  `201 Created`                       Recipe was added successfully.

  `400 Bad Request`                   Recipe validation failed or the
                                      recipe name is a duplicate.
  -----------------------------------------------------------------------

The current controller returns validation messages for
`ConstraintViolationException` and the message from
`DuplicateRecipeNameException`. Duplicate names currently return
`400 Bad Request` in this implementation.

### Get all categories

``` http
GET /services/api/recipes/categories/all
```

Returns the distinct categories associated with the recipes currently
loaded in the application.

Example:

``` http
GET http://localhost:8080/services/api/recipes/categories/all
Accept: application/json
```

## Swagger / OpenAPI

The project includes Springdoc OpenAPI UI.

When the application is running, open:

-   Swagger UI: `http://localhost:8080/swagger-ui/index.html`
-   OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Swagger UI provides an interactive view of the API and allows you to
execute requests from the browser.

## Testing requests in IntelliJ IDEA

IntelliJ IDEA's HTTP Client supports `.http` request files.

1.  Create a file with the `.http` extension, such as `requests.http`.
2.  Add the HTTP method and URL, headers, a blank line, and (for POST)
    the JSON body.
3.  Click the green run icon beside a request.

Example:

``` http
### Get all recipes
GET http://localhost:8080/services/api/recipes/all
Accept: application/json

### Get categories
GET http://localhost:8080/services/api/recipes/categories/all
Accept: application/json

### Add a recipe
POST http://localhost:8080/services/api/recipes/add
Content-Type: application/json
Accept: application/json

{
  "title": "Example Vegetable Couscous",
  "yield": "4 servings",
  "categories": ["VEGETABLES", "LUNCH"],
  "ingredientsList": [
    {
      "title": "Main ingredients",
      "ingredients": [
        {"name": "Couscous", "unit": "gram", "quantity": "250"}
      ]
    }
  ],
  "directions": [
    "Prepare the couscous.",
    "Serve warm."
  ]
}
```

## Dependencies

The Maven project currently includes:

-   `spring-boot-starter`
-   `spring-boot-starter-web`
-   `spring-boot-starter-validation`
-   `lombok`
-   `springdoc-openapi-starter-webmvc-ui` (`3.2.1`)
-   `spring-boot-starter-test` (test scope)

The Spring Boot parent version is `4.2.0`, and the project targets Java
21.

## Notes

-   Recipe request bodies use the `Recipe` model fields: `title`,
    `yield`, `categories`, `ingredientsList`, and `directions`.
-   Ingredient quantities are strings in the examples, allowing values
    such as fractions and decimal quantities.
-   Endpoint paths and response behavior described here are based on the
    supplied `RecipeBookController` implementation.
