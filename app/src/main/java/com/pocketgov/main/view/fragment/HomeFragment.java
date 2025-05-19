package com.pocketgov.main.view.fragment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.model.UserIdentity;
import com.pocketgov.main.HomeContract;
import com.pocketgov.main.presenter.HomePresenter;
import com.pocketgov.passport.view.activity.PassportActivity;
import com.pocketgov.passport.view.activity.PassportCitizenActivity;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.tax.view.activity.TaxActivity;
import com.pocketgov.tax.view.activity.TaxCitizenActivity;

/**
 * Home screen fragment that implements the main user interface
 * with app main features
 * <p>
 * Original by:
 * @author Junling Yu @u8013765
 * <p>
 * Refined by:
 * @author Zerun Li @u8014096, Junling Yu @u8013765, Ying Chang @u7905019
 */
public class HomeFragment extends Fragment implements HomeContract.View {
    private static final String TAG = "HomeFragment";
    private static final String ARG_USER = "user";

    private HomePresenter presenter;
    private ImageView btnMyIcon;
    private MaterialButton btnPassport, btnMessage, btnTax, btnBenefit;
    private User user;

    private OnHomeInteractionListener homeInteractionListener;

    /**
     * Creates a new instance of HomeFragment
     *
     * @param user The current user
     * @return A new instance of HomeFragment
     */
    public static HomeFragment newInstance(User user) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_USER, user);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            user = (User) getArguments().getSerializable(ARG_USER);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        btnMyIcon = view.findViewById(R.id.btn_my_icon);

        // Initialize main feature buttons
        btnPassport = view.findViewById(R.id.btn_passport);
        btnMessage = view.findViewById(R.id.btn_message);
        btnTax = view.findViewById(R.id.btn_tax);
        btnBenefit = view.findViewById(R.id.btn_benefit);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (user == null) {
            Log.e(TAG, "User is null");
            return;
        }

        StoragePresenter storagePresenter = ((PocketGovApp) requireActivity().getApplicationContext()).getStoragePresenterInstance();

        // Create HomePresenter and load user avatar
        presenter = new HomePresenter(this, user, storagePresenter);
        presenter.loadUserProfile();

        setupButtonListeners();
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        try {
            homeInteractionListener = (OnHomeInteractionListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context + " must implement OnHomeInteractionListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        homeInteractionListener = null;
    }

    /**
     * Sets up click listeners for all buttons in the home screen
     */
    private void setupButtonListeners() {
        // Profile icon click event
        btnMyIcon.setOnClickListener(v -> {
            if (homeInteractionListener != null) {
                homeInteractionListener.onProfileClicked(user);
            }
        });

        // Passport button click event
        btnPassport.setOnClickListener(v -> {
            // Navigate to passport page based on user identity
            Intent intent;
            if (user.getUserIdentity() == UserIdentity.CITIZEN) {
                intent = new Intent(requireActivity(), PassportCitizenActivity.class);
            } else {
                intent = new Intent(requireActivity(), PassportActivity.class);
            }
            intent.putExtra("user", user);
            startActivity(intent);
        });

        // Message button click event
        btnMessage.setOnClickListener(v -> {
            if (homeInteractionListener != null) {
                homeInteractionListener.onMessageClicked();
            }
        });

        // Tax button click event
        btnTax.setOnClickListener(v -> {
            // Navigate to tax page based on user identity
            Intent intent;
            if (user.getUserIdentity() == UserIdentity.CITIZEN) {
                intent = new Intent(requireActivity(), TaxCitizenActivity.class);
            } else {
                intent = new Intent(requireActivity(), TaxActivity.class);
            }
            intent.putExtra("user", user);
            startActivity(intent);
        });

        // Tax and benefit buttons are not implemented yet
        //btnTax.setOnClickListener(v -> Log.d(TAG, "Tax feature not implemented yet"));

        btnBenefit.setOnClickListener(v -> Log.d(TAG, "Benefit feature not implemented yet"));
    }

    /**
     * Shows the user's profile photo
     *
     * @param bitmap The bitmap image to display
     */
    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        btnMyIcon.setImageBitmap(bitmap);
    }

    /**
     * Shows the default profile photo when user's photo is not available
     */
    @Override
    public void showDefaultPhoto() {
        btnMyIcon.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Shows an error message and displays the default photo
     *
     * @param message The error message to log
     */
    @Override
    public void showError(String message) {
        Log.e(TAG, message);
        showDefaultPhoto();
    }

    /**
     * Method to refresh the user profile when returning from other screens
     */
    public void refreshUserProfile() {
        if (presenter != null) {
            presenter.loadUserProfile();
        }
    }

    /**
     * Interface for communication with host activity
     */
    public interface OnHomeInteractionListener {
        void onProfileClicked(User user);

        void onMessageClicked();
    }
} 