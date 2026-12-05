package com.phillaws.app.session;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers which locally registered account is signed in.
 */
public class SessionManager {

    private static final String PREFS_NAME = "phillaws_session";
    private static final String KEY_USER_ID = "user_id";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        this.preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void start(long userId) {
        preferences.edit().putLong(KEY_USER_ID, userId).apply();
    }

    public boolean isLoggedIn() {
        return getUserId() > 0;
    }

    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1L);
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
