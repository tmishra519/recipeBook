Note: Generated using ChatGPT then edited

# Recipe Book API

A Java 21 / Spring Boot REST API for retrieving, searching, filtering and adding recipes. Recipe data is held in memory
and the initial recipes are loaded from XML files on application startup.

This repository contains the **Java backend** for the Mendix Developer Assignment. The Mendix application (Stories 4 and
5: recipe overview and recipe details) is maintained in a separate repository.

## Assignment scope

The backend implements these user stories:

- **Story 1 – Retrieve recipes:** Return all recipes, filter by category, and search relevant recipe fields.
- **Story 2 – Retrieve categories:** Return the distinct categories available in the loaded recipes.
- **Story 3 – Add recipes:** Validate new recipes and prevent duplicate recipe names.

The separate Mendix application consumes this API to implement the recipe overview, category navigation and recipe
details.

## Technology

- Java 21
- Spring Boot 4.2.0
- Maven (Maven Wrapper included)
- Spring Web
- Jakarta Bean Validation / Spring Boot Validation
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and Spring Boot Test
- Lombok

## Prerequisites

- JDK 21
- No separate Maven installation is required; use the included Maven Wrapper.

Check the Java version:

```bash
java -version
```

## Build and run

### Run the test suite

macOS / Linux:

```bash
./mvnw clean test
```

Windows (PowerShell):

```powershell
.\mvnw.cmd clean test
```

### Start the application

macOS / Linux:

```bash
./mvnw spring-boot:run
```

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at:

http://localhost:8080

### Build an executable JAR

```bash
./mvnw clean package
```

Run the generated JAR:

```bash
java -jar target/recipeBook-0.0.1-SNAPSHOT.jar
```

## Initial recipe data and storage

The initial recipe XML files are stored under:

```text
src/main/resources/recipes/
```

The application loads these resources into an in-memory recipe collection when it starts.

Categories are derived from the loaded recipes and updated when a new recipe is added.

**Important:** This assignment uses in-memory storage, not a database.

Recipes added through the API are available while that application process is running. They are lost when the
application stops or restarts; the original XML recipes are loaded again on startup.

## REST API

Base URL:

```text
http://localhost:8080/services/api/recipes
```

All successful responses use JSON.

### 1. Retrieve recipes

```http
GET /services/api/recipes
```

Without query parameters, returns all recipes.

Optional query parameters:

| Parameter    | Description                                                                                                            | Example                           |
|--------------|------------------------------------------------------------------------------------------------------------------------|-----------------------------------|
| `categories` | One or more categories to filter by. Multiple values can be supplied as comma-separated values or repeated parameters. | `?categories=Desserts,Vegetarian` |
| `search`     | Search text matched against relevant recipe fields.                                                                    | `?search=zucchini`                |

The category and search filters can be combined. A recipe must match the category filter and the search filter to be
returned.

Search covers:

- Recipe title
- Categories
- Directions
- Ingredient names

Examples:

```bash
curl "http://localhost:8080/services/api/recipes"
```

```bash
curl "http://localhost:8080/services/api/recipes?categories=Desserts"
```

```bash
curl "http://localhost:8080/services/api/recipes?search=zucchini"
```

```bash
curl "http://localhost:8080/services/api/recipes?categories=Vegetarian,Desserts&search=almond"
```

### 2. Retrieve categories

```http
GET /services/api/recipes/categories
```

Returns the distinct categories associated with the recipes currently in memory.

Examples:

```bash
curl "http://localhost:8080/services/api/recipes/categories"
```

### 3. Add a recipe

```http
POST /services/api/recipes
Content-Type: application/json
```

Example request body:

```json
{
  "title": "Roasted Mediterranean Vegetable Couscous",
  "yield": "4 servings",
  "totalTime": "30 minutes",
  "categories": [
    "VEGETABLES",
    "VEGETARIAN",
    "LUNCH"
  ],
  "ingredientsList": [
    {
      "title": "Roasted Vegetables",
      "ingredients": [
        {
          "name": "Zucchini",
          "unit": "piece",
          "quantity": "1"
        },
        {
          "name": "Red bell pepper",
          "unit": "piece",
          "quantity": "1"
        }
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

### Total preparation/cooking time

The `totalTime` field is optional.

If it is omitted, the recipe model defaults it to:

```json
{
  "totalTime": "Unknown"
}
```

A supplied value can be a readable duration, for example:

- `30 minutes`
- `45 minutes`
- `1 hour 15 minutes`

This allows recipes without known preparation or cooking times to be displayed without inventing values.

### Validation rules

The API validates incoming recipe data:

- Recipe title must not be blank.
- Yield must not be blank.
- At least one category must be supplied.
- Category values must not be blank.
- At least one ingredient group must be supplied.
- Ingredient groups must contain ingredients.
- Ingredient names must not be blank.
- At least one direction/step must be supplied.
- Direction values must not be blank.
- Recipe names must be unique, ignoring case and surrounding whitespace.

Example request:

```bash
curl -X POST "http://localhost:8080/services/api/recipes" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "title": "Roasted Mediterranean Vegetable Couscous",
    "yield": "4 servings",
    "totalTime": "30 minutes",
    "categories": ["VEGETABLES", "LUNCH"],
    "ingredientsList": [
      {
        "title": "Main ingredients",
        "ingredients": [
          {
            "name": "Couscous",
            "unit": "gram",
            "quantity": "250"
          }
        ]
      }
    ],
    "directions": [
      "Prepare the couscous.",
      "Serve warm."
    ]
  }'
```

## HTTP status codes

| Status                       | Meaning                                              |
|------------------------------|------------------------------------------------------|
| `200 OK`                     | Recipes or categories were retrieved successfully.   |
| `201 Created`                | Recipe was created successfully.                     |
| `400 Bad Request`            | Request body is invalid or recipe validation failed. |
| `409 Conflict`               | A recipe with the same name already exists.          |
| `415 Unsupported Media Type` | The request content type is not supported.           |
| `500 Internal Server Error`  | An unexpected server-side error occurred.            |

Error responses use the `ApiError` response structure, containing the timestamp, HTTP status, error, message, details
and request path.

## API documentation

When the application is running:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Tests

Run all automated backend tests with:

```bash
./mvnw clean test
```

The backend tests cover:

- Recipe retrieval and filtering
- Category handling
- XML parsing and loading
- Recipe creation
- Duplicate-name handling
- Input validation
- Nested ingredient validation
- Search functionality
- Controller HTTP behaviour

Backend unit tests cover Stories 1–3. The assignment does not require automated tests for the Mendix portion.

## Design decisions

### In-memory storage

In-memory storage was selected because the assignment explicitly requires recipes to be stored in memory.

### XML initialisation

The supplied XML files provide the initial recipe dataset. The application loads them during startup.

### Layered architecture

The application separates responsibilities:

- Controllers handle HTTP requests and responses.
- Services contain application and business logic.
- Repositories manage in-memory collections.

### Validation

Jakarta Bean Validation is used to validate recipe input, including nested ingredient structures.

### Duplicate handling

Duplicate recipe names are treated as a conflict and return HTTP `409 Conflict`.

### No database

Persistence beyond the lifetime of the running application is intentionally outside this assignment's backend scope.

## Repository structure

```text
src/
  main/
    java/com/mendix/recipeBook/
      controller/     REST controllers
      domain/         Recipe and ingredient models
      dto/            API response models
      exceptions/     Custom exceptions and global error handling
      repository/     In-memory repositories
      service/        Business logic and XML loading
    resources/
      recipes/        Initial recipe XML files
  test/
    java/             Backend unit and web-layer tests
```

## Assignment deliverables

This repository contains the Java REST backend.

The Mendix application is maintained separately and consumes the endpoints documented above.

For a complete assignment handover, provide access to both repositories and include the Mendix project invitation/access
details requested in the assignment.