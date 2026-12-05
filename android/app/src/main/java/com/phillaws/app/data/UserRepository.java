package com.phillaws.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Patterns;

import com.phillaws.app.util.Passwords;

import java.util.Locale;

/**
 * Local account storage. Replaces the Firebase Authentication used by the web app.
 */
public class UserRepository {

    public enum RegisterResult {
        SUCCESS,
        EMAIL_TAKEN,
        INVALID_EMAIL,
        WEAK_PASSWORD,
        ERROR
    }

    private final DatabaseHelper helper;

    public UserRepository(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public RegisterResult register(String email, String password) {
        String normalized = normalizeEmail(email);

        if (!isValidEmail(normalized)) {
            return RegisterResult.INVALID_EMAIL;
        }
        if (password == null || password.length() < 6) {
            return RegisterResult.WEAK_PASSWORD;
        }

        String salt = Passwords.newSalt();
        String hash = Passwords.hash(password, salt);
        if (hash == null) {
            return RegisterResult.ERROR;
        }

        ContentValues values = new ContentValues();
        values.put("email", normalized);
        values.put("password_hash", hash);
        values.put("salt", salt);
        values.put("created_at", System.currentTimeMillis());

        // The only unique constraint is the e-mail address, so a conflict means it is taken.
        long id = helper.getWritableDatabase()
                .insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return id == -1 ? RegisterResult.EMAIL_TAKEN : RegisterResult.SUCCESS;
    }

    /** Returns the user id when the credentials match, otherwise -1. */
    public long authenticate(String email, String password) {
        if (!isValidEmail(email) || password == null || password.isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT id, password_hash, salt FROM users WHERE email = ? LIMIT 1",
                new String[]{normalizeEmail(email)})) {
            if (!cursor.moveToFirst()) {
                return -1;
            }
            long userId = cursor.getLong(0);
            String storedHash = cursor.getString(1);
            String salt = cursor.getString(2);
            return Passwords.verify(password, salt, storedHash) ? userId : -1;
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.US);
    }
}
