package com.pocketgov.view.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.pocketgov.R;
import com.pocketgov.authentication.model.Credentials;
import com.pocketgov.authentication.model.Authentication;
import com.pocketgov.authentication.presenter.AuthPresenter;
import com.pocketgov.authentication.presenter.AuthPresenterImpl;
import com.pocketgov.ui.home.HomeFragment;

public class LoginActivity extends AppCompatActivity implements AuthView {
    private EditText usernameEditText, passwordEditText;
    private AuthPresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        Button loginButton = findViewById(R.id.login);

        presenter = new AuthPresenterImpl(this, new Authentication());

        loginButton.setOnClickListener(view -> {
            loginButton.setBackgroundColor(ContextCompat.getColor(LoginActivity.this, R.color.button_pressed_color));
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            Credentials credentials = new Credentials(username, password);
            presenter.onAuthenticate(credentials);
        });
    }

    @Override
    public void onShowLoginSuccess() {
        Toast.makeText(this, "login success", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, HomeFragment.class));
        finish();
    }

    @Override
    public void onShowLoginFailure(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onShowInputEmpty() {
        Toast.makeText(this, "Missing Username or Password", Toast.LENGTH_SHORT).show();

    }
}