package com.example.testapp.screens.cartdetail;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.testapp.R;
import com.example.testapp.adapters.FoodsAdapter;
import com.example.testapp.core.BaseFragment;
import com.example.testapp.models.Cart;
import com.example.testapp.models.Food;
import androidx.lifecycle.Observer;
import java.util.List;
import java.util.Locale;

/**
 * CartDetailFragment displays the details of a specific cart.
 * It shows the title, total items, total price, and the list of food items in the cart.
 */
public class CartDetailFragment extends BaseFragment<CartDetailViewModel> {
    private static final String ARG_CART_ID = "cart_id";

    private TextView tvCartTitle;
    private TextView tvCartTotalAmount, tvCartTotalPrice;
    private RecyclerView rvCartItems;
    private ProgressBar progressBar;

    /**
     * Creates a new instance of CartDetailFragment for a specific cart.
     *
     * @param cartId The ID of the cart.
     * @return A new instance of CartDetailFragment.
     */
    public static CartDetailFragment newInstance(String cartId) {
        CartDetailFragment fragment = new CartDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CART_ID, cartId);
        fragment.setArguments(args);
        return fragment;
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
        return inflater.inflate(R.layout.fragment_cart_detail, container, false);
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
        tvCartTitle = view.findViewById(R.id.tv_cart_title);
        tvCartTotalAmount = view.findViewById(R.id.tv_cart_total_items);
        tvCartTotalPrice = view.findViewById(R.id.tv_cart_total_price);
        rvCartItems = view.findViewById(R.id.rv_cart_items);
        rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        progressBar = view.findViewById(R.id.cart_detail_progress_bar);
        viewModel = getViewModel(CartDetailViewModel.class);
        Bundle args = getArguments();
        String cartId = args != null ? args.getString(ARG_CART_ID) : null;
        if (cartId == null) {
            Log.e(TAG, "Missing cart_id argument");
            Toast.makeText(requireContext(), "Cart ID not found", Toast.LENGTH_SHORT).show();
            navigationHost.goBack();
            return;
        }
        viewModel.cart.observe(getViewLifecycleOwner(), this::setCartView);
        viewModel.foods.observe(getViewLifecycleOwner(), this::setFoodsView);
        viewModel.isLoading.observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                rvCartItems.setVisibility(isLoading ? View.GONE : View.VISIBLE);
            }
        });
        viewModel.getError().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message == null) return;
                viewModel.clearError(); // show each error only once
                Log.e(TAG, message);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                navigationHost.goBack();
            }
        });
        Log.d(TAG, "Loading cart " + cartId);
        viewModel.loadCart(cartId);
    }

    /**
     * Returns the title of the fragment.
     *
     * @return the title string for the Cart Details screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "Cart Details";
    }

    /**
     * Populates the views with the cart's data.
     *
     * @param cart The Cart object containing the details to display.
     */
    private void setCartView(Cart cart) {
        if (cart == null) return;
        tvCartTitle.setText(cart.getTitle());
    }

    /**
     * Shows the cart's foods, their count and total price.
     *
     * @param foods the cart's foods, each repeated by its quantity
     */
    private void setFoodsView(List<Food> foods) {
        if (foods == null) return;
        Log.d(TAG, "Cart loaded: " + foods.size() + " items");
        double totalPrice = 0;
        for (Food food : foods) {
            totalPrice += food.getPrice();
        }
        tvCartTotalAmount.setText(String.valueOf(foods.size()));
        tvCartTotalPrice.setText(String.format(Locale.getDefault(), "$%.2f", totalPrice));
        FoodsAdapter foodsAdapter = new FoodsAdapter();
        foodsAdapter.setFoods(foods);
        rvCartItems.setAdapter(foodsAdapter);
    }
}
