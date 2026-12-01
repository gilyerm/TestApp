package com.example.testapp.screens.mycarts;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.testapp.core.BaseViewModel;
import com.example.testapp.models.Cart;
import com.example.testapp.services.ICrudService.DatabaseCallback;
import java.util.List;

/**
 * ViewModel for viewing the user's carts.
 */
public class MyCartsViewModel extends BaseViewModel {
    private final MutableLiveData<List<Cart>> _carts = new MutableLiveData<>();

    /**
     * LiveData containing the user's list of carts.
     */
    public LiveData<List<Cart>> carts = _carts;
    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>();

    /**
     * LiveData indicating whether carts are currently loading.
     */
    public LiveData<Boolean> isLoading = _isLoading;
    /**
     * Loads the carts associated with the specified user.
     *
     * @param userId the ID of the user whose carts should be loaded
     */
    public void loadCarts(String userId) {
        _isLoading.setValue(true);
        databaseService.getCartService().getUserCartList(userId, new DatabaseCallback<List<Cart>>() {
            @Override
            public void onCompleted(List<Cart> carts) {
                _carts.postValue(carts);
                _isLoading.postValue(false);
            }

            @Override
            public void onFailed(Exception e) {
                postError("Failed to load carts");
                _isLoading.postValue(false);
            }
        });
    }
}
