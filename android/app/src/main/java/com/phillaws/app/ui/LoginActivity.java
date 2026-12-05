package com.phillaws.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.phillaws.app.R;
import com.phillaws.app.data.UserRepository;
import com.phillaws.app.session.SessionManager;


public class LoginActivity extends AppCompatActivity {

    private UserRepository users;
    private SessionManager session;
    private EditText emailField;
    private EditText passwordField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openDashboard();
            return;
        }

        setContentView(R.layout.activity_login);
        users = new UserRepository(this);

        emailField = findViewById(R.id.etEmail);
        passwordField = findViewById(R.id.etPassword);

        HeroArt.bind((ImageView) findViewById(R.id.ivHeroArt));

        MaterialButton loginButton = findViewById(R.id.btnLogin);
        loginButton.setOnClickListener(v -> attemptLogin());

        passwordField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        TextView registerLink = findViewById(R.id.tvRegisterLink);
        registerLink.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            toast(getString(R.string.login_missing_fields));
            return;
        }
        if (!UserRepository.isValidEmail(email)) {
            toast(getString(R.string.login_invalid_email));
            return;
        }

        long userId = users.authenticate(email, password);
        if (userId < 0) {
            toast(getString(R.string.login_failed));
            return;
        }

        session.start(userId);
        openDashboard();
    }

    private void openDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
