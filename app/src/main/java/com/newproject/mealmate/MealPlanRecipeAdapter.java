package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.result.ActivityResultLauncher;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

// Class responsible for taking a list of recipes from RecipeItem and displaying each recipe as list item in recycler view of meal plan
public class MealPlanRecipeAdapter extends RecyclerView.Adapter<MealPlanRecipeAdapter.ViewHolder> {
    private Context context;
    private List<RecipeItem> itemList;
    private DatabaseHelper DBhelper;
    private long currentUserId;
    public MealPlanRecipeAdapter(Context context, List<RecipeItem> itemList, DatabaseHelper DBhelper, long currentUserId) {
        this.context = context;
        this.itemList = itemList;
        this.DBhelper = DBhelper;
        this.currentUserId = currentUserId;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView recipeImage;
        TextView recipeName;
        TextView goToViewRecipe;
        FloatingActionButton btnRemoveRecipe;

        public ViewHolder(View view) {
            super(view);
            recipeImage = view.findViewById(R.id.recipeImage);
            recipeName = view.findViewById(R.id.recipeName);
            goToViewRecipe = view.findViewById(R.id.goToViewRecipe);
            btnRemoveRecipe = view.findViewById(R.id.btnRemoveRecipe);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflating the meal_plan_recipe_list_item.xml layout to create the view for one recipe item
        View view = LayoutInflater.from(context).inflate(R.layout.meal_plan_recipe_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealPlanRecipeAdapter.ViewHolder holder, int position) {
        // Setting the visual recipe list item with specific data for the item at the given position
        RecipeItem item = itemList.get(position);
        holder.recipeName.setText(item.name);
        String imagePath = item.imagePath;
        Glide.with(holder.itemView.getContext())
                .load(imagePath)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.recipeImage);
        // Starting activity to view recipe details when goToViewRecipe is clicked.
        holder.goToViewRecipe.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewRecipeDetailsActivity.class);
            // Passing the entire recipe item object to ViewRecipeDetailsActivity
            intent.putExtra("selected_recipe", item);
//            context.startActivity(intent);
        });

        // Removing recipe from meal plan when Remove floating action button is clicked
        holder.btnRemoveRecipe.setOnClickListener(v -> {
            boolean removed = DBhelper.removeRecipeFromMealPlan(currentUserId, item.recipeId);
            removed = DBhelper.removeAllIngredientsFromGroceryByRecipeId(item.recipeId,currentUserId);
            //RecipeDetails recipeDetails = DBhelper.getRecipeDetails(item.recipeId);
            if (removed) {
                itemList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, itemList.size());
                Toast.makeText(context, item.name + " removed from meal plan successfully!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed to remove " + item.name + " from meal plan. Please Try Again!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // Updating the adapter's data and refreshing the recycler view
    public void updateData(List<RecipeItem> newRecipeList) {
        this.itemList.clear();
        this.itemList.addAll(newRecipeList);
        notifyDataSetChanged();
    }
}
