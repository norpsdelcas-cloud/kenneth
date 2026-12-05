package com.phillaws.app.data;

import android.content.Context;

import org.junit.After;
import org.junit.Before;

import androidx.test.core.app.ApplicationProvider;

/**
 * Gives every test a freshly created and seeded database.
 *
 * <p>{@link DatabaseHelper} is one process-wide singleton, and Robolectric recreates the app's
 * data directory for each test. Without a reset, the first test's connection would stay open and
 * later tests would read and write its rows instead of a clean schema, so counts and uniqueness
 * assertions would depend on test order. Resetting here means tests can assert overall totals.
 */
abstract class DatabaseTestCase {

    protected Context context;

    @Before
    public void openFreshDatabase() {
        context = ApplicationProvider.getApplicationContext();
        DatabaseHelper.resetForTests(context);
    }

    @After
    public void closeDatabase() {
        DatabaseHelper.resetForTests(context);
    }

    protected long countRows(String table) {
        return android.database.DatabaseUtils.queryNumEntries(
                DatabaseHelper.getInstance(context).getReadableDatabase(), table);
    }
}
