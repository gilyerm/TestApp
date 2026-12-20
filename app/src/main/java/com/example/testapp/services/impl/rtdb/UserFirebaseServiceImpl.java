package com.example.testapp.services.impl.rtdb;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.testapp.models.User;
import com.example.testapp.services.IUserService;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;

import java.util.Objects;

/// Firebase Realtime Database implementation of {@link IUserService}.
/// Inherits all CRUD operations from {@link BaseFirebaseService} for the "users" table.
/// Adds user-specific operations: login lookup and email existence check using server-side queries.
/// @see IUserService
/// @see BaseFirebaseService
public class UserFirebaseServiceImpl extends BaseFirebaseService<User> implements IUserService {

    public UserFirebaseServiceImpl() { super("users", User.class); }

    /// {@inheritDoc}
    /// Queries the user table by email on the server and checks the password.
    @Override
    public void getUserByEmailAndPassword(@NonNull String email, @NonNull String password, @NonNull DatabaseCallback<User> callback) {
        getTableReference()
                .orderByChild("email")
                .equalTo(email)
                .limitToFirst(1)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DataSnapshot> task) {
                        if (!task.isSuccessful()) {
                            Log.e(TAG, "Error finding user by email and password", task.getException());
                            callback.onFailed(task.getException());
                            return;
                        }
                        DataSnapshot snapshot = task.getResult();
                        if (snapshot != null && snapshot.exists()) {
                            for (DataSnapshot child : snapshot.getChildren()) {
                                User user = child.getValue(User.class);
                                if (user != null && Objects.equals(user.getPassword(), password)) {
                                    callback.onCompleted(user);
                                    return;
                                }
                            }
                        }
                        callback.onCompleted(null);
                    }
                });
    }

    /// {@inheritDoc}
    /// Queries the user table on the server to check if any user has the given email.
    @Override
    public void checkIfEmailExists(@NonNull String email, @NonNull DatabaseCallback<Boolean> callback) {
        getTableReference()
                .orderByChild("email")
                .equalTo(email)
                .limitToFirst(1)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DataSnapshot> task) {
                        if (!task.isSuccessful()) {
                            Log.e(TAG, "Error checking if email exists", task.getException());
                            callback.onFailed(task.getException());
                            return;
                        }
                        DataSnapshot snapshot = task.getResult();
                        callback.onCompleted(snapshot != null && snapshot.exists() && snapshot.hasChildren());
                    }
                });
    }
}
