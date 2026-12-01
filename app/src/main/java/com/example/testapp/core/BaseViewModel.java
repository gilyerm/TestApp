package com.example.testapp.core;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.testapp.services.DatabaseService;
import com.example.testapp.services.IDatabaseService;

/**
 * Base class for every screen ViewModel. Gives subclasses the shared {@link IDatabaseService}
 * and one error {@link LiveData} that every screen observes the same way.
 */
public abstract class BaseViewModel extends ViewModel {

    /**
     * The shared database service used for database operations.
     */
    protected final IDatabaseService databaseService = DatabaseService.getInstance();

    /**
     * The latest error message, or null when there is none.
     */
    private final MutableLiveData<String> error = new MutableLiveData<>();

    /**
     * Returns the latest error message, or null.
     * Observers call {@link #clearError()} after showing it, so it is shown only once.
     *
     * @return the error LiveData
     */
    public LiveData<String> getError() {
        return error;
    }

    /**
     * Clears the current error. Call it from the main thread after the error was shown.
     */
    public void clearError() {
        error.setValue(null);
    }

    /**
     * Publishes an error. Safe to call from any thread (database callbacks included).
     *
     * @param message the message to show, e.g. {@code "Invalid email or password"}
     */
    protected void postError(String message) {
        error.postValue(message);
    }
}
