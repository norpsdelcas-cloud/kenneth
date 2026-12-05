package com.phillaws.app.ui;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.phillaws.app.session.SessionManager;

/**
 * Base class for screens that require a signed-in local account.
 */
public abstract class SessionActivity extends AppCompatActivity {

    protected SessionManager session;

    /**
     * Prepares the session for this screen. Returns false after sending the user
     * to the login screen, in which case the caller must stop immediately.
     */
    protected boolean requireSession() {
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            return true;
        }
        goToLogin();
        return false;
    }

    protected void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
