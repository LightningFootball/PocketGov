package com.pocketgov.view.login;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.pocketgov.R;

public class LoginActivity extends AppCompatActivity {
    private EditText usernameEditText, passwordEditText;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.login);

//        presenter = new LoginPresenter(this);
//
//        loginButton.setOnClickListener(view -> {
//            String username = usernameEditText.getText().toString();
//            String password = passwordEditText.getText().toString();
//            presenter.login(username, password);
//        });
    }

    public void showLoginSuccess() {
        Toast.makeText(this, "login success", Toast.LENGTH_SHORT).show();
//        startActivity(new Intent(this, HomeView.class));
        finish();
    }

    public void showLoginError() {
        Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show();
    }
}