package com.example.testapp.screens.cartdetail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.testapp.core.BaseViewModel;
import com.example.testapp.models.Cart;
import com.example.testapp.models.Food;
import com.example.testapp.services.ICrudService.DatabaseCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for viewing the details of a specific cart.
 */
public class CartDetailViewModel extends BaseViewModel {
    private final MutableLiveData<Cart> _cart = new MutableLiveData<>();

    /**
     * LiveData containing the details of the cart.
     */
    public LiveData<Cart> cart = _cart;
    private final MutableLiveData<List<Food>> _foods = new MutableLiveData<>();

    /**
     * LiveData containing the cart's foods, each repeated by its quantity.
     */
    public LiveData<List<Food>> foods = _foods;
    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>();

    /**
     * LiveData indicating whether the cart details are currently loading.
     */
    public LiveData<Boolean> isLoading = _isLoading;
    /**
     * Loads a cart and then its foods (the cart saves only food IDs).
     *
     * @param cartId the ID of the cart to load
     */
    public void loadCart(String cartId) {
        _isLoading.setValue(true);
        databaseService.getCartService().getById(cartId, new DatabaseCallback<Cart>() {
            @Override
            public void onCompleted(Cart cart) {
                if (cart == null) {
                    postError("Cart not found");
                    _isLoading.postValue(false);
                    return;
                }
                loadFoods(cart);
            }

            @Override
            public void onFailed(Exception e) {
                postError("Failed to load cart");
                _isLoading.postValue(false);
            }
        });
    }

    /**
     * Joins the cart with the foods table: turns each food ID into its food.
     * IDs of deleted foods are skipped.
     *
     * @param cart the loaded cart
     */
    private void loadFoods(Cart cart) {
        Map<String, Integer> amounts = cart.getFoodAmounts();
        databaseService.getFoodService().getByIds(amounts.keySet(), new DatabaseCallback<List<Food>>() {
            @Override
            public void onCompleted(List<Food> cartFoods) {
                // repeat each food by its amount: FoodsAdapter takes a flat list
                List<Food> foods = new ArrayList<>();
                for (Food food : cartFoods) {
                    Integer amount = amounts.get(food.getId());
                    for (int i = 0; amount != null && i < amount; i++) {
                        foods.add(food);
                    }
                }
                _foods.postValue(foods);
                _cart.postValue(cart);
                _isLoading.postValue(false);
            }

            @Override
            public void onFailed(Exception e) {
                postError("Failed to load cart items");
                _isLoading.postValue(false);
            }
        });
    }
}
