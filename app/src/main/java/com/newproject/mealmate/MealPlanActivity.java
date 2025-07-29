package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MealPlanActivity extends AppCompatActivity {
    private RecyclerView mealPlanRecyclerView;
    private MealPlanRecipeAdapter mealPlanRecipeItemAdapter;
    private DatabaseHelper DBhelper;
    private long currentLoggedInUserId;
    private Button goToViewGroceryListButton;
    private List<RecipeItem> mealPlanRecipeList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_meal_plan);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        mealPlanRecyclerView = findViewById(R.id.mealPlanRecyclerView);
        goToViewGroceryListButton = findViewById(R.id.goToViewGroceryList);
        DBhelper = new DatabaseHelper(this);
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentLoggedInUserId = sharedPref.getLong("loggedInUserId", -1);
        mealPlanRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mealPlanRecipeList = new ArrayList<>();
        mealPlanRecipeItemAdapter = new MealPlanRecipeAdapter(this, mealPlanRecipeList, DBhelper, currentLoggedInUserId);
        mealPlanRecyclerView.setAdapter(mealPlanRecipeItemAdapter);

        // Starting a new activity to view grocery list
        goToViewGroceryListButton.setOnClickListener(v -> {
            Intent intent = new Intent(MealPlanActivity.this, GroceryListActivity.class);
            startActivity(intent);
        });

        //generateAndSaveGroceryList();
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Displaying recipes in user's meal plan in recyclerview
        loadMealPlanRecipes();
        // Automatically generating and updating grocery list according to recipes in user's meal plan
        //generateAndSaveGroceryList();
    }
    private void loadMealPlanRecipes() {
        List<RecipeItem> currentMealPlan = DBhelper.getMealPlanRecipes(currentLoggedInUserId);
        mealPlanRecipeList.clear();
        mealPlanRecipeList.addAll(currentMealPlan);
        mealPlanRecipeItemAdapter.notifyDataSetChanged();

        if (mealPlanRecipeList.isEmpty()) {
            Toast.makeText(this, "Your meal plan is empty!", Toast.LENGTH_LONG).show();
        }
    }
//    private void generateAndSaveGroceryList() {
//        // Clearing the old grocery list in the database for this user using clearGroceryList method
//        DBhelper.clearGroceryList(currentLoggedInUserId);
//
//        // Getting recipes in user's meal plan
//        List<RecipeItem> mealPlanRecipeSummaries = DBhelper.getMealPlanRecipes(currentLoggedInUserId);
//
//        // Container to combine ingredients and quantities
//        Map<Long, IngredientForGroceryList> consolidatedIngredientsMap = new HashMap<>();
//        Map<Long, String> ingredientsAndQuantities = new HashMap<>();
//        Map<Long, String> ingredientNames = new HashMap<>();
//        Map<Long, Long> ingredientCategoryIds = new HashMap<>();
//
//        // Going through each recipe in the meal plan to gather all their ingredients
//        for (int i = 0; i < mealPlanRecipeSummaries.size(); i++) {
//            RecipeItem currentRecipeSummary = mealPlanRecipeSummaries.get(i);
//            RecipeDetails fullRecipeDetails = DBhelper.getRecipeDetails(currentRecipeSummary.recipeId);
//
//            for (int j = 0; j < fullRecipeDetails.ingredients.size(); j++) {
//                IngredientForRecipe currentIngredient = fullRecipeDetails.ingredients.get(j);
//                long ingredientId = currentIngredient.getId();
//                String ingredientAmount = currentIngredient.getQuantity();
//                ingredientNames.put(ingredientId, currentIngredient.getName());
//
//                // Getting the category ID for the ingredient
//                if (!ingredientCategoryIds.containsKey(ingredientId)) {
//                    ingredientCategoryIds.put(ingredientId, DBhelper.getCategoryId(ingredientId));
//                }
//
//                // Checking if the ingredient has already been added to ingredientsAndQuantities
//                if (ingredientsAndQuantities.containsKey(ingredientId)) {
//                    // Adding the new amount to the existing amount if the ingredient already exists in ingredientsAndQuantities
//                    String existingCombinedAmount = ingredientsAndQuantities.get(ingredientId);
//                    ingredientsAndQuantities.put(ingredientId, existingCombinedAmount + ", " + ingredientAmount);
//                } else {
//                    // Adding the ingredient and its quantity to ingredientsAndQuantities if it does not exist
//                    ingredientsAndQuantities.put(ingredientId, ingredientAmount);
//                }
//            }
//
//            // Adding ingredients and quantities to grocery list in database
//            for (Map.Entry<Long, String> entry : ingredientsAndQuantities.entrySet()) {
//                long ingredientId = entry.getKey();
//                String totalCombinedQuantity = entry.getValue();
//                String ingredientNameToSave = ingredientNames.get(ingredientId);
//                long ingredientCategoryId = ingredientCategoryIds.get(ingredientId);
//                DBhelper.addGroceryIngredient(currentLoggedInUserId, ingredientId, ingredientNameToSave, totalCombinedQuantity, ingredientCategoryId, 0);
//            }
//
//            Toast.makeText(this, "Grocery list updated automatically!", Toast.LENGTH_SHORT).show();
//        }
//    }
    private void generateAndSaveGroceryList() {
        DBhelper.clearGroceryList(currentLoggedInUserId);
        List<RecipeItem> mealPlanRecipes = DBhelper.getMealPlanRecipes(currentLoggedInUserId);

        // Use ingredient ID as key to avoid duplicates
        Map<Long, IngredientForGroceryList> consolidatedIngredients = new HashMap<>();

        for (RecipeItem recipe : mealPlanRecipes) {
            RecipeDetails recipeDetails = DBhelper.getRecipeDetails(recipe.recipeId);

            for (IngredientForRecipe ingredient : recipeDetails.ingredients) {
                long ingredientId = ingredient.getId();

                if (consolidatedIngredients.containsKey(ingredientId)) {
                    // Update existing ingredient
                    IngredientForGroceryList existing = consolidatedIngredients.get(ingredientId);
                    existing.setQuantity(existing.getQuantity() + ", " + ingredient.getQuantity());
                } else {
                    // Add new ingredient
                    long categoryId = DBhelper.getCategoryId(ingredientId);
                    String categoryName = DBhelper.getCategoryName(categoryId);
                    consolidatedIngredients.put(ingredientId,
                            new IngredientForGroceryList(-1, currentLoggedInUserId,
                                    ingredientId,recipe.recipeId, ingredient.getName(),
                                    ingredient.getQuantity(), categoryId, categoryName, 0));
                }
            }
        }

        // Add all consolidated ingredients to database
        for (IngredientForGroceryList item : consolidatedIngredients.values()) {
            DBhelper.addGroceryIngredient(item);
        }
    }
}