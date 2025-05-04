package com.pocketgov.authentication.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.pocketgov.R;
import com.pocketgov.authentication.AuthContract;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.model.User;
import com.pocketgov.authentication.presenter.AuthPresenter;
import com.pocketgov.authentication.utils.AuthTestDataUtil;
import com.pocketgov.repository.datastructured.file.FileStorageConfig;
import com.pocketgov.repository.objectstorage.minio.MinioConfig;
import com.pocketgov.storage.config.StorageConfig;
import com.pocketgov.storage.presenter.StoragePresenter;
import com.pocketgov.view.main.HomeActivity;
// TODO: Replace HomeFragment.class with the correct Activity class for navigation
//import com.pocketgov.ui.home.HomeFragment;

/**
 * LoginActivity handles user interface for authentication.
 * It implements AuthContract.View to interact with the presenter.
 *
 * @author Junling Yu
 * @author Zerun Li
 */
public class AuthActivity extends AppCompatActivity implements AuthContract.View {
    private EditText usernameEditText, passwordEditText;
    private AuthContract.Presenter presenter;
    private Button loginButton; // Declare loginButton as a member variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 抑制NetworkOnMainThreadException报错，因为项目重点不在于此。
        StrictMode.ThreadPolicy oldPolicy = StrictMode.getThreadPolicy();

        // 创建一个新的策略，允许网络操作
        StrictMode.ThreadPolicy newPolicy = new StrictMode.ThreadPolicy.Builder(oldPolicy)
                .permitNetwork() // 允许在主线程执行网络操作
                .build();

        // 应用新的策略
        StrictMode.setThreadPolicy(newPolicy);


        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.login); // Initialize loginButton

        // Storage initialization
        StorageConfig.initialize(getApplicationContext());
        FileStorageConfig.initialize(getApplicationContext());
        MinioConfig.initialize(getApplicationContext());

        // Instantiate the StoragePresenter (implementation of StorageContract)
        StoragePresenter storagePresenter = new StoragePresenter<>();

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

    @Override
    protected void onDestroy() {
        // Detach the view when the activity is destroyed to prevent memory leaks
        presenter.detachView();
        super.onDestroy();
    }

    @Override
    public void showLoginSuccess(User user) {
        // Display success message and navigate to the next screen
        Toast.makeText(this, "Login successful for " + user.getNickname(), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("username", user.getNickname());
        startActivity(intent);
        finish(); // Finish LoginActivity so the user can't navigate back to it
    }

    @Override
    public void showLoginFailure(String message) {
        // Display login failure message
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        // Optional: Reset button color or state if needed
        // loginButton.setBackgroundColor(ContextCompat.getColor(LoginActivity.this, R.color.original_button_color));
    }

    @Override
    public void showInputEmpty() {
        // Display message indicating missing input
        Toast.makeText(this, "Missing Username or Password", Toast.LENGTH_SHORT).show();
        // Optional: Reset button color or state if needed
        // loginButton.setBackgroundColor(ContextCompat.getColor(LoginActivity.this, R.color.original_button_color));
    }
}