package com.example.testapp.models;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/// A shopping cart owned by one user.
/// Holds only food IDs and how many of each, e.g. {@code {"pizzaId": 2, "colaId": 1}}.
/// A screen that needs the foods loads them with {@code getFoodService().getByIds(cart.getFoodAmounts().keySet(), ...)}.
/// Two carts are equal if they have the same ID.
/// @see com.example.testapp.services.ICartService
public class Cart implements Serializable, Identifiable {

    /// unique ID of the cart
    private String id;

    /// name of the cart, chosen by the user
    private String title;

    /// food ID → amount in the cart (always at least 1); never null
    private final Map<String, Integer> foodAmounts;

    /// the user ID of the cart owner
    private String uid;

    /// Empty constructor, required by Firebase to convert documents to objects.
    public Cart() {
        foodAmounts = new HashMap<>();
    }

    /// @param id    unique ID of the cart
    /// @param title name of the cart
    /// @param foods foods in the cart; null means empty
    /// @param uid   user ID of the cart owner
    public Cart(String id, String title, Collection<Food> foods, String uid) {
        this.id = id;
        this.title = title;
        this.foodAmounts = new HashMap<>();
        this.uid = uid;
        if (foods != null) {
            addFoods(foods);
        }
    }

    /// @return unique ID of the cart
    public String getId() {
        return id;
    }

    /// @param id unique ID of the cart
    public void setId(String id) {
        this.id = id;
    }

    /// @return name of the cart
    public String getTitle() {
        return title;
    }

    /// @param title name of the cart
    public void setTitle(String title) {
        this.title = title;
    }

    /// Add one unit of a food.
    /// @param food the food to add
    public void addFood(Food food) {
        foodAmounts.merge(food.getId(), 1, Integer::sum);
    }

    /// Add several foods.
    /// @param foods the foods to add
    public void addFoods(Collection<Food> foods) {
        for (Food food : foods) {
            addFood(food);
        }
    }

    /// Remove one unit of a food; the food leaves the cart when its amount reaches 0.
    /// @param food the food to remove
    /// @return true if the food was in the cart
    public boolean removeFood(Food food) {
        Integer amount = foodAmounts.get(food.getId());
        if (amount == null) {
            return false;
        }
        if (amount <= 1) {
            foodAmounts.remove(food.getId());
        } else {
            foodAmounts.put(food.getId(), amount - 1);
        }
        return true;
    }

    /// @return food ID → amount (the live map, not a copy)
    public Map<String, Integer> getFoodAmounts() {
        return foodAmounts;
    }

    /// Replace all amounts. Used by Firebase when loading the cart.
    /// @param foodAmounts food ID → amount; null empties the cart
    public void setFoodAmounts(Map<String, Integer> foodAmounts) {
        this.foodAmounts.clear();
        if (foodAmounts != null) {
            this.foodAmounts.putAll(foodAmounts);
        }
    }

    /// Total number of units, e.g. 3 for two pizzas and one cola.
    /// `@Exclude` keeps it out of the database (Firestore and Realtime Database each have their own annotation):
    /// Firebase saves every public `getX()` as a field, and this value is computed from {@link #foodAmounts},
    /// so a saved copy could only go stale.
    /// @return the sum of all amounts
    @com.google.firebase.firestore.Exclude
    @com.google.firebase.database.Exclude
    public int getItemCount() {
        int count = 0;
        for (int amount : foodAmounts.values()) {
            count += amount;
        }
        return count;
    }

    /// @return user ID of the cart owner
    public String getUid() {
        return uid;
    }

    /// @param uid user ID of the cart owner
    public void setUid(String uid) {
        this.uid = uid;
    }

    /// @return the cart's fields, for logging
    @NonNull
    @Override
    public String toString() {
        return "Cart{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", foodAmounts=" + foodAmounts +
                ", uid='" + uid + '\'' +
                '}';
    }

    /// Two carts are equal if they have the same ID.
    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;

        Cart cart = (Cart) object;
        return Objects.equals(id, cart.id);
    }

    /// @return hash of the ID, matching {@link #equals(Object)}
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
