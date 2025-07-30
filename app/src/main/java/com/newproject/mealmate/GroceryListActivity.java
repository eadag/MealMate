package com.newproject.mealmate;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GroceryListActivity extends AppCompatActivity {
    private RecyclerView groceryListRecyclerView;
    private GroceryIngredientAdapter groceryIngredientAdapter;
    private List<IngredientForGroceryList> groceryIngredients = new ArrayList<>();
    private DatabaseHelper DBhelper;
    private long currentLoggedInUserId;
    private Button btnSendGrocery;
    private ActivityResultLauncher<Intent> editIngredientLauncher;
    private static final int SMS_PERMISSION_CODE = 101;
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

        // Initializing ActivityResultLauncher for editing ingredients
        editIngredientLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        // Refreshing the grocery list when EditGroceryIngredientActivity finished with RESULT_OK
                        loadGroceryList();
                    }
                }
        );

        groceryListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        groceryIngredients = new ArrayList<>();
        groceryIngredientAdapter = new GroceryIngredientAdapter(this, currentLoggedInUserId, groceryIngredients, DBhelper, editIngredientLauncher);
        groceryListRecyclerView.setAdapter(groceryIngredientAdapter);
        loadGroceryList();

        // Delegating grocery list as SMS using sendGroceryListSMS when send grocery button is clicked
        btnSendGrocery.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
            } else {
                sendGroceryListSMS();
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadGroceryList();
    }

    // Method to load the grocery list from the database into the RecyclerView
    private void loadGroceryList() {
        List<IngredientForGroceryList> loadedItems = DBhelper.getGroceryList(currentLoggedInUserId);

        // Sorting the loaded items by category name
        Collections.sort(loadedItems, new Comparator<IngredientForGroceryList>() {
            @Override
            public int compare(IngredientForGroceryList item1, IngredientForGroceryList item2) {
                int categoryComparison = item1.getCategoryName().compareToIgnoreCase(item2.getCategoryName());
                if (categoryComparison != 0) {
                    return categoryComparison;
                }
                return item1.getItemName().compareToIgnoreCase(item2.getItemName());
            }
        });

        groceryIngredientAdapter.updateData(loadedItems);
        groceryIngredientAdapter.notifyDataSetChanged();

        if (groceryIngredients.isEmpty()) {
            Toast.makeText(this, "Your grocery list is empty. Add recipes to your meal plan!", Toast.LENGTH_LONG).show();
        }
    }

    // Method to send grocery list as SMS
    private void sendGroceryListSMS() {
        if (groceryIngredients.isEmpty()) {
            Toast.makeText(this, "Grocery list is empty. Nothing to send!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder smsBody = new StringBuilder("Groceries to shop list From Meal Mate:\n");
        String currentCategory = "";
        boolean hasUnpurchasedItems = false;

        // Looping ingredients in grocery list and only adding ingredients that are not purchased yet to the message
        for (IngredientForGroceryList item : groceryIngredients) {
            if (item.getIsPurchased() == 0) {
                if (!item.getCategoryName().equals(currentCategory)) {
                    smsBody.append("\n").append(item.getCategoryName()).append("\n");
                    currentCategory = item.getCategoryName();
                }
                smsBody.append("- ").append(item.getItemName()).append(" (").append(item.getQuantity()).append(")\n");
                hasUnpurchasedItems = true;
            }
        }

        // Toast to alert user that there is nothing to send if all ingredients in grocery list are purchased
        if (!hasUnpurchasedItems) {
            Toast.makeText(this, "All items are purchased. Nothing to send!", Toast.LENGTH_LONG).show();
            return;
        }

        // Creating an alert dialog modal window to ask for phone number to send the grocery list to
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Enter phone number to send this groceries to shop list:");
        // EditText field to input phone number
        final EditText inputPhoneNumber = new EditText(this);
//        inputPhoneNumber.setInputType(InputType.TYPE_CLASS_PHONE);
        builder.setView(inputPhoneNumber);
        // Button to send groceries to shop list
        builder.setPositiveButton("Send", (dialog, which) -> {
            String phoneNumber = inputPhoneNumber.getText().toString().trim();
            if (phoneNumber.isEmpty()) {
                Toast.makeText(this, "Pleas enter phone number.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                SmsManager smsManager = SmsManager.getDefault();
                ArrayList<String> parts = smsManager.divideMessage(smsBody.toString());
                smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null);
                Toast.makeText(this, "Grocery list sent to " + phoneNumber, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Failed to send SMS. Please check permissions and number.", Toast.LENGTH_LONG).show();
            }
        });
        // Button to cancel send groceries to shop alert dialog
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendGroceryListSMS();
            } else {
                Toast.makeText(this, "Permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}