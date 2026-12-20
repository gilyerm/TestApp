package com.example.testapp.services.impl.firestore;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.testapp.models.User;
import com.example.testapp.services.IUserService;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.QuerySnapshot;

/// Cloud Firestore implementation of {@link IUserService}.
/// Inherits generic CRUD operations from {@link BaseFirestoreService} for the "users" collection.
/// Provides optimized server-side queries for user authentication and email verification.
/// @see IUserService
/// @see BaseFirestoreService
public class UserFirestoreServiceImpl extends BaseFirestoreService<User> implements IUserService {

    public UserFirestoreServiceImpl() {
        super("users", User.class);
    }

    /// {@inheritDoc}
    /// Executes a server-side indexed query matching email and password.
    @Override
    public void getUserByEmailAndPassword(@NonNull String email, @NonNull String password, @NonNull DatabaseCallback<User> callback) {
        getCollectionReference()
                .whereEqualTo("email", email)
                .whereEqualTo("password", password)
                .limit(1)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        if (querySnapshot.isEmpty()) {
                            callback.onCompleted(null);
                        } else {
                            User user = querySnapshot.getDocuments().get(0).toObject(User.class);
                            callback.onCompleted(user);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error finding user by email and password", e);
                        callback.onFailed(e);
                    }
                });
    }

    /// {@inheritDoc}
    /// Executes a server-side query to check if any document has the specified email.
    @Override
    public void checkIfEmailExists(@NonNull String email, @NonNull DatabaseCallback<Boolean> callback) {
        getCollectionReference()
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        callback.onCompleted(!querySnapshot.isEmpty());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error checking if email exists", e);
                        callback.onFailed(e);
                    }
                });
    }
}
