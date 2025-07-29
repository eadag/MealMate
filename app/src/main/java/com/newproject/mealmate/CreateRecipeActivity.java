package com.newproject.mealmate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateRecipeActivity extends AppCompatActivity {
    // Declaring necessary variables
    EditText edtRecipeName, edtRecipeInstructions, edtIngredientQuantity, edtNewIngredientName;
    Button btnPickRecipeImage, btnAddIngredient, saveBtn;
    ImageView imageView;
    Spinner ingredientListSpinner, categoryListSpinner;
    String ADD_NEW_INGREDIENT_OPTION;
    ListView ingredientListView;
    DatabaseHelper DBHelper;
    Uri selectedImageUri;
    ActivityResultLauncher<Intent> imagePickerLauncher;
    long currentLoggedInUserId = -1;
    private List<IngredientForRecipe> addedIngredientsList;
    private ArrayAdapter<IngredientForRecipe> addedIngredientsAdapter;
    private Map<String, Long> ingredientNameToIdMap;
    private Map<Long, String> ingredientIdToNameMap;
    private Map<String, Long> categoryNameToIdMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_recipe);

        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE); // Getting access to SharedPreferences

        // Referencing the declared variables
        currentLoggedInUserId = sharedPref.getLong("loggedInUserId", -1); // Getting the userId stored in SharedPreferences and returning -1 if there is no userId
        edtRecipeName = findViewById(R.id.edtRecipeName);
        edtRecipeInstructions = findViewById(R.id.edtRecipeInstructions);
        imageView = findViewById(R.id.imageView);
        btnPickRecipeImage = findViewById(R.id.btnPickRecipeImage);
        ingredientListSpinner = findViewById(R.id.ingredientListSpinner);
        ADD_NEW_INGREDIENT_OPTION= "Add New Ingredient"; // Add new ingredient option for user to add a new ingredient if the ingredient they want to add is not in the ingredient spinner
        edtIngredientQuantity = findViewById(R.id.edtIngredientQuantity);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        edtNewIngredientName = findViewById(R.id.edtNewIngredientName);
        categoryListSpinner = findViewById(R.id.categoryListSpinner);
        ingredientListView = findViewById(R.id.ingredientListView);
        saveBtn = findViewById(R.id.saveBtn);
        addedIngredientsList = new ArrayList<>(); // List to hold added ingredients
        addedIngredientsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, addedIngredientsList); // Adapter to display the added ingredients in list view
        ingredientListView.setAdapter(addedIngredientsAdapter); // Setting the adapter for the list view to display the added ingredients
        DBHelper = new DatabaseHelper(this);

        loadIngredientsIntoSpinner(); // Displaying ingredients from database in ingredient list spinner using loadIngredientsIntoSpinner method
        loadCategoriesIntoSpinner(); // Displaying categories from database in category list spinner using loadCategoriesIntoSpinner method

        // Setting up imagePickerLauncher variable to display the image from photos app that the user selected in image view
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        imageView.setImageURI(selectedImageUri);
                    }
                }
        );
        // setOnClickListener on Pick Recipe Image button to open Photos app when clicked
        btnPickRecipeImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        // setOnItemSelectedListener on ingredientListSpinner to display and hide fields to add new ingredient according to selected option in the spinner
        ingredientListSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedOption = (String) parent.getItemAtPosition(position);
                // Showing fields to add new ingredient if user selected add new ingredient option
                if (ADD_NEW_INGREDIENT_OPTION.equals(selectedOption)) {
                    edtNewIngredientName.setVisibility(View.VISIBLE);
                    categoryListSpinner.setVisibility(View.VISIBLE);
                }
                // Hiding fields to add new ingredient if user selected other options
                else {
                    edtNewIngredientName.setVisibility(View.GONE);
                    categoryListSpinner.setVisibility(View.GONE);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Adding ingredient to list view for the current recipe and new ingredient to both list view to for the current recipe and database when Add Ingredient button is clicked using handleAddIngredient method
        btnAddIngredient.setOnClickListener(v -> handleAddIngredient());

        // Saving recipe to database using saveRecipe method
        saveBtn.setOnClickListener(v -> saveRecipe());
    }

    // Method to retrieve ingredients from database and display them in the ingredient list spinner
    private void loadIngredientsIntoSpinner() {
        SQLiteDatabase db = DBHelper.getReadableDatabase();
        // SQL query to retrieve ingredients from database and storing the results in cursor variable
        Cursor cursor = db.rawQuery("SELECT ingredient_id, ingredient_name FROM ingredientTB", null);
        List<String> ingredientNames = new ArrayList<>(); // Array list to hold ingredient names retrieved from database
        ingredientNameToIdMap = new HashMap<>(); // Mapping ingredient name to ingredient id
        ingredientIdToNameMap = new HashMap<>(); // Mapping ingredient id to ingredient name

        ingredientNames.add("Select an ingredient"); // Hint for ingredient list spinner

        if (cursor.moveToFirst()) {
            // Looping results in cursor variable and adding the ingredient names to the ingredient array list
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_INGREDIENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_INGREDIENT_NAME));
                ingredientNames.add(name);
                ingredientNameToIdMap.put(name, id);
                ingredientIdToNameMap.put(id, name);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ingredientNames.add(ADD_NEW_INGREDIENT_OPTION); // Adding "Add New Ingredient" option at the end of the ingredient list spinner

        // Using adapter to display ingredient array list in the ingredient list spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ingredientNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ingredientListSpinner.setAdapter(adapter);
    }

    // Method to retrieve categories from database and display them in the category list spinner
    private void loadCategoriesIntoSpinner() {
        SQLiteDatabase db = DBHelper.getReadableDatabase();
        // SQL query to retrieve categories from database and storing the results in cursor variable
        Cursor cursor = db.rawQuery("SELECT category_id, category_name FROM categoryTB", null);
        List<String> categoryNames = new ArrayList<>(); // Array list to hold category names retrieved from database
        categoryNameToIdMap = new HashMap<>(); // Mapping category name to category id

        categoryNames.add("Select category of ingredient"); // Hint for category list spinner

        if (cursor.moveToFirst()) {
            // Looping results in cursor to adding category names to category array list
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_NAME));
                categoryNames.add(name);
                categoryNameToIdMap.put(name, id);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        // Using adapter to display category array list in the category list spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoryListSpinner.setAdapter(adapter);
    }

    // Method to add ingredient to list view and new ingredient to both list view and database
    private void handleAddIngredient() {
        String selectedIngredientOption = (String) ingredientListSpinner.getSelectedItem(); // Getting the selected ingredient from ingredient list spinner

        // If the user has not selected any ingredient or the option is set to hint, displaying toast to alert user to select ingredient to add new ingredient
        if (selectedIngredientOption == null || selectedIngredientOption.equals("Select an ingredient")) {
            Toast.makeText(this, "Please select an ingredient or add new ingredient.", Toast.LENGTH_SHORT).show();
            return;
        }

        String quantity = edtIngredientQuantity.getText().toString().trim(); // Getting input quantity in quantity field
        // Displaying toast to alert user to enter quantity if the quantity field in empty
        if (quantity.isEmpty()) {
            Toast.makeText(this, "Please enter a quantity.", Toast.LENGTH_SHORT).show();
            return;
        }

        // If the user selected to add new ingredient, adding new ingredient to list view and database
        if (ADD_NEW_INGREDIENT_OPTION.equals(selectedIngredientOption)) {
            String newIngredientName = edtNewIngredientName.getText().toString().trim();
            String selectedCategoryName = (String) categoryListSpinner.getSelectedItem();

            // If fields to add new ingredient are empty, displaying toast to alert user to fill out the fields
            if (newIngredientName.isEmpty()) {
                Toast.makeText(this, "Please enter new ingredient name.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedCategoryName == null || selectedCategoryName.equals("Select category of ingredient")) {
                Toast.makeText(this, "Please select category of new ingredient.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Getting the category id using selected category name
            Long categoryId = categoryNameToIdMap.get(selectedCategoryName);
            if (categoryId == null) {
                Toast.makeText(this, "Category not found! Select another one.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Checking if new ingredient already exists in the database and alerting the user with toast if there is
            if (ingredientNameToIdMap.containsKey(newIngredientName)) {
                Toast.makeText(this, "'" + newIngredientName + "' already exists. Select it from the list instead.", Toast.LENGTH_LONG).show();
                int position = ((ArrayAdapter)ingredientListSpinner.getAdapter()).getPosition(newIngredientName);
                if (position != -1) {
                    ingredientListSpinner.setSelection(position);
                }
                return;
            }

            // Adding user input new ingredients into ingredients table
            SQLiteDatabase db = DBHelper.getWritableDatabase();
            long newIngredientId = DBHelper.addIngredient(db, newIngredientName, categoryId);
            db.close();

            // If statement to check success of adding new ingredient to database
            if (newIngredientId == -1) {
                Toast.makeText(this, "Failed to add new ingredient to database.", Toast.LENGTH_SHORT).show();
                return;
            } else {
                Toast.makeText(this, "New ingredient added to database.", Toast.LENGTH_SHORT).show();
            }

            // Adding the new ingredient to list view for the current recipe
            addedIngredientsList.add(new IngredientForRecipe(newIngredientId, newIngredientName, quantity));

            // Clearing fields and refreshing spinner after adding new ingredient
            edtNewIngredientName.setText("");
            edtIngredientQuantity.setText("");
            categoryListSpinner.setSelection(0);
            loadIngredientsIntoSpinner();
            ingredientListSpinner.setSelection(0);
        }
        // If the user selected an existing ingredient, adding the ingredient to list view for current recipe
        else {
            // Getting the ingredient id using selected ingredient name
            Long ingredientId = ingredientNameToIdMap.get(selectedIngredientOption);
            if (ingredientId == null) {
                Toast.makeText(this, "Ingredient not found! Select another one.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Adding selected ingredient to list view for the current recipe
            addedIngredientsList.add(new IngredientForRecipe(ingredientId, selectedIngredientOption, quantity));

            // Clearing field and refreshing spinner after adding ingredient
            edtIngredientQuantity.setText("");
            ingredientListSpinner.setSelection(0);
        }

        addedIngredientsAdapter.notifyDataSetChanged(); // Refreshing list view for current recipe
    }

    // Method to save recipe to database
//    private void saveRecipe() {
//        String recipeName = edtRecipeName.getText().toString().trim();
//        String instructions = edtRecipeInstructions.getText().toString().trim();
//
//        if (recipeName.isEmpty()) {
//            Toast.makeText(this, "Please enter a recipe name.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        if (instructions.isEmpty()) {
//            Toast.makeText(this, "Please enter recipe instructions.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        if (selectedImageUri == null) {
//            Toast.makeText(this, "Please pick a recipe image.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//        if (addedIngredientsList.isEmpty()) {
//            Toast.makeText(this, "Please add at least one ingredient.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // 1. Save the recipe itself
//        SQLiteDatabase db = DBHelper.getWritableDatabase();
//        long recipeId = DBHelper.addRecipe(db, currentLoggedInUserId, recipeName, instructions, selectedImageUri.toString());
//        db.close();
//
//        if (recipeId == -1) {
//            Toast.makeText(this, "Failed to save recipe.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // 2. Save the associated ingredients for this recipe
//        SQLiteDatabase ingredientDb = DBHelper.getWritableDatabase();
//        boolean ingredientsSaved = true;
//        for (IngredientForRecipe ingredient : addedIngredientsList) {
//            long result = DBHelper.addRecipeIngredients(ingredientDb, recipeId, ingredient.getId(), ingredient.getQuantity());
//            if (result == -1) {
//                ingredientsSaved = false;
//                Log.e("CreateRecipe", "Failed to add recipe ingredient: " + ingredient.getName());
//            }
//        }
//        ingredientDb.close();
//
//        if (ingredientsSaved) {
//            Toast.makeText(this, "Recipe saved successfully!", Toast.LENGTH_SHORT).show();
//            finish();
//        } else {
//            Toast.makeText(this, "Recipe saved, but some ingredients failed to link.", Toast.LENGTH_LONG).show();
//        }
//    }
    // Method to save recipe and its ingredients into database
    private void saveRecipe() {
        String recipeName = edtRecipeName.getText().toString().trim();
        String instructions = edtRecipeInstructions.getText().toString().trim();

        // Toasts to alert user to fill out the field if it is empty
        if (recipeName.isEmpty()) {
            Toast.makeText(this, "Please enter a recipe name.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (instructions.isEmpty()) {
            Toast.makeText(this, "Please enter recipe instructions.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please pick a recipe image.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (addedIngredientsList.isEmpty()) {
            Toast.makeText(this, "Please add at least one ingredient.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Using saveCompleteRecipe method defined in DatabaseHelper to save both recipe and its ingredients into database
        long recipeId = DBHelper.saveCompleteRecipe(currentLoggedInUserId, recipeName, instructions, selectedImageUri.toString(), addedIngredientsList);

        if (recipeId != -1) {
            Toast.makeText(this, "Recipe saved successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save recipe.", Toast.LENGTH_LONG).show();
        }
    }
}