package com.example.testapp.services.impl.firestore;

import com.example.testapp.models.Food;
import com.example.testapp.services.IFoodService;

/// Cloud Firestore implementation of {@link IFoodService}.
/// Inherits all CRUD operations from {@link BaseFirestoreService} for the "foods" collection.
/// @see IFoodService
/// @see BaseFirestoreService
public class FoodFirestoreServiceImpl extends BaseFirestoreService<Food> implements IFoodService {

    public FoodFirestoreServiceImpl() {
        super("foods", Food.class);
    }
}
