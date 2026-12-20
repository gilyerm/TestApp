package com.example.testapp.services;

import androidx.annotation.NonNull;

import com.example.testapp.models.Cart;

import java.util.List;

/// Service interface for cart-specific database operations.
/// Inherits generic CRUD from {@link ICrudService}.
/// @see Cart
public interface ICartService extends ICrudService<Cart> {

    /// Retrieves all carts belonging to a specific user.
    /// @param uid the user ID to filter carts by
    /// @param callback called with the filtered list of carts on success
    void getUserCartList(@NonNull String uid, @NonNull ICrudService.DatabaseCallback<List<Cart>> callback);
}
