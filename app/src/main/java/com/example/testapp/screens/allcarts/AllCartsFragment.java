package com.example.testapp.screens.allcarts;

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
import com.example.testapp.adapters.CartAdapter;
import com.example.testapp.core.BaseFragment;
import com.example.testapp.screens.cartdetail.CartDetailFragment;
import androidx.lifecycle.Observer;
import java.util.List;
import com.example.testapp.models.Cart;

/**
 * AllCartsFragment displays a list of all available carts from the database.
 * Users can view details for any cart from the list.
 */
public class AllCartsFragment extends BaseFragment<AllCartsViewModel> {
    private CartAdapter cartAdapter;

    /**
     * Creates a new instance of AllCartsFragment.
     *
     * @return A new instance of AllCartsFragment.
     */
    public static AllCartsFragment newInstance() {
        return new AllCartsFragment();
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
        return inflater.inflate(R.layout.fragment_all_carts, container, false);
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
        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_carts);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartAdapter = new CartAdapter(new CartAdapter.CartClickListener() {
            @Override
            public void onCartClick(Cart cart) {
                Log.d(TAG, "Cart clicked: " + cart.getId());
                navigationHost.navigateTo(CartDetailFragment.newInstance(cart.getId()), true);
            }
        });
        recyclerView.setAdapter(cartAdapter);
        viewModel = getViewModel(AllCartsViewModel.class);
        viewModel.carts.observe(getViewLifecycleOwner(), new Observer<List<Cart>>() {
            @Override
            public void onChanged(List<Cart> carts) {
                Log.d(TAG, "Loaded " + carts.size() + " carts");
                cartAdapter.setItems(carts);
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
        viewModel.loadAllCarts();
    }

    /**
     * Returns the title of the fragment.
     *
     * @return the title string for the All Carts screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "All Carts";
    }
}
