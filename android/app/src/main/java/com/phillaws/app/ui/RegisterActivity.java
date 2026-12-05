package com.phillaws.app.ui;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.phillaws.app.R;
import com.phillaws.app.data.UserRepository;

public class RegisterActivity extends AppCompatActivity {

    private UserRepository users;
    private EditText emailField;
    private EditText passwordField;
    private EditText confirmField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        users = new UserRepository(this);

        emailField = findViewById(R.id.etEmail);
        passwordField = findViewById(R.id.etPassword);
        confirmField = findViewById(R.id.etConfirmPassword);

        MaterialButton registerButton = findViewById(R.id.btnRegister);
        registerButton.setOnClickListener(v -> attemptRegister());

        confirmField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister();
                return true;
            }
            return false;
        });

        TextView loginLink = findViewById(R.id.tvLoginLink);
        loginLink.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString();
        String confirmPassword = confirmField.getText().toString();

        if (password.length() < 6) {
            toast(getString(R.string.register_password_short));
            return;
        }
        if (!password.equals(confirmPassword)) {
            toast(getString(R.string.register_password_mismatch));
            return;
        }

        UserRepository.RegisterResult result = users.register(email, password);

        switch (result) {
            case SUCCESS:
                toast(getString(R.string.register_success));
                finish();
                break;
            case EMAIL_TAKEN:
                toast(getString(R.string.register_email_taken));
                break;
            case INVALID_EMAIL:
                toast(getString(R.string.login_invalid_email));
                break;
            case WEAK_PASSWORD:
                toast(getString(R.string.register_password_short));
                break;
            default:
                toast(getString(R.string.register_failed));
                break;
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
