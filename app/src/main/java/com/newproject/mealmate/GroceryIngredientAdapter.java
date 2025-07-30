package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

// Class responsible for taking a list of ingredients from IngredientForGroceryList and displaying each ingredient as list item in recycler view of grocery list
public class GroceryIngredientAdapter extends RecyclerView.Adapter<GroceryIngredientAdapter.ViewHolder>{
    private Context context;
    private List<IngredientForGroceryList> groceryIngredient;
    private DatabaseHelper DBhelper;
    private long currentUserId;
    private ActivityResultLauncher<Intent> editIngredientLauncher;
    public GroceryIngredientAdapter (Context context, long currentUserId, List<IngredientForGroceryList> groceryIngredient, DatabaseHelper DBhelper, ActivityResultLauncher<Intent> editIngredientLauncher) {
        this.currentUserId = currentUserId;
        this.context = context;
        this.groceryIngredient = groceryIngredient;
        this.DBhelper = DBhelper;
        this.editIngredientLauncher = editIngredientLauncher;
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        CheckBox cbPurchased;
        TextView tvIngredientName;
        TextView tvIngredientQuantity;
        FloatingActionButton btnEditIngredient;
        FloatingActionButton btnRemoveIngredient;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            cbPurchased = itemView.findViewById(R.id.cbPurchased);
            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            tvIngredientQuantity = itemView.findViewById(R.id.tvIngredientQuantity);
            btnEditIngredient = itemView.findViewById(R.id.btnEditIngredient);
            btnRemoveIngredient = itemView.findViewById(R.id.btnRemoveIngredient);
        }
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflating the grocery_list_ingredient_item.xml layout to create the view for one ingredient item
        View view = LayoutInflater.from(context).inflate(R.layout.grocery_list_ingredient_item, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        IngredientForGroceryList item = groceryIngredient.get(position);
        boolean showCategory = position == 0 ||
                !item.getCategoryName().equals(groceryIngredient.get(position-1).getCategoryName());

        holder.tvCategoryName.setVisibility(showCategory ? View.VISIBLE : View.GONE);
        if (showCategory) {
            holder.tvCategoryName.setText(item.getCategoryName());
        }
        holder.tvIngredientName.setText(item.getItemName());
        holder.tvIngredientQuantity.setText(item.getQuantity());

        // Setting checkbox state based on isPurchased status
        holder.cbPurchased.setOnCheckedChangeListener(null);
        holder.cbPurchased.setChecked(item.getIsPurchased() == 1);
        holder.cbPurchased.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int newStatus = isChecked ? 1 : 0;
            item.setIsPurchased(newStatus);

            // Updating isPurchase status of ingredient in grocery list in database using updateGroceryIngredientStatus method
            boolean success = DBhelper.updateGroceryIngredientStatus(item.getGroceryListId(), newStatus);
            if (success) {
                Toast.makeText(context,  item.getItemName() + (newStatus == 1 ? " is marked purchased!" : " is unmarked!"), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed to update " + item.getItemName() + "'s status.", Toast.LENGTH_SHORT).show();
                item.setIsPurchased(newStatus == 1 ? 0 : 1);
                holder.cbPurchased.setChecked(!isChecked);
            }
        });

        holder.btnEditIngredient.setOnClickListener(v -> {
            // Starting the new activity to edit grocery ingredient
            Intent intent = new Intent(context, EditGroceryIngredientActivity.class);
            // Passing the ingredient to editing activity
            intent.putExtra("ingredient_to_edit", item);

            // Using the launcher to start the activity for result
            if (editIngredientLauncher != null) {
                editIngredientLauncher.launch(intent);
            } else {
                Toast.makeText(context, "Error: Edit launcher not available.", Toast.LENGTH_SHORT).show();
            }
        });

        // Removing ingredient from grocery list in database when floating action button to remove is clicked
        holder.btnRemoveIngredient.setOnClickListener(v -> {
//            long id= item.getGroceryListId();
            boolean removed = DBhelper.removeIngredientFromGrocery(item.getGroceryListId());
//            List<IngredientForGroceryList> loadedItems = DBhelper.getGroceryList(1);
            if (removed) {
                groceryIngredient.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, groceryIngredient.size());
                Toast.makeText(context, item.getItemName() + " removed from grocery list!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed to remove " + item.getItemName() + " from grocery list. Please Try Again!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return groceryIngredient.size();
    }

    // Updating the adapter's data and refreshing the recycler view
    public void updateData(List<IngredientForGroceryList> newGroceryList) {
        this.groceryIngredient.clear();
        this.groceryIngredient.addAll(newGroceryList);
        notifyDataSetChanged();
    }
}
