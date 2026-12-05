package com.phillaws.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates the PhilLaws SQLite database and seeds the bundled Republic Acts.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "phillaws.db";
    private static final int DATABASE_VERSION = 1;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Closes the shared helper and deletes its file, so the next {@link #getInstance(Context)}
     * rebuilds and reseeds the database. Tests call this before each test: the process-wide
     * singleton would otherwise keep a connection to the previous test's data directory alive.
     */
    static synchronized void resetForTests(Context context) {
        if (instance != null) {
            instance.close();
            instance = null;
        }
        context.deleteDatabase(DATABASE_NAME);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email TEXT NOT NULL UNIQUE, "
                + "password_hash TEXT NOT NULL, "
                + "salt TEXT NOT NULL, "
                + "created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE categories ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE, "
                + "icon TEXT NOT NULL, "
                + "description TEXT NOT NULL, "
                + "sort_order INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE laws ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "category_id INTEGER NOT NULL REFERENCES categories(id) ON DELETE CASCADE, "
                + "number TEXT NOT NULL UNIQUE, "
                + "title TEXT NOT NULL, "
                + "year INTEGER NOT NULL, "
                + "description TEXT NOT NULL, "
                + "purpose TEXT NOT NULL, "
                + "explanation TEXT NOT NULL, "
                + "approved TEXT NOT NULL, "
                + "published TEXT NOT NULL, "
                + "effectivity TEXT NOT NULL, "
                + "penalties TEXT NOT NULL, "
                + "source TEXT NOT NULL, "
                + "featured INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE provisions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "law_id INTEGER NOT NULL REFERENCES laws(id) ON DELETE CASCADE, "
                + "body TEXT NOT NULL, "
                + "sort_order INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE bookmarks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE, "
                + "law_id INTEGER NOT NULL REFERENCES laws(id) ON DELETE CASCADE, "
                + "created_at INTEGER NOT NULL, "
                + "UNIQUE(user_id, law_id))");

        db.execSQL("CREATE INDEX idx_laws_category ON laws(category_id)");
        db.execSQL("CREATE INDEX idx_provisions_law ON provisions(law_id)");
        db.execSQL("CREATE INDEX idx_bookmarks_user ON bookmarks(user_id)");

        SeedData.insert(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Schema version 1 is the first release; no migrations are needed yet.
    }
}
