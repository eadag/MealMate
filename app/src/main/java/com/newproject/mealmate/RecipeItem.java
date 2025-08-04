package com.newproject.mealmate;

import android.os.Parcel;
import android.os.Parcelable;

// Model class that represents a single recipe item
public class RecipeItem implements Parcelable {
    public long recipeId;
    public long userId;
    public String name;
    public String imagePath;
    public RecipeItem(long recipeId, long userId, String name, String imagePath) {
        this.recipeId = recipeId;
        this.userId = userId;
        this.name = name;
        this.imagePath = imagePath;
    }
    protected RecipeItem(Parcel in) {
        recipeId = in.readLong();
        userId = in.readLong();
        name = in.readString();
        imagePath = in.readString();
    }
    public static final Creator<RecipeItem> CREATOR = new Creator<RecipeItem>() {
        @Override
        public RecipeItem createFromParcel(Parcel in) {
            return new RecipeItem(in);
        }

        @Override
        public RecipeItem[] newArray(int size) {
            return new RecipeItem[size];
        }
    };
    @Override
    public int describeContents() {
        return 0;
    }
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(recipeId);
        dest.writeLong(userId);
        dest.writeString(name);
        dest.writeString(imagePath);
    }
}
