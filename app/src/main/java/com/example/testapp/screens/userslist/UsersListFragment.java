package com.example.testapp.screens.userslist;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.testapp.R;
import com.example.testapp.adapters.UserAdapter;
import com.example.testapp.core.BaseFragment;
import com.example.testapp.models.User;
import com.example.testapp.screens.userprofile.UserProfileFragment;
import androidx.lifecycle.Observer;
import java.util.List;

/**
 * UsersListFragment displays a list of users for administrators.
 * Admins can select users to view their profiles.
 */
public class UsersListFragment extends BaseFragment<UsersListViewModel> {
    private UserAdapter userAdapter;
    private TextView tvUserCount;

    /**
     * Creates a new instance of UsersListFragment.
     *
     * @return A new instance of UsersListFragment.
     */
    public static UsersListFragment newInstance() {
        return new UsersListFragment();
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
        return inflater.inflate(R.layout.fragment_users_list, container, false);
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
        RecyclerView usersList = view.findViewById(R.id.rv_users_list);
        tvUserCount = view.findViewById(R.id.tv_user_count);
        usersList.setLayoutManager(new LinearLayoutManager(getContext()));
        userAdapter = new UserAdapter(new UserAdapter.OnUserClickListener() {
            @Override
            public void onUserClick(User user) {
                Log.d(TAG, "User clicked: " + user.getId());
                navigationHost.navigateTo(UserProfileFragment.newInstance(user.getId()), true);
            }

            @Override
            public void onLongUserClick(User user) {
                Log.d(TAG, "User long clicked: " + user.getId());
            }
        });
        usersList.setAdapter(userAdapter);
        viewModel = getViewModel(UsersListViewModel.class);
        setupObservers();
    }

    /**
     * Called when the fragment is visible to the user and actively running.
     */
    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadUsers();
    }

    /**
     * Returns the title of the fragment.
     *
     * @return the title string for the Users List screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "Users List";
    }

    /**
     * Sets up Observers for the ViewModel data.
     */
    private void setupObservers() {
        viewModel.getUsersLiveData().observe(getViewLifecycleOwner(), new Observer<List<User>>() {
            @Override
            public void onChanged(List<User> users) {
                Log.d(TAG, "Loaded " + users.size() + " users");
                userAdapter.setItems(users);
                tvUserCount.setText("Total users: " + users.size());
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
    }
}
