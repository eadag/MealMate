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

    // Constructor used when un-parceling an object
    protected RecipeItem(Parcel in) {
        recipeId = in.readLong();
        userId = in.readLong();
        name = in.readString();
        imagePath = in.readString();
    }

    // This CREATOR field is required for Parcelable. It's used to generate instances of your Parcelable class from a Parcel.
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

    // Describe the kinds of special objects contained in this Parcelable instance.
    // Usually return 0 unless you have file descriptors or other special objects.
    @Override
    public int describeContents() {
        return 0;
    }

    // Flatten this object in to a Parcel. This is where you write your object's data to the Parcel.
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(recipeId);
        dest.writeLong(userId);
        dest.writeString(name);
        dest.writeString(imagePath);
    }
}
