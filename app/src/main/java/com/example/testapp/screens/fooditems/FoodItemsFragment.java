package com.example.testapp.screens.fooditems;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.testapp.R;
import com.example.testapp.adapters.FoodsAdapter;
import com.example.testapp.core.BaseFragment;
import androidx.lifecycle.Observer;
import java.util.List;
import com.example.testapp.models.Food;

/**
 * FoodItemsFragment displays a list of all available food items.
 */
public class FoodItemsFragment extends BaseFragment<FoodItemsViewModel> {
    private RecyclerView recyclerView;
    private FoodsAdapter foodsAdapter;

    /**
     * Creates a new instance of FoodItemsFragment.
     *
     * @return A new instance of FoodItemsFragment.
     */
    public static FoodItemsFragment newInstance() {
        return new FoodItemsFragment();
    }

    /**
     * Called to have the fragment instantiate its user interface view.
     *
     * @param inflater           The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container          If non-null, this is the parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     * @return Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_food_items, container, false);
    }

    /**
     * Called immediately after onCreateView() has returned, but before any saved state has been restored in to the view.
     *
     * @param view               The View returned by onCreateView().
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state as given here.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = getViewModel(FoodItemsViewModel.class);
        setupRecyclerView(view);
        viewModel.getFoods().observe(getViewLifecycleOwner(), new Observer<List<Food>>() {
            @Override
            public void onChanged(List<Food> foods) {
                if (foods != null) {
                    Log.d(TAG, "Loaded " + foods.size() + " foods");
                    foodsAdapter.setFoods(foods);
                }
            }
        });
        viewModel.getError().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message == null) return;
                viewModel.clearError(); // show each error only once
                Log.e(TAG, message);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.loadFoods();
    }

    /**
     * Returns the title of the fragment.
     *
     * @return the title string for the Food Items screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "Food Items";
    }

    /**
     * Sets up the RecyclerView for displaying food items.
     *
     * @param view The root view of the fragment containing the RecyclerView.
     */
    private void setupRecyclerView(View view) {
        recyclerView = view.findViewById(R.id.recycler_view_foods);
        foodsAdapter = new FoodsAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(foodsAdapter);
    }
}
