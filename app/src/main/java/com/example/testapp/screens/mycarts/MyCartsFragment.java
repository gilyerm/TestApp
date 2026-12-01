package com.example.testapp.screens.mycarts;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.testapp.R;
import com.example.testapp.adapters.CartAdapter;
import com.example.testapp.core.BaseFragment;
import com.example.testapp.utils.SharedPreferencesUtil;
import com.example.testapp.screens.addcart.AddCartFragment;
import com.example.testapp.screens.cartdetail.CartDetailFragment;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import androidx.lifecycle.Observer;
import java.util.List;
import com.example.testapp.models.Cart;

/**
 * MyCartsFragment displays a list of carts created by the currently logged-in user.
 * It provides functionality to view cart details or add a new cart.
 */
public class MyCartsFragment extends BaseFragment<MyCartsViewModel> {
    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private ProgressBar progressBar;
    private LinearLayout emptyStateLayout;
    private ExtendedFloatingActionButton fabAddCart;

    /**
     * Creates a new instance of MyCartsFragment.
     *
     * @return A new instance of MyCartsFragment.
     */
    public static MyCartsFragment newInstance() {
        return new MyCartsFragment();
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
        return inflater.inflate(R.layout.fragment_my_carts, container, false);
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
        recyclerView = view.findViewById(R.id.recycler_view_carts);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        progressBar = view.findViewById(R.id.my_cart_progress_bar);
        emptyStateLayout = view.findViewById(R.id.empty_state);
        fabAddCart = view.findViewById(R.id.fab_add_cart);
        fabAddCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigationHost.navigateTo(AddCartFragment.newInstance(), true);
            }
        });
        cartAdapter = new CartAdapter(new CartAdapter.CartClickListener() {
            @Override
            public void onCartClick(Cart cart) {
                Log.d(TAG, "Cart clicked: " + cart.getId());
                navigationHost.navigateTo(CartDetailFragment.newInstance(cart.getId()), true);
            }
        });
        recyclerView.setAdapter(cartAdapter);
        viewModel = getViewModel(MyCartsViewModel.class);
        viewModel.carts.observe(getViewLifecycleOwner(), new Observer<List<Cart>>() {
            @Override
            public void onChanged(List<Cart> carts) {
                Log.d(TAG, "Loaded " + carts.size() + " carts");
                cartAdapter.setItems(carts);
                if (carts.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyStateLayout.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyStateLayout.setVisibility(View.GONE);
                }
            }
        });
        viewModel.isLoading.observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean loading) {
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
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
        String userId = SharedPreferencesUtil.getUserId(requireContext());
        Log.d(TAG, "Loading carts for user " + userId);
        viewModel.loadCarts(userId);
    }

    /**
     * Returns the title of the fragment.
     *
     * @return the title string for the My Carts screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "My Carts";
    }
}
