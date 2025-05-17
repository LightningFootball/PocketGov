package com.pocketgov.authentication.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.pocketgov.PocketGovApp;
import com.pocketgov.R;
import com.pocketgov.authentication.AuthContract;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.presenter.AuthPresenter;
import com.pocketgov.authentication.utils.AuthTestDataUtil;
import com.pocketgov.main.view.activity.HomeActivity;
import com.pocketgov.storage.presenter.StoragePresenter;

/**
 * LoginActivity handles user interface for authentication.
 * It implements AuthContract.View to interact with the presenter
 * following the MVP architectural pattern.
 * <p>
 * Original by:
 * @author Junling Yu @u8013765
 * <p>
 * Refactored by:
 * @author Zerun Li @u8014096
 * <p>
 * Refined by:
 * @author Zerun Li @u8014096, Junling Yu @u8013765
 */
public class AuthActivity extends AppCompatActivity implements AuthContract.View {
    private EditText usernameEditText, passwordEditText;
    private AuthContract.Presenter presenter;
    private Button loginButton; // Declare loginButton as a member variable

    /**
     * Initializes the activity, sets up UI components and prepares the presenter.
     * Also ensures test data is initialized before authentication is attempted.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously
     *                           being shut down, this contains the data it most recently
     *                           supplied in onSaveInstanceState(Bundle).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.login); // Initialize loginButton

        StoragePresenter storagePresenter = ((PocketGovApp) getApplicationContext()).getStoragePresenterInstance();

        // Ensure test data is written to storage FIRST
        AuthTestDataUtil.initializeTestData(storagePresenter);

        // Instantiate the Authentication model, passing the StorageContract implementation
        Authentication authenticationModel = new Authentication(storagePresenter);
        // Instantiate the AuthPresenterImpl, passing the view (this) and the model
        presenter = new AuthPresenter(this, authenticationModel);

        // NOW initialize the Authentication model, which loads the data
        authenticationModel.initialize();

        loginButton.setOnClickListener(view -> {
            // Optional: Change button color on press, consider using StateListDrawable for better UX
            loginButton.setBackgroundColor(ContextCompat.getColor(AuthActivity.this, R.color.button_pressed_color));
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            // Call the presenter to handle authentication logic
            presenter.authenticate(username, password);
        });
    }

    /**
     * Cleans up resources when the activity is being destroyed.
     * Notifies the presenter to detach the view reference.
     */
    @Override
    protected void onDestroy() {
        // Detach the view when the activity is destroyed to prevent memory leaks
        presenter.detachView();
        super.onDestroy();
    }

    /**
     * Called when authentication is successful.
     * Displays a success message and navigates to the home screen.
     *
     * @param user The authenticated user object containing user details.
     */
    @Override
    public void showLoginSuccess(User user) {
        // Display success message and navigate to the next screen
        Toast.makeText(this, "Login successful for " + user.getNickname(), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("user", user);
        startActivity(intent);
        finish(); // Finish LoginActivity so the user can't navigate back to it
    }

    /**
     * Called when authentication fails.
     * Displays the error message to the user.
     *
     * @param message A message explaining the reason for failure (e.g., "Invalid Username", "Wrong Password").
     */
    @Override
    public void showLoginFailure(String message) {
        // Display login failure message
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        // Optional: Reset button color or state if needed
        loginButton.setBackgroundColor(ContextCompat.getColor(AuthActivity.this, R.color.button_default_color));
    }

    /**
     * Called when the username or password input is empty.
     * Displays a message informing the user about the missing input.
     */
    @Override
    public void showInputEmpty() {
        // Display message indicating missing input
        Toast.makeText(this, "Missing Username or Password", Toast.LENGTH_SHORT).show();
        // Optional: Reset button color or state if needed
        loginButton.setBackgroundColor(ContextCompat.getColor(AuthActivity.this, R.color.button_default_color));
    }
}