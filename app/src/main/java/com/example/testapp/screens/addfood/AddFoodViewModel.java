package com.example.testapp.screens.addfood;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.testapp.core.BaseViewModel;
import com.example.testapp.models.Food;
import com.example.testapp.services.ICrudService.DatabaseCallback;

/**
 * ViewModel for adding new food items.
 */
public class AddFoodViewModel extends BaseViewModel {
    private final MutableLiveData<Boolean> foodAddedSuccessfully = new MutableLiveData<>();
    /**
     * Gets the LiveData indicating if the food was added successfully.
     *
     * @return the LiveData with the success status
     */
    public LiveData<Boolean> getFoodAddedSuccessfully() {
        return foodAddedSuccessfully;
    }

    /**
     * Resets the "food added" flag after the screen handled it, so it is handled only once.
     */
    public void clearFoodAdded() {
        foodAddedSuccessfully.setValue(false);
    }

    /**
     * Adds a new food item to the database.
     *
     * @param name        the name of the food item
     * @param price       the price of the food item
     * @param imageBase64 the base64 encoded image string of the food item
     */
    public void addFood(String name, double price, String imageBase64) {
        String id = databaseService.getFoodService().generateId();
        Food food = new Food(id, name, price, imageBase64);
        databaseService.getFoodService().create(food, new DatabaseCallback<Void>() {
            @Override
            public void onCompleted(Void object) {
                foodAddedSuccessfully.postValue(true);
            }

            @Override
            public void onFailed(Exception e) {
                postError("Failed to add food");
            }
        });
    }
}
