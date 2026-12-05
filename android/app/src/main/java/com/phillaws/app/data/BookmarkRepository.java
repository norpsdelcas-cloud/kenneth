package com.phillaws.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.phillaws.app.model.Law;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the "Saved" list per account in SQLite.
 */
public class BookmarkRepository {

    private static final String TABLE = "bookmarks";
    private static final String WHERE_USER_AND_LAW = "user_id = ? AND law_id = ?";

    private final DatabaseHelper helper;

    public BookmarkRepository(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public boolean isBookmarked(long userId, long lawId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE + " WHERE " + WHERE_USER_AND_LAW,
                userAndLaw(userId, lawId))) {
            return cursor.moveToFirst();
        }
    }

    /** Adds or removes the bookmark and returns whether the law is now saved. */
    public boolean toggle(long userId, long lawId) {
        SQLiteDatabase db = helper.getWritableDatabase();

        int removed = db.delete(TABLE, WHERE_USER_AND_LAW, userAndLaw(userId, lawId));
        if (removed > 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("law_id", lawId);
        values.put("created_at", System.currentTimeMillis());
        db.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return true;
    }

    public List<Law> getSavedLaws(long userId) {
        List<Law> laws = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        String sql = "SELECT " + LawRepository.LAW_COLUMNS + LawRepository.LAW_FROM
                + " JOIN " + TABLE + " b ON b.law_id = l.id"
                + " WHERE b.user_id = ? ORDER BY b.created_at DESC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                laws.add(LawRepository.mapLaw(cursor));
            }
        }
        return laws;
    }

    private static String[] userAndLaw(long userId, long lawId) {
        return new String[]{String.valueOf(userId), String.valueOf(lawId)};
    }
}
