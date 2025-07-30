package com.newproject.mealmate;

import android.os.Parcel;
import android.os.Parcelable;

// Model class that represents a single ingredient item displayed in recycler view of grocery list activity
public class IngredientForGroceryList implements Parcelable {
    public long groceryListId;
    public long userId;
    public long ingredientId;
    public long recipeId;
    public String itemName;
    public String quantity;
    public long categoryId;
    public String categoryName;
    public int isPurchased;

    public IngredientForGroceryList(long groceryListId, long userId, long ingredientId,long recipeId, String itemName, String quantity, long categoryId, String categoryName, int isPurchased) {
        this.groceryListId = groceryListId;
        this.userId = userId;
        this.ingredientId = ingredientId;
        this.recipeId = recipeId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.isPurchased = isPurchased;
    }

    protected IngredientForGroceryList(Parcel in) {
        groceryListId = in.readLong();
        userId = in.readLong();
        ingredientId = in.readLong();
        recipeId = in.readLong();
        itemName = in.readString();
        quantity = in.readString();
        categoryId = in.readLong();
        categoryName = in.readString();
        isPurchased = in.readInt();
    }

    public static final Creator<IngredientForGroceryList> CREATOR = new Creator<IngredientForGroceryList>() {
        @Override
        public IngredientForGroceryList createFromParcel(Parcel in) {
            return new IngredientForGroceryList(in);
        }

        @Override
        public IngredientForGroceryList[] newArray(int size) {
            return new IngredientForGroceryList[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(groceryListId);
        dest.writeLong(userId);
        dest.writeLong(ingredientId);
        dest.writeLong(recipeId);
        dest.writeString(itemName);
        dest.writeString(quantity);
        dest.writeLong(categoryId);
        dest.writeString(categoryName);
        dest.writeInt(isPurchased);
    }

    public long getGroceryListId() { return groceryListId; }
    public long getUserId() { return userId; }
    public long getIngredientId() { return ingredientId; }
    public long getRecipeId() { return recipeId; }
    public String getItemName() { return itemName; }
    public String getQuantity() { return quantity; }

    public void setQuantity(String quantity) {this.quantity = quantity;}

    public long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public int getIsPurchased() { return isPurchased; }

    public void setIsPurchased(int isPurchased) {
        this.isPurchased = isPurchased;
    }
}

