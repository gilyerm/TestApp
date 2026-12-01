package com.example.testapp.screens.addcart;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.testapp.R;
import com.example.testapp.adapters.FoodsAdapter;
import com.example.testapp.core.BaseFragment;
import com.example.testapp.models.Food;
import com.example.testapp.utils.SharedPreferencesUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import androidx.lifecycle.Observer;
import android.widget.AdapterView;

/**
 * AddCartFragment provides a user interface for creating a new cart.
 * Users can select foods, add them to the cart, and name the cart.
 */
public class AddCartFragment extends BaseFragment<AddCartViewModel> {
    private AutoCompleteTextView foodSelector;
    private Button createCartButton;
    private FloatingActionButton addButton;
    private EditText etCartName;
    private ArrayAdapter<Food> foodDropdownAdapter;
    private FoodsAdapter foodsAdapter;
    private Food _selectedFood;
    private List<Food> allFoods;

    /**
     * Creates a new instance of AddCartFragment.
     *
     * @return A new instance of AddCartFragment.
     */
    public static AddCartFragment newInstance() {
        return new AddCartFragment();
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
        return inflater.inflate(R.layout.fragment_add_cart, container, false);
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
        addButton = view.findViewById(R.id.btn_add_cart);
        createCartButton = view.findViewById(R.id.btn_create_add_cart);
        etCartName = view.findViewById(R.id.edit_text_cart_name);
        foodSelector = view.findViewById(R.id.autocomplete_food_selector);
        RecyclerView selectedFoodsRecyclerView = view.findViewById(R.id.recycler_view_selected_foods);
        foodsAdapter = new FoodsAdapter();
        selectedFoodsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        selectedFoodsRecyclerView.setAdapter(foodsAdapter);
        allFoods = new ArrayList<>();
        foodDropdownAdapter = new ArrayAdapter<Food>(requireContext(), android.R.layout.simple_dropdown_item_1line, allFoods) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                Food food = getItem(position);
                if (food != null && view instanceof TextView) {
                    ((TextView) view).setText(formatFood(food));
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                Food food = getItem(position);
                if (food != null && view instanceof TextView) {
                    ((TextView) view).setText(formatFood(food));
                }
                return view;
            }
        };
        foodSelector.setAdapter(foodDropdownAdapter);
        foodSelector.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
                Food selectedFood = (Food) parent.getItemAtPosition(position);
                if (selectedFood != null) {
                    Log.d(TAG, "Selected food: " + selectedFood.getName());
                    _selectedFood = selectedFood;
                    foodSelector.setText(selectedFood.getName(), false);
                }
            }
        });
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (_selectedFood != null) {
                    Log.d(TAG, "Adding food to cart: " + _selectedFood.getName());
                    viewModel.addSelectedFood(_selectedFood);
                }
            }
        });
        createCartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createCart();
            }
        });
        viewModel = getViewModel(AddCartViewModel.class);
        viewModel.foods.observe(getViewLifecycleOwner(), new Observer<List<Food>>() {
            @Override
            public void onChanged(List<Food> foods) {
                Log.d(TAG, "Loaded " + foods.size() + " foods");
                allFoods.clear();
                allFoods.addAll(foods);
                foodDropdownAdapter.notifyDataSetChanged();
                if (!foods.isEmpty()) {
                    _selectedFood = foods.get(0);
                    foodSelector.setText(foods.get(0).getName(), false);
                }
            }
        });
        viewModel.selectedFoods.observe(getViewLifecycleOwner(), new Observer<List<Food>>() {
            @Override
            public void onChanged(List<Food> foods) {
                foodsAdapter.setFoods(foods);
            }
        });
        viewModel.cartCreated.observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                if (success) {
                    Log.d(TAG, "Cart created");
                    etCartName.setText("");
                    Toast.makeText(requireContext(), "Cart created successfully", Toast.LENGTH_SHORT).show();
                    navigationHost.goBack();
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
     * @return the title string for the Add Cart screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "Add Cart";
    }

    /**
     * Formats a food for the dropdown, e.g. "Pizza - $12.50".
     *
     * @param food the food to format
     * @return the name and price of the food
     */
    @NonNull
    private String formatFood(@NonNull Food food) {
        return food.getName() + " - " + String.format(Locale.getDefault(), "$%.2f", food.getPrice());
    }

    /**
     * Creates a cart with the entered name for the current user via the ViewModel.
     */
    private void createCart() {
        String cartName = etCartName.getText().toString().trim();
        String userId = SharedPreferencesUtil.getUserId(requireContext());
        Log.d(TAG, "Creating cart '" + cartName + "' for user " + userId);
        viewModel.createCart(cartName, userId);
    }
}
