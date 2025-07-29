package com.newproject.mealmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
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

public class GroceryListActivity extends AppCompatActivity {
    private RecyclerView groceryListRecyclerView;
    private GroceryIngredientAdapter groceryIngredientAdapter;
    private List<IngredientForGroceryList> groceryIngredients = new ArrayList<>();
    private DatabaseHelper DBhelper;
    private long currentLoggedInUserId;
    private Button btnSendGrocery;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_grocery_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        groceryListRecyclerView = findViewById(R.id.groceryIngredientRecyclerView);
        btnSendGrocery = findViewById(R.id.btnSend);
        DBhelper = new DatabaseHelper(this);
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        currentLoggedInUserId = sharedPref.getLong("loggedInUserId", -1);

        groceryListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        groceryIngredients = new ArrayList<>();
        groceryIngredientAdapter = new GroceryIngredientAdapter(this, currentLoggedInUserId, groceryIngredients, DBhelper);
        groceryListRecyclerView.setAdapter(groceryIngredientAdapter);
        loadGroceryList();
//        btnSendGrocery.setOnClickListener(v -> );
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadGroceryList();
    }

    // Method to load the grocery list from the database into the RecyclerView
    private void loadGroceryList() {
        List<IngredientForGroceryList> loadedItems = DBhelper.getGroceryList(currentLoggedInUserId);
        //groceryIngredients.clear();
        //groceryIngredients.addAll(loadedItems);
        groceryIngredientAdapter.updateData(loadedItems);

        groceryIngredientAdapter.notifyDataSetChanged();

        if (groceryIngredients.isEmpty()) {
            Toast.makeText(this, "Your grocery list is empty. Add recipes to your meal plan!", Toast.LENGTH_LONG).show();
        }
//        else {
//            Toast.makeText(this, "Here is your grocery list!", Toast.LENGTH_LONG).show();
//        }
    }
}