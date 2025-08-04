package com.newproject.mealmate;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Class responsible for taking a list of ingredients from IngredientForGroceryList and displaying each ingredient as list item in recycler view of grocery list
public class GroceryIngredientAdapter extends RecyclerView.Adapter<GroceryIngredientAdapter.BaseViewHolder> {
    private Context context;
    private List<Object> combinedGroceryList;
    private OnGroceryItemActionListener listener;
    public static final int CATEGORY_NAME = 0;
    public static final int INGREDIENT_ITEM = 1;
    public interface OnGroceryItemActionListener {
        void editIngredient(IngredientForGroceryList item);
        void deleteIngredient(IngredientForGroceryList item, int position);
        void updatePurchaseStatus(IngredientForGroceryList item, int position);
    }
    public GroceryIngredientAdapter(Context context, List<Object> combinedGroceryList) {
        this.context = context;
        this.combinedGroceryList = combinedGroceryList;
        if (context instanceof OnGroceryItemActionListener) {
            this.listener = (OnGroceryItemActionListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement OnGroceryItemActionListener");
        }
    }
    @Override
    public int getItemViewType(int position) {
        if (combinedGroceryList.get(position) instanceof String) {
            return CATEGORY_NAME;
        } else {
            return INGREDIENT_ITEM;
        }
    }
    @NonNull
    @Override
    public BaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.grocery_list_ingredient_item, parent, false);
        return new BaseViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder holder, int position) {
        if (getItemViewType(position) == CATEGORY_NAME) {
            holder.tvCategoryName.setVisibility(View.VISIBLE);
            holder.ingredientDetailsLayout.setVisibility(View.GONE);
            holder.tvCategoryName.setText((String) combinedGroceryList.get(position));
        } else {
            holder.tvCategoryName.setVisibility(View.GONE);
            holder.ingredientDetailsLayout.setVisibility(View.VISIBLE);

            IngredientForGroceryList item = (IngredientForGroceryList) combinedGroceryList.get(position);
            holder.tvIngredientName.setText(item.getItemName());
            holder.tvIngredientQuantity.setText(item.getQuantity());

            setPurchasedStatus(holder.tvIngredientName, holder.tvIngredientQuantity, holder.btnEditIngredient, item.getIsPurchased());

            holder.btnEditIngredient.setOnClickListener(v -> {
                if (listener != null) {
                    listener.editIngredient(item);
                }
            });
        }
    }
    public static class BaseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        LinearLayout ingredientDetailsLayout;
        TextView tvIngredientName;
        TextView tvIngredientQuantity;
        ImageButton btnEditIngredient;
        public BaseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            ingredientDetailsLayout = itemView.findViewById(R.id.ingredientItem);
            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            tvIngredientQuantity = itemView.findViewById(R.id.tvIngredientQuantity);
            btnEditIngredient = itemView.findViewById(R.id.btnEditIngredient);
        }
    }
    @Override
    public int getItemCount() {
        return combinedGroceryList.size();
    }
    // Updating the adapter's data and refreshing the recycler view
    public void updateData(List<Object> newCombinedGroceryList) {
        this.combinedGroceryList.clear();
        this.combinedGroceryList.addAll(newCombinedGroceryList);
        notifyDataSetChanged();
    }
    public Object getItem(int position) {
        return combinedGroceryList.get(position);
    }
    public List<Object> getCurrentList() {
        return combinedGroceryList;
    }
    private void setPurchasedStatus(TextView nameTextView, TextView quantityTextView, ImageButton btnEditIngredient, int isPurchased) {
        if (isPurchased == 1) {
            // When ingredient is purchased, applying strike through effect on the ingredient item
            nameTextView.setPaintFlags(nameTextView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            nameTextView.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
            quantityTextView.setPaintFlags(quantityTextView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            quantityTextView.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
            // When ingredient is purchased, disabling the button to edit
            btnEditIngredient.setEnabled(false);
            btnEditIngredient.setColorFilter(ContextCompat.getColor(context, android.R.color.darker_gray));
        } else {
            // When ingredient is marked unpurchased, removing strike through effect on the ingredient item
            nameTextView.setPaintFlags(nameTextView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            nameTextView.setTextColor(ContextCompat.getColor(context, R.color.primarybrown));
            quantityTextView.setPaintFlags(quantityTextView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            quantityTextView.setTextColor(ContextCompat.getColor(context, R.color.primarybrown));
            // When ingredient is marked unpurchased, enabling the button to edit
            btnEditIngredient.setEnabled(true);
            btnEditIngredient.setColorFilter(null);
        }
    }
}
