package com.example.testapp.services.impl.firestore;

import android.util.Log;

import androidx.annotation.Nullable;

import com.example.testapp.models.Identifiable;
import com.example.testapp.services.ICrudService;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.UnaryOperator;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Transaction;
import com.google.firebase.firestore.FirebaseFirestoreException;
import androidx.annotation.NonNull;

/// Generic Cloud Firestore implementation of {@link ICrudService}.
/// Provides all CRUD operations for a given collection and entity type.
/// Subclasses only need to call {@code super(collectionName, clazz)} and add domain-specific queries.
/// Shared CRUD methods are {@code final} to ensure uniform data access.
/// @param <T> the entity type, must implement {@link Identifiable}
/// @see UserFirestoreServiceImpl
/// @see FoodFirestoreServiceImpl
/// @see CartFirestoreServiceImpl
public abstract class BaseFirestoreService<T extends Identifiable> implements ICrudService<T> {

    private static final String TAG = "BaseFirestoreService";
    /// Firestore allows at most 30 values in one {@code whereIn} query.
    private static final int MAX_IDS_PER_QUERY = 30;
    private final FirebaseFirestore db;
    private final CollectionReference collectionReference;
    private final String collectionName;
    private final Class<T> clazz;

    /// Creates a new BaseFirestoreService for the given collection.
    /// @param collectionName the Firestore collection name
    /// @param clazz the entity class, used for Firestore deserialization
    protected BaseFirestoreService(@NotNull String collectionName, @NotNull Class<T> clazz) {
        this.collectionName = collectionName;
        this.clazz = clazz;
        this.db = FirebaseFirestore.getInstance();
        this.collectionReference = db.collection(collectionName);
    }

    // region ICrudService<T> implementation

    /// {@inheritDoc}
    @Override
    public final String generateId() {
        return collectionReference.document().getId();
    }

    /// {@inheritDoc}
    @Override
    public final void create(@NotNull T item, @Nullable DatabaseCallback<Void> callback) {
        collectionReference.document(item.getId())
                .set(item)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        if (callback != null) callback.onCompleted(null);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error creating document in " + collectionName, e);
                        if (callback != null) callback.onFailed(e);
                    }
                });
    }

    /// {@inheritDoc}
    @Override
    public final void getById(@NotNull String id, @NotNull DatabaseCallback<T> callback) {
        collectionReference.document(id)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        if (snapshot.exists()) {
                            callback.onCompleted(snapshot.toObject(clazz));
                        } else {
                            callback.onCompleted(null);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error getting document from " + collectionName, e);
                        callback.onFailed(e);
                    }
                });
    }

    /// {@inheritDoc}
    /// Queries the IDs in groups of {@link #MAX_IDS_PER_QUERY}, in parallel.
    @Override
    public final void getByIds(@NotNull Collection<String> ids, @NotNull DatabaseCallback<List<T>> callback) {
        List<String> uniqueIds = new ArrayList<>(new LinkedHashSet<>(ids));
        List<Task<QuerySnapshot>> queries = new ArrayList<>();
        for (int start = 0; start < uniqueIds.size(); start += MAX_IDS_PER_QUERY) {
            List<String> chunk = uniqueIds.subList(start, Math.min(start + MAX_IDS_PER_QUERY, uniqueIds.size()));
            queries.add(collectionReference.whereIn(FieldPath.documentId(), chunk).get());
        }
        // with no IDs there are no queries, and this succeeds with an empty list
        Tasks.<QuerySnapshot>whenAllSuccess(queries)
                .addOnSuccessListener(new OnSuccessListener<List<QuerySnapshot>>() {
                    @Override
                    public void onSuccess(List<QuerySnapshot> results) {
                        List<T> list = new ArrayList<>();
                        for (QuerySnapshot querySnapshot : results) {
                            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                T item = doc.toObject(clazz);
                                if (item != null) {
                                    list.add(item);
                                }
                            }
                        }
                        callback.onCompleted(list);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error getting documents by IDs from " + collectionName, e);
                        callback.onFailed(e);
                    }
                });
    }

    /// {@inheritDoc}
    @Override
    public final void getAll(@NotNull DatabaseCallback<List<T>> callback) {
        collectionReference.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        List<T> list = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            T item = doc.toObject(clazz);
                            if (item != null) {
                                list.add(item);
                            }
                        }
                        callback.onCompleted(list);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error getting all documents from " + collectionName, e);
                        callback.onFailed(e);
                    }
                });
    }

    /// {@inheritDoc}
    @Override
    public final void delete(@NotNull String id, @Nullable DatabaseCallback<Void> callback) {
        collectionReference.document(id)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        if (callback != null) callback.onCompleted(null);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Error deleting document from " + collectionName, e);
                        if (callback != null) callback.onFailed(e);
                    }
                });
    }

    /// {@inheritDoc}
    @Override
    public void update(@NotNull String id, @NotNull UnaryOperator<T> function, @Nullable DatabaseCallback<Void> callback) {
        DocumentReference docRef = collectionReference.document(id);
        db.runTransaction(new Transaction.Function<T>() {
            @Override
            public T apply(@NonNull Transaction transaction) throws FirebaseFirestoreException {
                DocumentSnapshot snapshot = transaction.get(docRef);
                T current = snapshot.toObject(clazz);
                if (current != null) {
                    T updated = function.apply(current);
                    transaction.set(docRef, updated);
                    return updated;
                }
                return null;
            }
        }).addOnSuccessListener(new OnSuccessListener<T>() {
            @Override
            public void onSuccess(T result) {
                if (callback != null) callback.onCompleted(null);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, "Transaction failed in " + collectionName, e);
                if (callback != null) callback.onFailed(e);
            }
        });
    }

    // endregion

    /// Returns the Firestore collection reference for domain-specific queries.
    /// @return the {@link CollectionReference}
    protected CollectionReference getCollectionReference() {
        return collectionReference;
    }

    /// Returns the collection name this service operates on.
    /// @return the Firestore collection name
    protected String getCollectionName() {
        return collectionName;
    }
}
