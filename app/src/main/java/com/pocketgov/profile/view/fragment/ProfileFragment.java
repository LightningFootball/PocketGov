package com.pocketgov.profile.view.fragment;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.model.User;
import com.pocketgov.profile.ProfileContract;
import com.pocketgov.profile.presenter.ProfilePresenter;
import com.pocketgov.profile.view.activity.FullscreenImageActivity;
import com.pocketgov.storage.presenter.StoragePresenter;

/**
 * Fragment for displaying and managing user profile information.
 * Implements the ProfileContract.View interface to handle UI operations.
 * Allows users to view and modify their profile details and photo.
 *
 * <p>
 * Original by:
 * @author Junling Yu @u8013765
 * <p>
 * Refined by:
 * @author Zerun Li @u8014096
 */
public class ProfileFragment extends Fragment implements ProfileContract.View {
    private static final String TAG = "ProfileFragment";
    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    private static final String ARG_USER = "user";

    private ProfilePresenter presenter;
    private TextView nicknameText;
    private TextView usernameText;
    private TextView realNameText;
    private TextView personalIdNumberText;
    private Chip identityText;
    private ImageView profilePhoto;
    private User user;

    /**
     * Creates a new instance of ProfileFragment with user data
     *
     * @param user The user whose profile to display
     * @return A new instance of ProfileFragment
     */
    public static ProfileFragment newInstance(User user) {
        ProfileFragment fragment = new ProfileFragment();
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
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        usernameText = view.findViewById(R.id.profile_username);
        nicknameText = view.findViewById(R.id.profile_nickname);
        realNameText = view.findViewById(R.id.profile_real_name);
        personalIdNumberText = view.findViewById(R.id.profile_id_number);
        identityText = view.findViewById(R.id.profile_identity);
        profilePhoto = view.findViewById(R.id.profile_avatar);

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
        presenter = new ProfilePresenter(this, user, storagePresenter);
        presenter.loadUserProfile();

        profilePhoto.setOnClickListener(v -> presenter.onProfilePhotoClicked());
    }

    /**
     * Displays the username and other user information on the UI.
     * Also shows nickname and user identity if available.
     *
     * @param username The username to display
     */
    @Override
    public void showUsername(String username) {
        usernameText.setText(username);

        // Also display nickname and userIdentity
        if (user != null) {
            String nickname = user.getNickname();
            if (nickname != null && !nickname.isEmpty()) {
                nicknameText.setText(nickname);
            } else {
                nicknameText.setText(username); // If no nickname, display username
            }

            if (user.getUserIdentity() != null) {
                identityText.setText(user.getUserIdentity().toString());
            } else {
                identityText.setText(R.string.label_fragment_citizen_identity);
            }
        }
    }

    /**
     * Displays the user's real name on the UI.
     * Combines firstName and lastName.
     *
     * @param realName The real name to display
     */
    @Override
    public void showRealName(String realName) {
        realNameText.setText("Name: " + realName);
    }

    /**
     * Displays the user's personal identity number on the UI.
     *
     * @param personalIdentityNumber The personal identity number to display
     */
    @Override
    public void showPersonalIdentityNumber(String personalIdentityNumber) {
        personalIdNumberText.setText("ID: " + personalIdentityNumber);
    }

    /**
     * Displays the user's profile photo using the provided bitmap.
     *
     * @param bitmap The bitmap representing the profile photo
     */
    @Override
    public void showProfilePhoto(Bitmap bitmap) {
        profilePhoto.setImageBitmap(bitmap);
    }

    /**
     * Shows a default profile photo when the user has no custom photo.
     */
    @Override
    public void showDefaultPhoto() {
        profilePhoto.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Displays an error message in logs and shows default photo as fallback.
     *
     * @param message The error message to log
     */
    @Override
    public void showError(String message) {
        Log.e(TAG, message);
        profilePhoto.setImageResource(R.drawable.avatar_default);
    }

    /**
     * Opens the profile photo in fullscreen mode by launching FullscreenImageActivity.
     *
     * @param imageResId Resource ID of the image to display
     */
    @Override
    public void openFullScreenPhoto(int imageResId) {
        Intent intent = new Intent(requireActivity(), FullscreenImageActivity.class);
        intent.putExtra("imageResId", imageResId);
        intent.putExtra("user", user);
        startActivityForResult(intent, FullscreenImageActivity.REQUEST_PHOTO_UPLOAD);
    }

    /**
     * Shows a toast message to the user.
     *
     * @param message The message to display
     */
    @Override
    public void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Refreshes the user's profile photo after changes by triggering
     * the presenter to reload profile data.
     */
    @Override
    public void refreshUserPhoto() {
        presenter.loadUserProfile();
    }

    /**
     * Handles results from activities started for results, including
     * image selection and fullscreen photo operations.
     *
     * @param requestCode The request code originally supplied to startActivityForResult()
     * @param resultCode  The integer result code returned by the child activity
     * @param data        An Intent which can return result data to the caller
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                presenter.uploadProfilePhoto(selectedImageUri);
            }
        } else if (requestCode == FullscreenImageActivity.REQUEST_PHOTO_UPLOAD && resultCode == Activity.RESULT_OK && data != null) {
            boolean photoChanged = data.getBooleanExtra("photo_changed", false);
            if (photoChanged) {
                refreshUserPhoto();
            }
        }
    }
} 