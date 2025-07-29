package com.newproject.mealmate;

import java.util.List;

public class RecipeDetails {
    public long recipeId;
    public long userId;
    public String name;
    public String imagePath;
    public String instructions;
    public List<IngredientForRecipe> ingredients;

    public RecipeDetails(long recipeId, long userId, String name, String imagePath, String instructions, List<IngredientForRecipe> ingredients) {
        this.recipeId = recipeId;
        this.userId = userId;
        this.name = name;
        this.imagePath = imagePath;
        this.instructions = instructions;
        this.ingredients = ingredients;
    }
}
