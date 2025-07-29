package com.newproject.mealmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
// Class responsible for taking a list of recipes from RecipeItem and displaying each recipe as a card in the recycler view of home screen
public class RecipeCardAdapter extends RecyclerView.Adapter<RecipeCardAdapter.ViewHolder> {
    private Context context;
    private List<RecipeItem> itemList;
    public RecipeCardAdapter(Context context, List<RecipeItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView recipeImage;
        TextView recipeName, goToViewRecipe;
        View container;

        public ViewHolder(View view) {
            super(view);
            recipeImage = view.findViewById(R.id.recipeImage);
            recipeName = view.findViewById(R.id.recipeName);
            goToViewRecipe = view.findViewById(R.id.goToViewRecipe);
            container = view.findViewById(R.id.recyclerRecipeItem);
        }
    }

    @NonNull
    @Override
    public RecipeCardAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflating the recipe_card.xml layout to create the view for one recipe item
        View view = LayoutInflater.from(context).inflate(R.layout.recipe_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeCardAdapter.ViewHolder holder, int position) {
        // Setting the visual recipe card with specific data for the item at the given position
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
            // Pass the entire recipe item object to ViewRecipeDetailsActivity
            intent.putExtra("selected_recipe", item);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // Method to update the adapter's data and refresh the recycler view
    public void updateData(List<RecipeItem> newRecipeList) {
        this.itemList.clear();
        this.itemList.addAll(newRecipeList);
        notifyDataSetChanged();
    }

//    public List<RecipeList> getSelectedItems() {
//        List<RecipeList> selected = new ArrayList<>();
//        for (RecipeList item : itemList) {
//            if (item.isSelected) {
//                selected.add(item);
//            }
//        }
//        return selected;
//    }
}