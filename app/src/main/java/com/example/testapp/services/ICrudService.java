package com.example.testapp.services;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.testapp.models.Identifiable;

import java.util.Collection;
import java.util.List;
import java.util.function.UnaryOperator;

/// Generic base interface for CRUD operations on a database table.
/// All domain-specific service interfaces extend this.
/// @param <T> the entity type, must implement {@link Identifiable}
/// @see IUserService
/// @see IFoodService
/// @see ICartService
public interface ICrudService<T extends Identifiable> {

    /// Callback interface for asynchronous database operations.
    /// @param <R> the type of the result returned on success
    interface DatabaseCallback<R> {
        /// Called when the operation completes successfully.
        /// @param object the result of the operation (may be null for void operations)
        void onCompleted(R object);

        /// Called when the operation fails.
        /// @param e the exception that caused the failure
        void onFailed(Exception e);
    }

    /// Generates a new unique ID for an entity.
    /// @return a new unique ID string
    String generateId();

    /// Creates a new entity in the database.
    /// @param item the entity to create
    /// @param callback called on completion or failure (nullable)
    void create(@NonNull T item, @Nullable DatabaseCallback<Void> callback);

    /// Retrieves an entity by its ID.
    /// @param id the entity ID
    /// @param callback called with the entity on success, or with an exception on failure
    void getById(@NonNull String id, @NonNull DatabaseCallback<T> callback);

    /// Retrieves the entities with the given IDs.
    /// Each entity is returned once even if its ID repeats; missing IDs are skipped; order is not kept.
    /// @param ids the entity IDs (may be empty or contain repeats)
    /// @param callback called with the found entities on success, or with an exception on failure
    void getByIds(@NonNull Collection<String> ids, @NonNull DatabaseCallback<List<T>> callback);

    /// Retrieves all entities from the table.
    /// @param callback called with the list of entities on success, or with an exception on failure
    void getAll(@NonNull DatabaseCallback<List<T>> callback);

    /// Deletes an entity by its ID.
    /// @param id the entity ID to delete
    /// @param callback called on completion or failure (nullable)
    void delete(@NonNull String id, @Nullable DatabaseCallback<Void> callback);

    /// Updates an entity using a transformation function (transaction-safe).
    /// @param id the entity ID to update
    /// @param function a function that receives the current entity from the db and returns the updated entity
    /// @param callback called on completion or failure (nullable)
    void update(@NonNull String id, @NonNull UnaryOperator<T> function, @Nullable DatabaseCallback<Void> callback);
}
