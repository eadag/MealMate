package com.newproject.mealmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "MealMateDB.db";
    private static final int DATABASE_VERSION = 1;
    // Setting constants for users table
    public static final String USERS_TABLE = "usersTB";
    public static final String COL_USER_ID = "user_id";
    public static final long DEFAULT_USER_ID = 0; // Default user Id for default recipes provided by Meal Mate
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    // Setting constants for recipes table
    public static final String RECIPES_TABLE = "recipesTB";
    public static final String COL_RECIPE_ID = "recipe_id";
    public static final String COL_RECIPE_NAME = "recipe_name";
    public static final String COL_INSTRUCTIONS = "instructions";
    public static final String COL_RECIPE_IMAGE_PATH = "recipe_image";
    // Setting constants for category table
    public static final String CATEGORY_TABLE = "categoryTB";
    public static final String COL_CATEGORY_ID = "category_id";
    public static final String COL_CATEGORY_NAME = "category_name";
    // Setting constants for ingredient table
    public static final String INGREDIENTS_TABLE = "ingredientTB";
    public static final String COL_INGREDIENT_ID = "ingredient_id";
    public static final String COL_INGREDIENT_NAME = "ingredient_name";
    // Setting constants for a table to link recipe and ingredient tables
    public static final String RECIPE_INGREDIENTS_TABLE = "recipeIngredientsTB";
    public static final String COL_QUANTITY = "quantity";
    // Setting constants for meal plan table
    public static final String MEAL_PLAN_TABLE = "mealPlanTB";
    // Setting constants for grocery list table
    public static final String GROCERY_LIST_TABLE = "groceryListTb";
    public static final String COL_GROCERY_LIST_ID = "grocery_list_id";
    public static final String COL_IS_PURCHASED = "is_purchased";
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL statement to create users table
        String createUsersTable = "CREATE TABLE " + USERS_TABLE + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUsersTable);
        // SQL statement to create recipes table
        String createRecipesTable = "CREATE TABLE " + RECIPES_TABLE + " (" +
                COL_RECIPE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_ID + " INTEGER, " +
                COL_RECIPE_NAME + " TEXT, " +
                COL_INSTRUCTIONS + " TEXT, " +
                COL_RECIPE_IMAGE_PATH + " TEXT, " +
                "Foreign Key(" + COL_USER_ID + ") References " + USERS_TABLE + " (" + COL_USER_ID + ") ON DELETE CASCADE)";
        db.execSQL(createRecipesTable);
        // SQL statement to create category table
        String createCategoryTable = "CREATE TABLE " + CATEGORY_TABLE + " (" +
                COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CATEGORY_NAME + " TEXT)";
        db.execSQL(createCategoryTable);
        // SQL statement to create ingredient tables
        String createIngredientTable = "CREATE TABLE " + INGREDIENTS_TABLE + " (" +
                COL_INGREDIENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CATEGORY_ID + " INTEGER, " +
                COL_INGREDIENT_NAME + " TEXT, " +
                "Foreign Key(" + COL_CATEGORY_ID + ") References " + CATEGORY_TABLE + " (" + COL_CATEGORY_ID + ") ON DELETE CASCADE)";
        db.execSQL(createIngredientTable);
        // SQL statement to create recipe ingredients table that links recipe and ingredient tables
        String createRecipeIngredientsTable = "CREATE TABLE " + RECIPE_INGREDIENTS_TABLE + " (" +
                COL_RECIPE_ID + " INTEGER NOT NULL, " +
                COL_INGREDIENT_ID + " INTEGER NOT NULL, " +
                COL_QUANTITY + " TEXT, " +
                "PRIMARY KEY(" + COL_RECIPE_ID + ", " + COL_INGREDIENT_ID + ")," +
                "FOREIGN KEY(" + COL_RECIPE_ID + ") REFERENCES " + RECIPES_TABLE + "(" + COL_RECIPE_ID + ") ON DELETE CASCADE," +
                "FOREIGN KEY(" + COL_INGREDIENT_ID + ") REFERENCES " + INGREDIENTS_TABLE + "(" + COL_INGREDIENT_ID + ") ON DELETE CASCADE)";
        db.execSQL(createRecipeIngredientsTable);
        // SQL statement to create meal plan table
        String createMealPlanTable = "CREATE TABLE " + MEAL_PLAN_TABLE + " (" +
                COL_USER_ID + " INTEGER NOT NULL, " +
                COL_RECIPE_ID + " INTEGER NOT NULL, " +
                "PRIMARY KEY (" + COL_USER_ID + ", " + COL_RECIPE_ID + ")," +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " + USERS_TABLE + "(" + COL_USER_ID + ") ON DELETE CASCADE," +
                "FOREIGN KEY(" + COL_RECIPE_ID + ") REFERENCES " + RECIPES_TABLE + "(" + COL_RECIPE_ID + ") ON DELETE CASCADE)";
        db.execSQL(createMealPlanTable);
        // SQL statement to create grocery list table
        String createGroceryListTable = "CREATE TABLE " + GROCERY_LIST_TABLE + " (" +
                COL_GROCERY_LIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                COL_INGREDIENT_ID + " INTEGER NOT NULL, " +
                COL_RECIPE_ID + " INTEGER NOT NULL, " +
                COL_INGREDIENT_NAME + " TEXT, " +
                COL_QUANTITY + " TEXT, " +
                COL_CATEGORY_ID + " INTEGER NOT NULL, " +
                COL_IS_PURCHASED + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " + USERS_TABLE + "(" + COL_USER_ID + ") ON DELETE CASCADE," +
                "FOREIGN KEY(" + COL_INGREDIENT_ID + ") REFERENCES " + INGREDIENTS_TABLE + "(" + COL_INGREDIENT_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_RECIPE_ID + ") REFERENCES " + RECIPES_TABLE + "(" + COL_RECIPE_ID + ") ON DELETE CASCADE, " +
                "Foreign Key(" + COL_CATEGORY_ID + ") References " + CATEGORY_TABLE + " (" + COL_CATEGORY_ID + ") ON DELETE CASCADE)";
        db.execSQL(createGroceryListTable);
        // Calling the function to add default values into database tables
        addDefaultData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + USERS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + RECIPES_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + CATEGORY_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + INGREDIENTS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + RECIPE_INGREDIENTS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + MEAL_PLAN_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + GROCERY_LIST_TABLE);
        onCreate(db);
    }

    // Method to register a user
    public boolean registerUser(String username, String password) {
        if (checkUsername(username)) return false; // Checks if username already exists

        SQLiteDatabase db = this.getWritableDatabase(); // Getting a writable instance of SQLite database
        ContentValues values = new ContentValues(); // Creating a container to hold user data
        values.put(COL_USERNAME, username); // Mapping input username to username column in database table
        values.put(COL_PASSWORD, password); // Mapping input password to password column in database table

        long result = db.insert(USERS_TABLE, null, values); // Inserting user data using container that was set above
        db.close();
        return result != -1;
    }
    // Method to check username and password match in database and return valid userId if there is a match and invalid userId if there is no match
    public long loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase(); // Getting readable instance of SQLite database
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + USERS_TABLE +
                        " WHERE " + COL_USERNAME + "= ? AND " + COL_PASSWORD + "= ?",
                new String[] {username, password});

        long userId = -1; // Set userId to invalid one
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
        }
        cursor.close();
        db.close();
        return userId;
    }

    // Method to check if username already exists
    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + USERS_TABLE + " WHERE " + COL_USERNAME + " = ?",
                new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Method to check if recipe already exists in meal plan
    public boolean checkMealPlanRecipe(long userId, long recipeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + MEAL_PLAN_TABLE + " WHERE " + COL_USER_ID + " = ? AND " + COL_RECIPE_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(recipeId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Method to add default values into database tables
    private void addDefaultData(SQLiteDatabase db) {
        // Adding default categories
        long diaryCategoryId = addDefaultCategory(db, "Dairy");
        long fruitsCategoryId = addDefaultCategory(db, "Fruits");
        long vegetablesCategoryId = addDefaultCategory(db, "Vegetables");
        long proteinCategoryId = addDefaultCategory(db, "Protein");
        long carbohydratesCategoryId = addDefaultCategory(db, "Carbohydrates");
        long seasoningsCategoryId = addDefaultCategory(db, "Seasonings");
        long spicesCategoryId = addDefaultCategory(db, "Spices");
        long additivesCategoryId = addDefaultCategory(db, "Additives");

        // Adding default ingredients with their respective categories
        long riceIngredientId = addIngredient(db, "Rice", carbohydratesCategoryId);
        long pastaIngredientId = addIngredient(db, "Pasta", carbohydratesCategoryId);
        long onionIngredientId = addIngredient(db, "Onion", vegetablesCategoryId);
        long garlicIngredientId = addIngredient(db, "Garlic", vegetablesCategoryId);
        long carrotIngredientId = addIngredient(db, "Carrot", vegetablesCategoryId);
        long cabbageIngredientId = addIngredient(db, "Cabbage", vegetablesCategoryId);
        long broccoliIngredientId = addIngredient(db, "Broccoli", vegetablesCategoryId);
        long tomatoIngredientId = addIngredient(db, "Tomato", fruitsCategoryId);
        long lemonIngredientId = addIngredient(db, "Lemon", fruitsCategoryId);
        long gingerIngredientId = addIngredient(db, "Ginger", spicesCategoryId);
        long chilliIngredientId = addIngredient(db, "Chilli", spicesCategoryId);
        long porkIngredientId = addIngredient(db, "Pork", proteinCategoryId);
        long chickenIngredientId = addIngredient(db, "Chicken", proteinCategoryId);
        long eggIngredientId = addIngredient(db, "Eggs", proteinCategoryId);
        long baconIngredientId = addIngredient(db, "Bacon", proteinCategoryId);
        long fishIngredientId = addIngredient(db, "Fish", proteinCategoryId);
        long beanIngredientId = addIngredient(db, "Beans", proteinCategoryId);
        long saltIngredientId = addIngredient(db, "Salt", seasoningsCategoryId);
        long vinegarIngredientId = addIngredient(db, "Vinegar", seasoningsCategoryId);
        long soySauceIngredientId = addIngredient(db, "Soy Sauce", seasoningsCategoryId);
        long honeyIngredientId = addIngredient(db, "Honey", additivesCategoryId);
        long sugarIngredientId = addIngredient(db, "Sugar", additivesCategoryId);
        long butterIngredientId = addIngredient(db, "Butter", diaryCategoryId);
        long cheeseIngredientId = addIngredient(db, "Cheese", diaryCategoryId);
        long milkIngredientId = addIngredient(db, "Milk", diaryCategoryId);

        // Adding default recipe "Chicken Stir-Fry"
        long chickenStirFryId = addRecipe(db, DEFAULT_USER_ID, "Chicken Stir-Fry",
                "To make this honey garlic chicken stir fry recipe, first cut your boneless skinless chicken breasts, broccoli and carrots into bite-sized pieces. Next, place oil in a large pan over medium heat. Add the broccoli and carrots to the pan and cook them a few minutes until tender. Remove the veggies and set them on a plate. Next pour a little more oil into the pan and add the chicken, salt and pepper. Cook the chicken through and add minced garlic. Add the vegetables back into the skillet. Make the honey garlic sauce by whisking together chicken broth, soy sauce, honey and cornstarch. Pour the sauce over the chicken and vegetables. Simmer for a few minutes then serve and enjoy!",
                "android.resource://com.newproject.mealmate/drawable/chicken_stir_fry");
        if (chickenStirFryId != -1) {
            addRecipeIngredients(db, chickenStirFryId, chickenIngredientId, "2 boneless");
            addRecipeIngredients(db, chickenStirFryId, carrotIngredientId, "1 sliced");
            addRecipeIngredients(db, chickenStirFryId, broccoliIngredientId, "1 cut");
            addRecipeIngredients(db, chickenStirFryId, soySauceIngredientId, "2/3 cup");
            addRecipeIngredients(db, chickenStirFryId, garlicIngredientId, "3 cloves minced");
            addRecipeIngredients(db, chickenStirFryId, saltIngredientId, "1 tbsp");
            addRecipeIngredients(db, chickenStirFryId, honeyIngredientId, "1 tbsp");
        }

        // Adding default recipe "Spaghetti Carbonara"
        long spaghettiCarbonaraId = addRecipe(db, DEFAULT_USER_ID, "Spaghetti Carbonara",
                "Heat the oil in a frying pan over a medium heat. Add the pancetta and cook until crisp, slightly browned and the fat has rendered off. Remove the pan from the heat and set aside. Bring a large saucepan of salted water to the boil. Add the spaghetti and cook for 8–10 minutes, until firm but slightly chewy. While the spaghetti is cooking, beat together the eggs and Parmesan with a fork. If it's a little thick, add a little milk. Season with a little salt (the cheese and pancetta are already salty) and a generous amount of pepper. Once the spaghetti is cooked, drain over a bowl, reserving some of the cooking water. Place the frying pan with the pancetta in back over a medium–low heat. Add the drained spaghetti and egg mixture and immediately stir thoroughly so all the spaghetti is coated in the sauce. Add 1–2 tablespoons of the reserved pasta water to loosen, if necessary. Serve immediately on hot plates with grated Parmesan on top.",
                "android.resource://com.newproject.mealmate/drawable/spaghetti_carbonara");
        if (spaghettiCarbonaraId != -1) {
            addRecipeIngredients(db,spaghettiCarbonaraId, baconIngredientId, "75 g");
            addRecipeIngredients(db, spaghettiCarbonaraId, pastaIngredientId, "200 g");
            addRecipeIngredients(db, spaghettiCarbonaraId, eggIngredientId, "2");
            addRecipeIngredients(db, spaghettiCarbonaraId, cheeseIngredientId, "100 g");
            addRecipeIngredients(db, spaghettiCarbonaraId, milkIngredientId, "1 tbsp");
        }
    }
    // Method to add a single category entry into category table
    public long addDefaultCategory(SQLiteDatabase db, String name) {
        ContentValues values = new ContentValues();
        values.put(COL_CATEGORY_NAME, name);
        return db.insert(CATEGORY_TABLE, null, values);
    }
    // Method to add a single default or user input ingredient entry into ingredients table
    public long addIngredient(SQLiteDatabase db, String name, long categoryId) {
        ContentValues values = new ContentValues();
        values.put(COL_INGREDIENT_NAME, name);
        values.put(COL_CATEGORY_ID, categoryId);
        return db.insert(INGREDIENTS_TABLE, null, values);
    }
    // Method to add a single default or user created recipe entry to database
    public long addRecipe(SQLiteDatabase db, long userId, String name, String instructions, String imagePath) {
        ContentValues values = new ContentValues();
        values.put(COL_USER_ID, userId);
        values.put(COL_RECIPE_NAME, name);
        values.put(COL_INSTRUCTIONS, instructions);
        values.put(COL_RECIPE_IMAGE_PATH, imagePath);
        return db.insert(RECIPES_TABLE, null, values);
    }
    // Method to add a single ingredient for a specific recipe into join
    public long addRecipeIngredients(SQLiteDatabase db, long recipeId, long ingredientId, String quantity) {
        ContentValues values = new ContentValues();
        values.put(COL_RECIPE_ID, recipeId);
        values.put(COL_INGREDIENT_ID, ingredientId);
        values.put(COL_QUANTITY, quantity);
        return db.insert(RECIPE_INGREDIENTS_TABLE, null, values);
    }

    // Method to add complete recipe combining recipe and ingredients for the recipe into the database
    public long saveCompleteRecipe(long userId, String recipeName, String instructions, String imageUri, List<IngredientForRecipe> ingredients) {
        SQLiteDatabase db = this.getWritableDatabase();
        long recipeId = -1;

        // Adding recipe
        recipeId = addRecipe(db, userId, recipeName, instructions, imageUri);
        if (recipeId == -1) {
            db.close();
            return -1;
        }

        // Adding ingredients for recipe
        boolean allIngredientsAdded = true;
        for (IngredientForRecipe ingredient : ingredients) {
            long result = addRecipeIngredients(db, recipeId, ingredient.getId(), ingredient.getQuantity());
            if (result == -1) {
                allIngredientsAdded = false;
                break;
            }
        }

        db.close();
        return allIngredientsAdded ? recipeId : -1;
    }
    // Method to get all default recipes and recipes created by current user from the database
    public List<RecipeItem> getAllRecipes(long currentUserId) {
        List<RecipeItem> recipeList = new ArrayList<>(); // Creating a list to hold recipes retrieved from database
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;

        // SQL query to filter recipes into default and current user
        String query = "SELECT * FROM recipesTB WHERE user_id = ? OR user_id = ?";
        String[] selectionArgs = new String[]{
                String.valueOf(DEFAULT_USER_ID),
                String.valueOf(currentUserId)
        };
        cursor = db.rawQuery(query, selectionArgs); // Storing results of query in cursor variable
        // Method to move cursor to the next row in result set
        if (cursor.moveToFirst()) {
            do {
                long recipeId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_RECIPE_ID));
                long userId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_RECIPE_NAME));
                String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(COL_RECIPE_IMAGE_PATH));
                recipeList.add(new RecipeItem(recipeId, userId, name, imagePath)); // Adding recipe values retrieved from database using cursor into recipe list
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return recipeList;
    }
    // Method to get recipes in user meal plan
    public List<RecipeItem> getMealPlanRecipes(long currentUserId) {
        List<RecipeItem> mealPlanRecipeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor mealPlanCursor;

        // SQL query to get recipes in user meal plan
        String query = "SELECT r.recipe_id, r.user_id, r.recipe_name, r.recipe_image FROM mealPlanTB mp JOIN recipesTB r ON mp.recipe_id = r.recipe_id WHERE mp.user_id = ?";
        String[] selectionArgs = new String[]{String.valueOf(currentUserId)};
        mealPlanCursor = db.rawQuery(query, selectionArgs); // Storing results of query in cursor variable
        // Method to move mealPlanCursor to the next row in result set
        if (mealPlanCursor.moveToFirst()) {
            do {
                long recipeId = mealPlanCursor.getLong(mealPlanCursor.getColumnIndexOrThrow(COL_RECIPE_ID));
                long userId = mealPlanCursor.getLong(mealPlanCursor.getColumnIndexOrThrow(COL_USER_ID));
                String name = mealPlanCursor.getString(mealPlanCursor.getColumnIndexOrThrow(COL_RECIPE_NAME));
                String imagePath = mealPlanCursor.getString(mealPlanCursor.getColumnIndexOrThrow(COL_RECIPE_IMAGE_PATH));
                mealPlanRecipeList.add(new RecipeItem(recipeId, userId, name, imagePath));
            } while (mealPlanCursor.moveToNext());
        }
        mealPlanCursor.close();
        db.close();
        return mealPlanRecipeList;
    }

    // Method to get complete recipe details
    public RecipeDetails getRecipeDetails(long recipeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        RecipeDetails recipeDetails = null;
        Cursor recipeCursor = null;
        Cursor ingredientsCursor = null;

        try {
            // SQL query to retrieve recipe data from database and storing the results in recipeCursor
            String recipeQuery = "SELECT " + COL_USER_ID + ", " + COL_RECIPE_NAME + ", " +
                    COL_INSTRUCTIONS + ", " + COL_RECIPE_IMAGE_PATH +
                    " FROM " + RECIPES_TABLE +
                    " WHERE " + COL_RECIPE_ID + " = ?";
            recipeCursor = db.rawQuery(recipeQuery, new String[]{String.valueOf(recipeId)});

            if (recipeCursor.moveToFirst()) {
                long userId = recipeCursor.getLong(recipeCursor.getColumnIndexOrThrow(COL_USER_ID));
                String name = recipeCursor.getString(recipeCursor.getColumnIndexOrThrow(COL_RECIPE_NAME));
                String instructions = recipeCursor.getString(recipeCursor.getColumnIndexOrThrow(COL_INSTRUCTIONS));
                String imagePath = recipeCursor.getString(recipeCursor.getColumnIndexOrThrow(COL_RECIPE_IMAGE_PATH));

                // SQL query to retrieve ingredients for recipe and storing the results in ingredientsCursor
                List<IngredientForRecipe> ingredientsList = new ArrayList<>();
                String ingredientsQuery = "SELECT ri." + COL_QUANTITY + ", i." + COL_INGREDIENT_ID + ", i." + COL_INGREDIENT_NAME +
                        " FROM " + RECIPE_INGREDIENTS_TABLE + " ri" +
                        " JOIN " + INGREDIENTS_TABLE + " i ON ri." + COL_INGREDIENT_ID + " = i." + COL_INGREDIENT_ID +
                        " WHERE ri." + COL_RECIPE_ID + " = ?";
                ingredientsCursor = db.rawQuery(ingredientsQuery, new String[]{String.valueOf(recipeId)});

                if (ingredientsCursor.moveToFirst()) {
                    do {
                        long ingredientId = ingredientsCursor.getLong(ingredientsCursor.getColumnIndexOrThrow(COL_INGREDIENT_ID));
                        String ingredientName = ingredientsCursor.getString(ingredientsCursor.getColumnIndexOrThrow(COL_INGREDIENT_NAME));
                        String quantity = ingredientsCursor.getString(ingredientsCursor.getColumnIndexOrThrow(COL_QUANTITY));
                        ingredientsList.add(new IngredientForRecipe(ingredientId, ingredientName, quantity));
                    } while (ingredientsCursor.moveToNext());
                }

                recipeDetails = new RecipeDetails(recipeId, userId, name, imagePath, instructions, ingredientsList);
            }
        } catch (Exception e) {
            Log.e("DBHelper", "Error getting recipe details for ID " + recipeId + ": " + e.getMessage());
            recipeDetails = null;
        } finally {
            if (recipeCursor != null) {
                recipeCursor.close();
            }
            if (ingredientsCursor != null) {
                ingredientsCursor.close();
            }
            db.close();
        }
        return recipeDetails;
    }
    // Method to add recipe to meal plan
    public boolean addRecipeToMealPlan (long userId, long recipeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_ID, userId);
        values.put(COL_RECIPE_ID, recipeId);
        long result = db.insert(MEAL_PLAN_TABLE, null, values);
        db.close();
        return result != -1;
    }
    // Method to remove recipe from meal plan
    public boolean removeRecipeFromMealPlan (long userId, long recipeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COL_USER_ID + " = ? AND " + COL_RECIPE_ID + " = ?";
        String[] whereArgs = {String.valueOf(userId), String.valueOf(recipeId)};
        long result = db.delete(MEAL_PLAN_TABLE, whereClause, whereArgs);
        db.close();
        return result != -1;
    }
    // Method to get categoryId for ingredients in the recipe
    public long getCategoryId(long ingredientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        long categoryId = -1;

        String[] columns = {COL_CATEGORY_ID};
        String selection = COL_INGREDIENT_ID + " = ?";
        String[] selectionArgs = {String.valueOf(ingredientId)};

        Cursor categoryCursor = db.query(INGREDIENTS_TABLE, columns, selection, selectionArgs, null, null, null);

        if (categoryCursor.moveToFirst()) {
            categoryId = categoryCursor.getLong(categoryCursor.getColumnIndexOrThrow(COL_CATEGORY_ID));
        }
        categoryCursor.close();
        db.close();
        return categoryId;
    }
    // Method to clear user's existing grocery list to generate new when meal plan changes
    public boolean clearGroceryList(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        long results = db.delete(GROCERY_LIST_TABLE, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return results != -1;
    }
    // Method to add ingredient to grocery list
//    public long addGroceryIngredient(long userId, long ingredientId, String itemName, String quantity, long categoryId, int isPurchased) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put(COL_USER_ID, userId);
//        values.put(COL_INGREDIENT_ID, ingredientId);
//        values.put(COL_INGREDIENT_NAME, itemName);
//        values.put(COL_QUANTITY, quantity);
//        values.put(COL_CATEGORY_ID, categoryId);
//        values.put(COL_IS_PURCHASED, isPurchased);
//        long result = db.insert(GROCERY_LIST_TABLE, null, values);
//        db.close();
//        return result;
//    }
    public boolean addGroceryIngredient(IngredientForGroceryList item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_USER_ID, item.getUserId());
        values.put(COL_INGREDIENT_ID, item.getIngredientId());
        values.put(COL_RECIPE_ID, item.getRecipeId());
        values.put(COL_INGREDIENT_NAME, item.getItemName());
        values.put(COL_QUANTITY, item.getQuantity());
        values.put(COL_CATEGORY_ID, item.getCategoryId());
        values.put(COL_IS_PURCHASED, item.getIsPurchased());

        long result = db.insert(GROCERY_LIST_TABLE, null, values);
        return result != -1;
    }
    public List<IngredientForGroceryList> getGroceryList(long userId) {
        List<IngredientForGroceryList> groceryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // SQL query to get category name and storing it in cursor
        String query = "SELECT gl.*, c.category_name FROM groceryListTb gl JOIN categoryTb c ON gl.category_id = c.category_id WHERE gl.user_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                long groceryListId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_GROCERY_LIST_ID));
                long currentUserId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
                long ingredientId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_INGREDIENT_ID));
                long recipeId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_RECIPE_ID));
                String itemName = cursor.getString(cursor.getColumnIndexOrThrow(COL_INGREDIENT_NAME));
                String quantity = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUANTITY));
                long categoryId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CATEGORY_ID));
                String categoryName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY_NAME));
                int isPurchased = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_PURCHASED));

                groceryList.add(new IngredientForGroceryList(groceryListId, currentUserId, ingredientId,recipeId,
                        itemName, quantity, categoryId, categoryName, isPurchased));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return groceryList;
    }
    // Method to update isPurchased status of grocery ingredient
    public boolean updateGroceryIngredientStatus(long groceryListId, int isPurchased) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_PURCHASED, isPurchased);

        long result = db.update(GROCERY_LIST_TABLE, values, COL_GROCERY_LIST_ID + " = ?", new String[]{String.valueOf(groceryListId)});
        db.close();
        return result != -1;
    }
    // Method to remove ingredient from grocery list
    public boolean removeIngredientFromGrocery (long groceryListId) {
        SQLiteDatabase db = this.getWritableDatabase();
        long results = db.delete(GROCERY_LIST_TABLE, COL_GROCERY_LIST_ID + " = ?", new String[]{String.valueOf(groceryListId)});
        db.close();
        return results != -1;
    }

    public boolean removeAllIngredientsFromGroceryByRecipeId (long recipeId,long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COL_RECIPE_ID + " = ? AND " + COL_USER_ID + " = ?";
        String[] whereArgs = {String.valueOf(recipeId), String.valueOf(userId)};
        long results = db.delete(GROCERY_LIST_TABLE, whereClause, whereArgs);
        db.close();
        return results != -1;
    }
    // Method to update ingredient from grocery list when user edits it
    public boolean updateGroceryIngredient(long ingredientId, String newItemName, String newQuantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_INGREDIENT_NAME, newItemName);
        values.put(COL_QUANTITY, newQuantity);
        long results = db.update(GROCERY_LIST_TABLE, values, COL_GROCERY_LIST_ID + " = ?", new String[]{String.valueOf(ingredientId)});
        db.close();
        return results != -1;
    }
    public String getCategoryName(long categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_CATEGORY_NAME + " FROM " + CATEGORY_TABLE +
                " WHERE " + COL_CATEGORY_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId)});

        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }
}