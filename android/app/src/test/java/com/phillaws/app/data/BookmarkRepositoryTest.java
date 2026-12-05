package com.phillaws.app.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.phillaws.app.model.Law;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class BookmarkRepositoryTest extends DatabaseTestCase {

    private static final String PASSWORD = "secret123";
    private static final String FIRST_EMAIL = "ana@example.com";
    private static final String SECOND_EMAIL = "ben@example.com";

    private UserRepository users;
    private LawRepository laws;
    private BookmarkRepository bookmarks;

    @Before
    public void setUp() {
        users = new UserRepository(context);
        laws = new LawRepository(context);
        bookmarks = new BookmarkRepository(context);
    }

    @Test
    public void toggleAddsThenRemovesTheBookmark() {
        long userId = newUser(FIRST_EMAIL);
        long lawId = lawId("RA 9262");

        assertFalse(bookmarks.isBookmarked(userId, lawId));

        assertTrue("first toggle should save", bookmarks.toggle(userId, lawId));
        assertTrue(bookmarks.isBookmarked(userId, lawId));
        assertEquals(1, bookmarks.getSavedLaws(userId).size());
        assertEquals(1, countRows("bookmarks"));

        assertFalse("second toggle should remove", bookmarks.toggle(userId, lawId));
        assertFalse(bookmarks.isBookmarked(userId, lawId));
        assertTrue(bookmarks.getSavedLaws(userId).isEmpty());
        assertEquals(0, countRows("bookmarks"));
    }

    @Test
    public void savedListHoldsEachLawOnce() {
        long userId = newUser(FIRST_EMAIL);
        long lawId = lawId("RA 10173");

        bookmarks.toggle(userId, lawId);
        bookmarks.toggle(userId, lawId);   // remove
        bookmarks.toggle(userId, lawId);   // save again

        List<Law> saved = bookmarks.getSavedLaws(userId);
        assertEquals(1, saved.size());
        assertEquals(1, countRows("bookmarks"));
        assertEquals("RA 10173", saved.get(0).number);
        assertEquals("Data Privacy Act of 2012", saved.get(0).title);
    }

    @Test
    public void savedLawsAreIsolatedPerAccount() {
        long firstUser = newUser(FIRST_EMAIL);
        long secondUser = newUser(SECOND_EMAIL);
        long firstLaw = lawId("RA 9262");
        long secondLaw = lawId("RA 10931");

        bookmarks.toggle(firstUser, firstLaw);
        bookmarks.toggle(secondUser, secondLaw);
        assertEquals(2, countRows("bookmarks"));

        assertEquals(1, bookmarks.getSavedLaws(firstUser).size());
        assertEquals("RA 9262", bookmarks.getSavedLaws(firstUser).get(0).number);
        assertEquals(1, bookmarks.getSavedLaws(secondUser).size());
        assertEquals("RA 10931", bookmarks.getSavedLaws(secondUser).get(0).number);
        assertFalse(bookmarks.isBookmarked(secondUser, firstLaw));
    }

    @Test
    public void mostRecentlySavedLawComesFirst() throws InterruptedException {
        long userId = newUser(FIRST_EMAIL);
        long older = lawId("RA 9262");
        long newer = lawId("RA 10931");

        bookmarks.toggle(userId, older);
        Thread.sleep(20);
        bookmarks.toggle(userId, newer);

        List<Law> saved = bookmarks.getSavedLaws(userId);
        assertEquals(2, saved.size());
        assertEquals("RA 10931", saved.get(0).number);
        assertEquals("RA 9262", saved.get(1).number);
    }

    @Test
    public void deletingAnAccountRemovesItsBookmarks() {
        long userId = newUser(FIRST_EMAIL);
        bookmarks.toggle(userId, lawId("RA 9262"));

        SQLiteDatabase db = DatabaseHelper.getInstance(context).getWritableDatabase();
        assertEquals(1, db.delete("users", "id = ?", new String[]{String.valueOf(userId)}));

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM bookmarks WHERE user_id = ?",
                new String[]{String.valueOf(userId)});
        try {
            assertTrue(cursor.moveToFirst());
            assertEquals(0, cursor.getInt(0));
        } finally {
            cursor.close();
        }
        assertEquals(0, countRows("bookmarks"));
    }

    private long newUser(String email) {
        assertEquals(UserRepository.RegisterResult.SUCCESS, users.register(email, PASSWORD));
        long userId = users.authenticate(email, PASSWORD);
        assertTrue("user was not persisted", userId > 0);
        return userId;
    }

    private long lawId(String number) {
        for (Law law : laws.searchLaws(number)) {
            if (law.number.equals(number)) {
                return law.id;
            }
        }
        throw new AssertionError("Seeded law not found: " + number);
    }
}
