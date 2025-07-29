package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class HomeScreenActivity extends AppCompatActivity {
    private RecyclerView recipeCardRecyclerView;
    private RecipeCardAdapter recipeCardAdapter;
    private DatabaseHelper dbHelper;
    private long currentLoggedInUserId = -1;
    private FloatingActionButton goToCreateRecipe;
    private Button goToViewMealPlan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homeScreen), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper = new DatabaseHelper(this);

        goToCreateRecipe = findViewById(R.id.goToCreateRecipe);
        // Starting activity to create recipe when goToCreateRecipe button is clicked
        goToCreateRecipe.setOnClickListener(view -> { startActivity(new Intent(this, CreateRecipeActivity.class));});

        goToViewMealPlan = findViewById(R.id.goToViewMealPlan);
        // Starting activity to view meal plan when goToViewMealPlan button is clicked
        goToViewMealPlan.setOnClickListener(view -> { startActivity(new Intent(this, MealPlanActivity.class));});

        // Getting access to SharedPreferences and userId stored in it
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentLoggedInUserId = sharedPref.getLong("loggedInUserId", -1);

        recipeCardRecyclerView = findViewById(R.id.recipeCardRecyclerView);
        recipeCardRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        // Displaying recipes fetched from database in recycler view using loadRecipeListIntoRecyclerView method
        loadRecipeListIntoRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentLoggedInUserId = sharedPref.getLong("loggedInUserId", -1);
        loadRecipeListIntoRecyclerView();
    }
//    private void loadDataFromDatabase() {
//        RecipeList.clear();
//        SQLiteDatabase db = dbHelper.getReadableDatabase();
//        Cursor parentCursor = db.rawQuery("SELECT * FROM recipesTB", null);
//
//        while (parentCursor.moveToNext()) {
//            long recipeId = parentCursor.getLong(parentCursor.getColumnIndexOrThrow("COL_RECIPE_ID"));
//            long userId = parentCursor.getLong(parentCursor.getColumnIndexOrThrow("COL_USER_ID"));
//            String name = parentCursor.getString(parentCursor.getColumnIndexOrThrow("COL_RECIPE_NAME"));
//            String imagePath = parentCursor.getString(parentCursor.getColumnIndexOrThrow("COL_RECIPE_IMAGE_PATH"));
//
//            Log.d("RecipeList", "Loaded: " + name + " -> " + imagePath);
//
//            Uri imageUri = (imagePath != null && !imagePath.isEmpty()) ? Uri.parse(imagePath) : null;
//
//            RecipeList.add(new RecipeList(recipeId, userId, name, imageUri));
//        }
//        parentCursor.close();
//    }
    private void loadRecipeListIntoRecyclerView() {
        // Fetching all default recipes and recipes created by current user from the database using getAllRecipes method defined in DatabaseHelper
        List<RecipeItem> allRecipes = dbHelper.getAllRecipes(currentLoggedInUserId);

        if (allRecipes.isEmpty()) {
            Toast.makeText(this, "No recipes found. Create some or restart app for defaults!", Toast.LENGTH_LONG).show();
            if (recipeCardAdapter != null) {
                recipeCardAdapter.updateData(new ArrayList<>());
            }
            return;
        }

        if (recipeCardAdapter == null) {
            recipeCardAdapter = new RecipeCardAdapter(this, allRecipes);
            recipeCardRecyclerView.setAdapter(recipeCardAdapter);
        } else {
            recipeCardAdapter.updateData(allRecipes);
        }
    }
}