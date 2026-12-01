package com.example.testapp.screens.userprofile;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.testapp.R;
import com.example.testapp.core.BaseFragment;
import com.example.testapp.models.User;
import com.example.testapp.utils.ImagePicker;
import com.example.testapp.utils.ImageUtil;
import com.example.testapp.utils.SharedPreferencesUtil;
import com.example.testapp.utils.Validator;
import com.example.testapp.screens.landing.LandingFragment;
import androidx.lifecycle.Observer;
import java.util.function.Supplier;

/**
 * UserProfileFragment displays and manages a user's profile information.
 * It allows the user to update their details and profile picture, or an admin to view them.
 * Tapping the picture (own profile only) opens the gallery / camera picker; the new picture is saved with the other
 * fields when "Update profile" is pressed.
 */
public class UserProfileFragment extends BaseFragment<UserProfileViewModel> {
    private static final String ARG_USER_UID = "USER_UID";

    private EditText etUserFirstName, etUserLastName, etUserEmail, etUserPhone, etUserPassword;
    private TextView tvUserDisplayName, tvUserDisplayEmail;
    private Button btnUpdateProfile, btnSignOut;
    private View adminBadge;
    private ImageView ivProfileImage;
    private ImagePicker imagePicker;
    /// picture picked but not saved yet, or null if the picture was not changed
    @Nullable
    private String pendingImageBase64;
    private String selectedUid;
    private User selectedUser;
    private boolean isCurrentUser = false;
    /// true when the logged-in user (the one viewing this screen) is an admin
    private boolean isViewerAdmin = false;

    /**
     * Creates a new instance of UserProfileFragment.
     *
     * @return A new instance of UserProfileFragment.
     */
    public static UserProfileFragment newInstance() {
        return new UserProfileFragment();
    }

    /**
     * Creates a new instance of UserProfileFragment for a specific user.
     *
     * @param uid The UID of the user.
     * @return A new instance of UserProfileFragment.
     */
    public static UserProfileFragment newInstance(String uid) {
        UserProfileFragment fragment = new UserProfileFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER_UID, uid);
        fragment.setArguments(args);
        return fragment;
    }

    /**
     * Called to do initial creation of a fragment. Registers the image picker.
     *
     * @param savedInstanceState If the fragment is being re-created from a previous saved state, this is the state.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        imagePicker = new ImagePicker(this, new Supplier<ImageView>() {
            @Override
            public ImageView get() {
                return ivProfileImage;
            }
        }, new Runnable() {
            @Override
            public void run() {
                pendingImageBase64 = ImageUtil.convertTo64Base(ivProfileImage);
                Log.d(TAG, "Profile image picked");
            }
        });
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
        return inflater.inflate(R.layout.fragment_user_profile, container, false);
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
        User currentUser = SharedPreferencesUtil.getUser(requireContext());
        if (currentUser == null) {
            Log.w(TAG, "No logged-in user, going back");
            navigationHost.goBack();
            return;
        }
        if (getArguments() != null) {
            selectedUid = getArguments().getString(ARG_USER_UID);
        }
        if (selectedUid == null) {
            selectedUid = currentUser.getId();
        }
        isCurrentUser = selectedUid.equals(currentUser.getId());
        isViewerAdmin = currentUser.isAdmin();
        if (!isViewerAdmin && !isCurrentUser) {
            Log.w(TAG, "Not authorized to view user " + selectedUid);
            Toast.makeText(requireContext(), "You are not authorized to view this profile", Toast.LENGTH_SHORT).show();
            navigationHost.goBack();
            return;
        }
        etUserFirstName = view.findViewById(R.id.et_user_first_name);
        etUserLastName = view.findViewById(R.id.et_user_last_name);
        etUserEmail = view.findViewById(R.id.et_user_email);
        etUserPhone = view.findViewById(R.id.et_user_phone);
        etUserPassword = view.findViewById(R.id.et_user_password);
        tvUserDisplayName = view.findViewById(R.id.tv_user_display_name);
        tvUserDisplayEmail = view.findViewById(R.id.tv_user_display_email);
        btnUpdateProfile = view.findViewById(R.id.btn_edit_profile);
        btnSignOut = view.findViewById(R.id.btn_sign_out);
        adminBadge = view.findViewById(R.id.admin_badge);
        ivProfileImage = view.findViewById(R.id.iv_user_profile_image);
        if (isCurrentUser) {
            ivProfileImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    imagePicker.show();
                }
            });
        }
        btnUpdateProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserProfile();
            }
        });
        btnSignOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signOut();
            }
        });
        if (!isCurrentUser) {
            btnSignOut.setVisibility(View.GONE);
        }
        viewModel = getViewModel(UserProfileViewModel.class);
        setupObservers();
        Log.d(TAG, "Loading user " + selectedUid);
        viewModel.loadUser(selectedUid);
    }

    /**
     * Returns the title of the fragment.
     *
     * @return the title string for the User Profile screen.
     */
    @NonNull
    @Override
    protected String getTitle() {
        return "User Profile";
    }

    /**
     * Sets up Observers for the ViewModel data.
     */
    private void setupObservers() {
        viewModel.getUserLiveData().observe(getViewLifecycleOwner(), new Observer<User>() {
            @Override
            public void onChanged(User user) {
                selectedUser = user;
                Log.d(TAG, "User loaded: " + user.getId());
                etUserFirstName.setText(user.getFirstName());
                etUserLastName.setText(user.getLastName());
                etUserEmail.setText(user.getEmail());
                etUserPhone.setText(user.getPhone());
                etUserPassword.setText(user.getPassword());
                String displayName = user.getFirstName() + " " + user.getLastName();
                tvUserDisplayName.setText(displayName);
                tvUserDisplayEmail.setText(user.getEmail());
                if (pendingImageBase64 == null) {
                    Bitmap image = ImageUtil.convertFrom64base(user.getImageBase64());
                    if (image != null) {
                        ivProfileImage.setImageBitmap(image);
                    } else {
                        ivProfileImage.setImageResource(R.drawable.ic_launcher);
                    }
                }
                if (user.isAdmin()) {
                    adminBadge.setVisibility(View.VISIBLE);
                } else {
                    adminBadge.setVisibility(View.GONE);
                }
                if (!isCurrentUser) {
                    etUserEmail.setEnabled(false);
                    etUserPassword.setEnabled(false);
                } else {
                    etUserEmail.setEnabled(true);
                    etUserPassword.setEnabled(true);
                    btnUpdateProfile.setVisibility(View.VISIBLE);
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
                if (UserProfileViewModel.ERROR_USER_NOT_FOUND.equals(message)) {
                    navigationHost.goBack();
                }
            }
        });
        viewModel.getUpdateSuccessLiveData().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    viewModel.clearUpdateSuccess(); // handle it only once
                    Log.d(TAG, "Profile updated");
                    Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    pendingImageBase64 = null;
                    viewModel.loadUser(selectedUid);
                }
            }
        });
    }

    /**
     * Validates the input fields and updates the user profile via the ViewModel.
     */
    private void updateUserProfile() {
        if (selectedUser == null) return;
        if (!isCurrentUser && !isViewerAdmin) {
            Log.w(TAG, "Not allowed to update user " + selectedUid);
            Toast.makeText(requireContext(), "You are not allowed to update this profile", Toast.LENGTH_SHORT).show();
            return;
        }
        String firstName = etUserFirstName.getText().toString();
        String lastName = etUserLastName.getText().toString();
        String phone = etUserPhone.getText().toString();
        String email = etUserEmail.getText().toString();
        String password = etUserPassword.getText().toString();
        if (!isValid(firstName, lastName, phone, email, password)) {
            Log.w(TAG, "Profile input invalid");
            return;
        }
        selectedUser.setFirstName(firstName);
        selectedUser.setLastName(lastName);
        selectedUser.setPhone(phone);
        selectedUser.setEmail(email);
        selectedUser.setPassword(password);
        if (pendingImageBase64 != null) {
            selectedUser.setImageBase64(pendingImageBase64);
        }
        Log.d(TAG, "Updating user " + selectedUid);
        viewModel.updateUser(selectedUser);
    }

    /**
     * Validates the input fields.
     *
     * @param firstName The user's first name.
     * @param lastName  The user's last name.
     * @param phone     The user's phone number.
     * @param email     The user's email address.
     * @param password  The user's password.
     * @return true if all inputs are valid, false otherwise.
     */
    private boolean isValid(String firstName, String lastName, String phone, String email, String password) {
        if (!Validator.isNameValid(firstName)) {
            etUserFirstName.setError("First name must be at least 3 characters long");
            etUserFirstName.requestFocus();
            return false;
        }
        if (!Validator.isNameValid(lastName)) {
            etUserLastName.setError("Last name must be at least 3 characters long");
            etUserLastName.requestFocus();
            return false;
        }
        if (!Validator.isPhoneValid(phone)) {
            etUserPhone.setError("Phone number must be at least 10 characters long");
            etUserPhone.requestFocus();
            return false;
        }
        if (!Validator.isEmailValid(email)) {
            etUserEmail.setError("Invalid email address");
            etUserEmail.requestFocus();
            return false;
        }
        if (!Validator.isPasswordValid(password)) {
            etUserPassword.setError("Password must be at least 6 characters long");
            etUserPassword.requestFocus();
            return false;
        }
        return true;
    }

    /**
     * Signs out the current user and navigates to the landing screen.
     */
    private void signOut() {
        Log.d(TAG, "Signing out");
        SharedPreferencesUtil.signOutUser(requireContext());
        navigationHost.navigateTo(LandingFragment.newInstance(), false);
    }
}
