package com.newproject.mealmate;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditGroceryIngredientActivity extends AppCompatActivity {
    private EditText edtIngredientName, edtIngredientQuantity;
    private Button btnSaveEdit, btnCancelEdit;
    private DatabaseHelper DBhelper;
    private IngredientForGroceryList ingredientToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_grocery_ingredient);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        edtIngredientName = findViewById(R.id.edtIngredientName);
        edtIngredientQuantity = findViewById(R.id.edtIngredientQuantity);
        btnSaveEdit = findViewById(R.id.btnSaveEdit);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        DBhelper = new DatabaseHelper(this);

        // Retrieving the ingredient to edit passed from GroceryIngredientAdapter
        if (getIntent().hasExtra("ingredient_to_edit")) {
            ingredientToEdit = getIntent().getParcelableExtra("ingredient_to_edit");
            if (ingredientToEdit != null) {
                // Setting ingredient data in respective EditText fields
                edtIngredientName.setText(ingredientToEdit.getItemName());
                edtIngredientQuantity.setText(ingredientToEdit.getQuantity());
            } else {
                Toast.makeText(this, "Error: Ingredient data not found.", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Error: No ingredient data passed for editing.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Saving edits when save button is clicked
        btnSaveEdit.setOnClickListener(v -> {
            String newName = edtIngredientName.getText().toString().trim();
            String newQuantity = edtIngredientQuantity.getText().toString().trim();

            if (newName.isEmpty()) {
                edtIngredientName.setError("Ingredient name cannot be empty.");
                return;
            }
            if (newQuantity.isEmpty()) {
                edtIngredientQuantity.setError("Quantity cannot be empty.");
                return;
            }

            // Updating ingredient with edits in grocery list using updateGroceryIngredient method
            boolean success = DBhelper.updateGroceryIngredient(ingredientToEdit.getGroceryListId(), newName, newQuantity);

            if (success) {
                Toast.makeText(this, "Ingredient updated successfully!", Toast.LENGTH_SHORT).show();
                // Setting result to OK and finishing to notify GroceryListActivity to refresh with edited ingredient
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to update ingredient. Please try again!", Toast.LENGTH_SHORT).show();
            }
        });

        // Cancelling edits when cancel button is clicked
        btnCancelEdit.setOnClickListener(v -> {
            setResult(RESULT_CANCELED); // Setting result to canceled and finishing to notify GroceryListActivity that no changes were made hence refreshing is not needed
            finish();
        });
    }
}