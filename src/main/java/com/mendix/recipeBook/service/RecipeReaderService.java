package com.mendix.recipeBook.service;

import com.mendix.recipeBook.domain.Ingredient;
import com.mendix.recipeBook.domain.IngredientList;
import com.mendix.recipeBook.domain.Recipe;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service to read recipes from XML files and persist them in memory
 */
@Service
public class RecipeReaderService {

    private final List<String> recipeFilesList =
            Arrays.asList("30_Minute_Chili.xml",
                    "Amaretto_Cake.xml",
                    "Another_Zucchini_Dish.xml");
    private final List<Recipe> recipeList;

    @Value("${app.recipes.xml.path}")
    private String recipeFilesLocation;

    @Autowired
    public RecipeReaderService() {
        recipeList = new ArrayList<>();
    }

    /**
     * Initialize recipeList if empty, and return all recipes
     *
     * @return - List of all available recipes
     */
    public List<Recipe> getAllRecipes() {
        if (recipeList.isEmpty()) {
            loadRecipes();
        }
        return recipeList;
    }

    /**
     * Read XML files and parse them into recipe objects.
     * Note : Used chatgpt to get the names of the fields from XML and verify objects created
     * against the XML
     */
    private void loadRecipes() {

        for (String recipeFile : recipeFilesList) {

            try {
                InputStream inputStream =
                        new ClassPathResource(recipeFilesLocation + recipeFile).getInputStream();

                Document document = createDocument(inputStream);

                Recipe recipe = new Recipe();
                // Get recipe title
                recipe.setTitle(document.getElementsByTagName("title").item(0).getTextContent());

                recipe.setYield(document.getElementsByTagName("yield").item(0).getTextContent());

                recipe.setIngredientsList(parseIngredientsList(document));

                recipe.setDirections(parseStringList(document, "step"));

                recipe.setCategories(parseStringList(document, "cat"));

                recipeList.add(recipe);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
    }

    /**
     * Parse a list of Strings from an XML elements array
     *
     * @param document    - document to be parsed
     * @param elementName - name of the XML element
     * @return - List of strings parsed from each entry of the XML element in the document
     */
    private List<String> parseStringList(Document document, String elementName) {
        NodeList elementsListXML = document.getElementsByTagName(elementName);
        List<String> elementsList = new ArrayList<>();
        for (int i = 0; i < elementsListXML.getLength(); i++) {
            Element category = (Element) elementsListXML.item(i);
            elementsList.add(category
                    .getTextContent());
        }
        return elementsList;
    }

    /**
     * Parse list of ingredients for recipe. Ingredients can be in a list of "ing-div"s with a title
     * and a list of ingredients in each, or as just a list of ingredients
     *
     * @param document - document to parse
     * @return - List of IngredientLists. Populated directly with ing-div elements if they exist
     * Else, contains one element with no title and a list of ingredients
     */
    private List<IngredientList> parseIngredientsList(Document document) {
        List<IngredientList> recipeIngredientsList = new ArrayList<>();
        boolean hasMultipleIngredientLists = document.getElementsByTagName("ing-div")
                .getLength() > 0;
        NodeList ingredientsListXML = hasMultipleIngredientLists ?
                document.getElementsByTagName("ing-div") : document.getElementsByTagName("ing");
        if (hasMultipleIngredientLists) {

            for (int j = 0; j < ingredientsListXML.getLength(); j++) {
                IngredientList ingredientList = new IngredientList();
                Element ingDiv = (Element) ingredientsListXML.item(j);
                ingredientList.setTitle(ingDiv.getElementsByTagName("title").item(0) != null ?
                        ingDiv.getElementsByTagName("title").item(0).getTextContent() : "");
                // Get ingredients
                ingredientList.setIngredients(parseIngredients(ingDiv.getElementsByTagName("ing")));
                recipeIngredientsList.add(ingredientList);
            }
        } else {
            recipeIngredientsList.add(new IngredientList("", parseIngredients(ingredientsListXML)));
        }
        return recipeIngredientsList;
    }

    /**
     * Create a securely configured XML document.
     */
    private Document createDocument(InputStream inputStream)
            throws Exception {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl", true
        );
        factory.setFeature(
                "http://xml.org/sax/features/external-general-entities", false
        );
        factory.setFeature(
                "http://xml.org/sax/features/external-parameter-entities", false
        );

        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        Document document = factory.newDocumentBuilder().parse(inputStream);
        document.getDocumentElement().normalize();

        return document;
    }

    /**
     * Parse ingredients from a list of XML elements
     *
     * @param ingredients - List of XML elements
     * @return - List of ingredients
     */
    private List<Ingredient> parseIngredients(NodeList ingredients) {
        List<Ingredient> ingredientList = new ArrayList<>();
        for (int i = 0; i < ingredients.getLength(); i++) {

            Element ingredient = (Element) ingredients.item(i);

            String item = ingredient.getElementsByTagName("item").item(0).getTextContent();
            String qty = ingredient.getElementsByTagName("qty").item(0).getTextContent();
            String unit = ingredient.getElementsByTagName("unit").item(0).getTextContent();

            ingredientList.add(new Ingredient(item, unit, qty));
        }
        return ingredientList;
    }
}
