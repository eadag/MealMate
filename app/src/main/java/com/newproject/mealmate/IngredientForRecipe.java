package com.newproject.mealmate;

import androidx.annotation.NonNull;

// Model class that represents a single ingredient item displayed in list view of view recipe details activity
public class IngredientForRecipe {
    private long id;
    private String name;
    private String quantity;

    public IngredientForRecipe(long id, String name, String quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getQuantity() {
        return quantity;
    }

    @NonNull
    @Override
    public String toString() {
        return name + " (" + quantity + ")";
    }
}
