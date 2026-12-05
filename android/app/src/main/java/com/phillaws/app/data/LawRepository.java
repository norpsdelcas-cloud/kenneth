package com.phillaws.app.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.phillaws.app.model.Category;
import com.phillaws.app.model.Law;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads categories, Republic Acts and their provisions from SQLite.
 */
public class LawRepository {

    /** Selected law columns, shared with {@link BookmarkRepository}. */
    public static final String LAW_COLUMNS =
            "l.id, l.number, l.title, l.year, l.description, l.purpose, l.explanation, "
                    + "l.approved, l.published, l.effectivity, l.penalties, l.source";

    /** The category join is needed by the search query, which also matches category names. */
    public static final String LAW_FROM =
            " FROM laws l JOIN categories c ON c.id = l.category_id";

    private final DatabaseHelper helper;

    public LawRepository(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public static Law mapLaw(Cursor cursor) {
        return new Law(
                cursor.getLong(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getInt(3),
                cursor.getString(4),
                cursor.getString(5),
                cursor.getString(6),
                cursor.getString(7),
                cursor.getString(8),
                cursor.getString(9),
                cursor.getString(10),
                cursor.getString(11));
    }

    public List<Category> getCategories() {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT id, name, icon, description FROM categories ORDER BY sort_order", null)) {
            while (cursor.moveToNext()) {
                categories.add(new Category(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)));
            }
        }
        return categories;
    }

    public List<Law> getLawsByCategory(long categoryId) {
        return query("SELECT " + LAW_COLUMNS + LAW_FROM
                        + " WHERE l.category_id = ? ORDER BY l.number",
                String.valueOf(categoryId));
    }

    public List<Law> getFeaturedLaws() {
        return query("SELECT " + LAW_COLUMNS + LAW_FROM
                + " WHERE l.featured = 1 ORDER BY l.id");
    }

    public List<Law> searchLaws(String term) {
        String pattern = "%" + escapeLike(term.toLowerCase(Locale.US)) + "%";
        return query("SELECT " + LAW_COLUMNS + LAW_FROM
                        + " WHERE l.number LIKE ? ESCAPE '\\'"
                        + " OR l.title LIKE ? ESCAPE '\\'"
                        + " OR l.description LIKE ? ESCAPE '\\'"
                        + " OR c.name LIKE ? ESCAPE '\\'"
                        + " ORDER BY l.number",
                pattern, pattern, pattern, pattern);
    }

    public Law getLaw(long lawId) {
        List<Law> laws = query("SELECT " + LAW_COLUMNS + LAW_FROM
                + " WHERE l.id = ? LIMIT 1", String.valueOf(lawId));
        return laws.isEmpty() ? null : laws.get(0);
    }

    public List<String> getProvisions(long lawId) {
        List<String> provisions = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT body FROM provisions WHERE law_id = ? ORDER BY sort_order",
                new String[]{String.valueOf(lawId)})) {
            while (cursor.moveToNext()) {
                provisions.add(cursor.getString(0));
            }
        }
        return provisions;
    }

    private List<Law> query(String sql, String... args) {
        List<Law> laws = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                laws.add(mapLaw(cursor));
            }
        }
        return laws;
    }

    private static String escapeLike(String term) {
        return term.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
