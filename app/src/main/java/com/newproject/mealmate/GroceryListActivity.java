package com.newproject.mealmate;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.InputType;
import android.view.View;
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
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class GroceryListActivity extends AppCompatActivity implements GroceryIngredientAdapter.OnGroceryItemActionListener, SensorEventListener {
    private RecyclerView groceryListRecyclerView;
    private GroceryIngredientAdapter groceryIngredientAdapter;
    private DatabaseHelper DBhelper;
    private long currentLoggedInUserId;
    private Button btnSendGrocery;
    private ActivityResultLauncher<Intent> editIngredientLauncher;
    private static final int SMS_PERMISSION_CODE = 101;
    // Declaring variables for shake detection
    private SensorManager sensorManager;
    private Sensor acceleroSensor;
//    private static final float SHAKE_THRESHOLD_GRAVITY = 2.7f;
    private static final float SHAKE_THRESHOLD = 15f;
    private static final int SHAKE_TIME_INTERVAL = 500;
    private long lastUpdate = 0;
    private float last_x, last_y, last_z;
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
        // Initialising ActivityResultLauncher for editing ingredients
        editIngredientLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        // Refreshing the grocery list to display edited ingredient when EditGroceryIngredientActivity finished with RESULT_OK
                        loadGroceryList();
                    }
                }
        );
        setUpRecyclerView();
        loadGroceryList();

        // Initialising sensor manager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acceleroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
//            if (acceleroSensor != null) {
//                sensorManager.registerListener(this, acceleroSensor, SensorManager.SENSOR_DELAY_NORMAL);
//            }
        } else {
            Toast.makeText(this,"Sensor service not detected.", Toast.LENGTH_SHORT).show();
        }
//        // Initializing the sensor manager
//        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
//        // Getting the accelerometer sensor from sensor manager
//        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        // Delegating grocery list as SMS using sendGroceryListSMS when send grocery button is clicked
        btnSendGrocery.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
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
        if (acceleroSensor != null) {
            sensorManager.registerListener(this, acceleroSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
//        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }
//    @Override
//    protected void onPause() {
//        super.onPause();
////        if (accelerometer != null) {
////            sensorManager.unregisterListener(this);
////        }
//    }
    private void setUpRecyclerView() {
        groceryListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        groceryIngredientAdapter = new GroceryIngredientAdapter(this, new ArrayList<>());
        groceryListRecyclerView.setAdapter(groceryIngredientAdapter);

        // Implementing swipe gestures with ItemTouchHelper
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            private final ColorDrawable bgPurchased = new ColorDrawable(Color.parseColor("#2F8AAC"));
            private final Drawable icnCheck = ContextCompat.getDrawable(GroceryListActivity.this, R.drawable.outline_check_circle_24);
            private final ColorDrawable bgDelete = new ColorDrawable(Color.parseColor("#FF0000"));
            private final Drawable icnDelete = ContextCompat.getDrawable(GroceryListActivity.this, R.drawable.outline_delete_24);
//            private int checkIcnIntrinsicWidth = icnCheck.getIntrinsicWidth();
//            private int checkIcnIntrinsicHeight = icnCheck.getIntrinsicHeight();
//            private int deleteIcnIntrinsicWidth = icnDelete.getIntrinsicWidth();
//            private int deleteIcnIntrinsicHeight = icnDelete.getIntrinsicHeight();
            @Override
            public int getSwipeDirs(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                // Allowing swiping only for ingredient items
                if (viewHolder.getItemViewType() == GroceryIngredientAdapter.CATEGORY_NAME) {
                    return 0;
                }
                return super.getSwipeDirs(recyclerView, viewHolder);
            }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Object itemObject = groceryIngredientAdapter.getItem(position);
                if (itemObject instanceof IngredientForGroceryList) {
                    IngredientForGroceryList item = (IngredientForGroceryList) itemObject;
                    // If swipe direction is right, calling updatePurchased method to mark the item as purchased or unpurchased
                    if (direction == ItemTouchHelper.RIGHT) {
                        item.setIsPurchased(item.getIsPurchased() == 0 ? 1 : 0);
                        updatePurchaseStatus(item, position);
                    }
                    // If the swipe direction is left, calling removeIngredient method to remove the ingredient from grocery list
                    else if (direction == ItemTouchHelper.LEFT) {
                        deleteIngredient(item, position);
                    }
                }
            }
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }
            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                // Drawing swipe backgrounds for ingredient items
                if (viewHolder.getItemViewType() == GroceryIngredientAdapter.INGREDIENT_ITEM) {
                    View itemView = viewHolder.itemView;
//                    int itemHeight = itemView.getHeight();
                    int iconMargin = (itemView.getHeight() - (icnCheck != null ? icnCheck.getIntrinsicHeight() : 0)) / 2;

                    if (dX > 0) {
                        bgPurchased.setBounds(itemView.getLeft(), itemView.getTop(), itemView.getLeft() + ((int) dX), itemView.getBottom());
                        bgPurchased.draw(c);
//                        int icnCheckTop = itemView.getTop() + (itemHeight - checkIcnIntrinsicHeight) / 2;
//                        int icnCheckMargin = (itemHeight - checkIcnIntrinsicHeight) / 2;
//                        int icnCheckLeft = itemView.getRight() - icnCheckMargin - checkIcnIntrinsicWidth;
//                        int icnCheckRight = itemView.getRight() - icnCheckMargin;
//                        int icnCheckBottom = icnCheckTop + checkIcnIntrinsicHeight;

                        int iconLeft = itemView.getLeft() + iconMargin;
                        int iconRight = itemView.getLeft() + iconMargin + icnCheck.getIntrinsicWidth();
                        int iconTop = itemView.getTop() + iconMargin;
                        int iconBottom = iconTop + icnCheck.getIntrinsicHeight();
                        icnCheck.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                        icnCheck.draw(c);
                    } else if (dX < 0) {
                        bgDelete.setBounds(itemView.getRight() + ((int) dX), itemView.getTop(), itemView.getRight(), itemView.getBottom());
                        bgDelete.draw(c);
//                        int icnDeleteTop = itemView.getTop() + (itemHeight - deleteIcnIntrinsicHeight) / 2;
//                        int icnDeleteMargin = (itemHeight - deleteIcnIntrinsicHeight) / 2;
//                        int icnDeleteLeft = itemView.getRight() - icnDeleteMargin - deleteIcnIntrinsicWidth;
//                        int icnDeleteRight = itemView.getRight() - icnDeleteMargin;
//                        int icnDeleteBottom = icnDeleteTop + deleteIcnIntrinsicHeight;
                        int iconRight = itemView.getRight() - iconMargin;
                        int iconLeft = iconRight - icnDelete.getIntrinsicWidth();
                        int iconTop = itemView.getTop() + iconMargin;
                        int iconBottom = iconTop + icnDelete.getIntrinsicHeight();
                        icnDelete.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                        icnDelete.draw(c);
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        });
        itemTouchHelper.attachToRecyclerView(groceryListRecyclerView);
    }
    // Method to load the grocery list from the database into the RecyclerView
    private void loadGroceryList() {
        List<IngredientForGroceryList> loadedItems = DBhelper.getGroceryList(currentLoggedInUserId);
        Set<String> addedIngredients = new HashSet<>();
        List<IngredientForGroceryList> uniqueLoadedItems = new ArrayList<>();
        for (IngredientForGroceryList item : loadedItems) {
            String itemKey = item.getItemName().toLowerCase() + "-" + item.getCategoryName().toLowerCase();
            if (!addedIngredients.contains(itemKey)) {
                uniqueLoadedItems.add(item);
                addedIngredients.add(itemKey);
            }
        }
        // Sorting the loaded items by category name
        Collections.sort(uniqueLoadedItems, new Comparator<IngredientForGroceryList>() {
            @Override
            public int compare(IngredientForGroceryList ingredient1, IngredientForGroceryList ingredient2) {
                int categoryComparison = ingredient1.getCategoryName().compareToIgnoreCase(ingredient2.getCategoryName());
                if (categoryComparison != 0) {
                    return categoryComparison;
                }
                return ingredient1.getItemName().compareToIgnoreCase(ingredient2.getItemName());
            }
        });
        // Creating a new temporary list to pass category names to the adapter
        List<Object> newCombinedList = new ArrayList<>();
        String currentCategory = "";
        for (IngredientForGroceryList item : uniqueLoadedItems) {
            if (!item.getCategoryName().equals(currentCategory)) {
                newCombinedList.add(item.getCategoryName());
                currentCategory = item.getCategoryName();
            }
            newCombinedList.add(item);
        }
        // Passing the new list to the adapter
        groceryIngredientAdapter.updateData(newCombinedList);
        if (newCombinedList.isEmpty()) {
            Toast.makeText(this, "Your grocery list is empty. Add recipes to your meal plan!", Toast.LENGTH_LONG).show();
        }
    }
    // Method to mark an ingredient as purchased or unpurchased using updateGroceryIngredientStatus method defined in DatabaseHelper
    @Override
    public void updatePurchaseStatus(IngredientForGroceryList item, int position) {
        if (currentLoggedInUserId != -1) {
            int newStatus = item.getIsPurchased();
            boolean success = DBhelper.updateGroceryIngredientStatus(item.getGroceryListId(), newStatus);
            if (success) {
                Toast.makeText(this, "Item '" + item.getItemName() + "' " + (newStatus == 1 ? "marked purchased" : "unmarked"), Toast.LENGTH_SHORT).show();
                loadGroceryList();
            } else {
                Toast.makeText(this, "Failed to update item status.", Toast.LENGTH_SHORT).show();
                item.setIsPurchased(newStatus == 1 ? 0 : 1);
                groceryIngredientAdapter.notifyItemChanged(position);
            }
        }
    }
    // Method to start a new activity to edit the ingredient when btnEditIngredient is clicked
    @Override
    public void editIngredient(IngredientForGroceryList item) {
        Intent intent = new Intent(GroceryListActivity.this, EditGroceryIngredientActivity.class);
        intent.putExtra("ingredient_to_edit", item);
        if (editIngredientLauncher != null) {
            editIngredientLauncher.launch(intent);
        } else {
            Toast.makeText(this, "Edit Ingredient Launcher not available.", Toast.LENGTH_SHORT).show();
        }
    }
    // Method to delete an ingredient from the grocery list in the database
    @Override
    public void deleteIngredient(IngredientForGroceryList item, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Grocery Item")
                .setMessage("Are you sure you want to remove '" + item.getItemName() + "' from your grocery list?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean removed = DBhelper.removeIngredientFromGrocery(item.getGroceryListId());
                    if (removed) {
                        Toast.makeText(this, "Item deleted successfully!", Toast.LENGTH_SHORT).show();
                        loadGroceryList();
                    } else {
                        Toast.makeText(this, "Failed to delete item.", Toast.LENGTH_SHORT).show();
                        groceryIngredientAdapter.notifyItemChanged(position);
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    groceryIngredientAdapter.notifyItemChanged(position);
                    dialog.cancel();
                })
                .show();
    }
    // SensorEventListener methods for shake detection
    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (sensorEvent.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            long curTime = System.currentTimeMillis();
            if ((curTime - lastUpdate) > SHAKE_TIME_INTERVAL) {
                long diffTime = (curTime - lastUpdate);
                lastUpdate = curTime;

                float x = sensorEvent.values[0];
                float y = sensorEvent.values[1];
                float z = sensorEvent.values[2];

                float speed = Math.abs(x + y + z - last_x - last_y - last_z) / diffTime * 10000;

                if (speed > SHAKE_THRESHOLD) {
                    clearGroceryList();
                }
                last_x = x;
                last_y = y;
                last_z = z;
            }
//            float x_accl = sensorEvent.values[0];
//            float y_accl = sensorEvent.values[1];
//            float z_accl = sensorEvent.values[3];
//            if (x_accl>2 || x_accl<-2 || y_accl > 12 || y_accl < -12 || z_accl > 2 || z_accl<-2) {
//                clearGroceryList();
//            }
//                float x = sensorEvent.values[0];
//                float y = sensorEvent.values[1];
//                if (Math.abs(x) > SHAKE_THRESHOLD_GRAVITY || Math.abs(y) > SHAKE_THRESHOLD_GRAVITY) {
//                    clearGroceryList();
//                }
//            }
        }
    }
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
    // Method to clear grocery list when user shakes the device and click clear all in alert dialog
    private void clearGroceryList() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Grocery List")
                .setMessage("Are you sure you want to clear the grocery list? This action cannot be undone.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    boolean cleared = DBhelper.clearGroceryList(currentLoggedInUserId);
                    if (cleared) {
                        Toast.makeText(this, "Grocery list cleared!", Toast.LENGTH_SHORT).show();
                        loadGroceryList();
                    } else {
                        Toast.makeText(this, "Failed to clear grocery list. Please try again!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.cancel())
                .show();
    }
    // Method to send grocery list as SMS
    private void sendGroceryListSMS() {
        List<Object> currentList = groceryIngredientAdapter.getCurrentList();
        if (currentList.isEmpty()) {
            Toast.makeText(this, "Grocery list is empty. Nothing to send!", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder smsBody = new StringBuilder("Groceries to shop list From Meal Mate:\n");
        String currentCategory = "";
        boolean hasUnpurchasedItems = false;

        // Looping ingredients in grocery list and only adding ingredients that are not purchased yet to the message
        for (Object itemObject : currentList) {
            if (itemObject instanceof IngredientForGroceryList) {
                IngredientForGroceryList item = (IngredientForGroceryList) itemObject;
                if (item.getIsPurchased() == 0) {
                    if (!item.getCategoryName().equals(currentCategory)) {
                        smsBody.append("\n").append(item.getCategoryName()).append("\n");
                        currentCategory = item.getCategoryName();
                    }
                    smsBody.append("- ").append(item.getItemName()).append(" (").append(item.getQuantity()).append(")\n");
                    hasUnpurchasedItems = true;
                }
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
        inputPhoneNumber.setInputType(InputType.TYPE_CLASS_PHONE);
        builder.setView(inputPhoneNumber);
        // Button to send groceries to shop list
        builder.setPositiveButton("Send", (dialog, which) -> {
            String phoneNumber = inputPhoneNumber.getText().toString().trim();
            if (phoneNumber.isEmpty()) {
                Toast.makeText(this, "Please enter phone number.", Toast.LENGTH_SHORT).show();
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
        // Button to cancel sending groceries to shop alert dialog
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
