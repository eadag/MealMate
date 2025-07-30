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
import java.util.List;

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
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Displaying recipes in user's meal plan in recyclerview
        loadMealPlanRecipes();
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
}