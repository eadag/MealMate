package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewRecipeDetailsActivity extends AppCompatActivity {
    // Declaring necessary variables
    TextView tvRecipeName, recipeInstructions;
    ImageView recipeImage;
    ListView ingredientAndQuantityListView;
    Button btnAddToMealPlan, btnEditRecipe, btnDeleteRecipe;

    private RecipeItem selectedRecipe; // The recipe item object passed from previous activity
    private RecipeDetails recipeDetails; // Recipe details fetched from database
    private DatabaseHelper db;
    private long currentLoggedInUserId;
    private boolean isRecipeInMealPlan = false; // Variable to check if recipe is already in meal plan

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_recipe_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recipeDetails), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Referencing declared variables
        tvRecipeName = findViewById(R.id.tvRecipeName);
        recipeInstructions = findViewById(R.id.recipeInstructions);
        recipeImage = findViewById(R.id.recipeImage);
        ingredientAndQuantityListView = findViewById(R.id.ingredientAndQuantityListView);
        btnAddToMealPlan = findViewById(R.id.btnAddToMealPlan);
//        btnEditRecipe = findViewById(R.id.btnEditRecipe);
//        btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);
        db = new DatabaseHelper(this);
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE); // Getting access to SharedPreferences
        currentLoggedInUserId = sharedPref.getLong("loggedInUserId", -1); // Getting stored userId from SharedPreferences

        // Retrieving recipe item object passed from previous activity
        if (getIntent().hasExtra("selected_recipe")) {
            selectedRecipe = getIntent().getParcelableExtra("selected_recipe");
            if (selectedRecipe != null) {
                // Retrieving the full details of a recipe from the database using the recipeId
                recipeDetails = db.getRecipeDetails(selectedRecipe.recipeId);

                // Displaying recipe details in their respective fields in user interface
                displayRecipeDetails();

                // Checking if recipe is already in meal plan using checkMealPlanRecipe defined in DatabaseHelper
                isRecipeInMealPlan = db.checkMealPlanRecipe(currentLoggedInUserId, selectedRecipe.recipeId);
                // Adding recipe to meal plan when add to meal plan button is clicked
                btnAddToMealPlan.setOnClickListener(v -> {
                    // If statement to check if recipe already exists in meal plan and add the recipe to meal plan if it does not exist already
                    if (!isRecipeInMealPlan) {

                        boolean success = db.addRecipeToMealPlan(currentLoggedInUserId, selectedRecipe.recipeId);
                        if (success) {
                            generateAndSaveGroceryList();
                            isRecipeInMealPlan = true;
                            Toast.makeText(this, "Successfully added recipe to meal plan!", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            Toast.makeText(this, "Failed to add recipe to meal plan. Please try again!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Recipe already exists in meal plan.", Toast.LENGTH_SHORT).show();
                    }
                });

                // Displaying edit and delete buttons only for user created recipe and hiding them if the recipe is provided by Meal Mate
//                if (recipeDetails.userId == currentLoggedInUserId &&
//                        recipeDetails.userId != DatabaseHelper.DEFAULT_USER_ID) {
//                    btnEditRecipe.setVisibility(View.VISIBLE);
//                    btnDeleteRecipe.setVisibility(View.VISIBLE);
//                } else {
//                    btnEditRecipe.setVisibility(View.GONE);
//                    btnDeleteRecipe.setVisibility(View.GONE);
//                }

                // Starting new activity to edit recipe when edit recipe button is clicked
//                btnEditRecipe.setOnClickListener(view -> { startActivity(new Intent(this, EditRecipeActivity.class));});
                // Starting new activity delete recipe when delete recipe button is clicked
//                btnDeleteRecipe.setOnClickListener(v -> {db.deleteRecipe(currentLoggedInUserId, selectedRecipe.recipeId);});
            } else {
                Toast.makeText(this, "Recipe details not found.", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "No recipe selected.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    private void displayRecipeDetails() {
        // Setting recipe name and recipe instructions into their respective fields
        tvRecipeName.setText(recipeDetails.name);
        recipeInstructions.setText(recipeDetails.instructions);
        // Setting recipe image in image view
        if (recipeDetails.imagePath.startsWith("android.resource://")) {
            Glide.with(this)
                    .load(Uri.parse(recipeDetails.imagePath))
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(recipeImage);
        } else {
            Glide.with(this)
                    .load(Uri.parse(recipeDetails.imagePath))
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(recipeImage);
        }

        // Displaying ingredients and their quantities in list view
        List<String> recipeDetailsIngredientQuantityList = new ArrayList<>(); // Array list to hold ingredient and quantity from retrieved recipe details together
        // Looping to add ingredient and quantity from retrieved recipe details from database to array list
        for (IngredientForRecipe ingredient : recipeDetails.ingredients) {
            recipeDetailsIngredientQuantityList.add("- " + ingredient.getName() + " (" + ingredient.getQuantity() + ")");
        }
        // Adapter to display ingredient and quantity array list in list view
        ArrayAdapter<String> ingredientAndQuantityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                recipeDetailsIngredientQuantityList
        );
        ingredientAndQuantityListView.setAdapter(ingredientAndQuantityAdapter);

        // Method to adjust height of ingredient and quantity list view according to the number of list item
        ArrayAdapter listAdapter = (ArrayAdapter) ingredientAndQuantityListView.getAdapter();
        int totalHeight = 0;
        // Looping to get height of each item in the list and adding it to total height of list view
        for (int i = 0; i < listAdapter.getCount(); i++) {
            View listItem = listAdapter.getView(i, null, ingredientAndQuantityListView);
//            listItem.measure(
//                    View.MeasureSpec.makeMeasureSpec(ingredientAndQuantityListView.getWidth(), View.MeasureSpec.AT_MOST),
//                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
//            );
            listItem.measure(0, 0);
            totalHeight += listItem.getMeasuredHeight();
        }
        ViewGroup.LayoutParams params = ingredientAndQuantityListView.getLayoutParams();
        params.height = totalHeight + (ingredientAndQuantityListView.getDividerHeight() * (listAdapter.getCount() - 1));
        ingredientAndQuantityListView.setLayoutParams(params);
        ingredientAndQuantityListView.requestLayout();
    }

    private void generateAndSaveGroceryList() {
        db.clearGroceryList(currentLoggedInUserId);
        List<RecipeItem> mealPlanRecipes = db.getMealPlanRecipes(currentLoggedInUserId);

        // Use ingredient ID as key to avoid duplicates
        Map<Long, IngredientForGroceryList> consolidatedIngredients = new HashMap<>();

        for (RecipeItem recipe : mealPlanRecipes) {
            RecipeDetails recipeDetails = db.getRecipeDetails(recipe.recipeId);

            for (IngredientForRecipe ingredient : recipeDetails.ingredients) {
                long ingredientId = ingredient.getId();

                if (consolidatedIngredients.containsKey(ingredientId)) {
                    // Update existing ingredient
                    IngredientForGroceryList existing = consolidatedIngredients.get(ingredientId);
                    existing.setQuantity(existing.getQuantity() + ", " + ingredient.getQuantity());
                } else {
                    // Add new ingredient
                    long categoryId = db.getCategoryId(ingredientId);
                    String categoryName = db.getCategoryName(categoryId);
                    consolidatedIngredients.put(ingredientId,
                            new IngredientForGroceryList(-1, currentLoggedInUserId,
                                    ingredientId,recipe.recipeId, ingredient.getName(),
                                    ingredient.getQuantity(), categoryId, categoryName, 0));
                }
            }
        }

        // Add all consolidated ingredients to database
        for (IngredientForGroceryList item : consolidatedIngredients.values()) {
            db.addGroceryIngredient(item);
        }
    }
}