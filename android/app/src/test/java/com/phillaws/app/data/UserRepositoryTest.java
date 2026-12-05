package com.phillaws.app.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;

import com.phillaws.app.util.Passwords;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Locale;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UserRepositoryTest extends DatabaseTestCase {

    private static final String PASSWORD = "secret123";
    private static final String EMAIL = "ana@example.com";

    private UserRepository users;

    @Before
    public void setUp() {
        users = new UserRepository(context);
    }

    @Test
    public void startsFromAnEmptySeededDatabase() {
        assertEquals(0, countRows("users"));
        assertEquals(0, countRows("bookmarks"));
        assertEquals(5, countRows("categories"));
        assertEquals(6, countRows("laws"));
    }

    @Test
    public void aResetDiscardsEarlierRowsAndReseeds() {
        assertEquals(UserRepository.RegisterResult.SUCCESS, users.register(EMAIL, PASSWORD));
        assertEquals(1, countRows("users"));

        DatabaseHelper.resetForTests(context);

        assertEquals(0, countRows("users"));
        assertEquals(5, countRows("categories"));
        assertEquals(6, countRows("laws"));
    }

    @Test
    public void registersThenAuthenticates() {
        assertEquals(UserRepository.RegisterResult.SUCCESS, users.register(EMAIL, PASSWORD));

        long userId = users.authenticate(EMAIL, PASSWORD);
        assertTrue("expected a stored user id", userId > 0);
        assertEquals(userId, users.authenticate(EMAIL, PASSWORD));
        assertEquals(1, countRows("users"));
    }

    @Test
    public void emailIsNormalisedForRegistrationAndLogin() {
        assertEquals(UserRepository.RegisterResult.SUCCESS,
                users.register("  " + EMAIL.toUpperCase(Locale.US) + "  ", PASSWORD));

        assertTrue(users.authenticate(EMAIL, PASSWORD) > 0);
        assertTrue(users.authenticate(EMAIL.toUpperCase(Locale.US), PASSWORD) > 0);
        assertEquals(1, countRows("users"));
    }

    @Test
    public void duplicateEmailIsRejected() {
        assertEquals(UserRepository.RegisterResult.SUCCESS, users.register(EMAIL, PASSWORD));

        assertEquals(UserRepository.RegisterResult.EMAIL_TAKEN,
                users.register(EMAIL, "another1"));
        assertEquals(UserRepository.RegisterResult.EMAIL_TAKEN,
                users.register(" " + EMAIL.toUpperCase(Locale.US) + " ", "another1"));
        assertEquals("duplicates must not be stored", 1, countRows("users"));
    }

    @Test
    public void invalidEmailIsRejected() {
        assertEquals(UserRepository.RegisterResult.INVALID_EMAIL,
                users.register("not-an-email", PASSWORD));
        assertEquals(UserRepository.RegisterResult.INVALID_EMAIL,
                users.register("", PASSWORD));
        assertEquals(0, countRows("users"));
    }

    @Test
    public void shortPasswordIsRejected() {
        assertEquals(UserRepository.RegisterResult.WEAK_PASSWORD,
                users.register(EMAIL, "12345"));
        assertEquals(0, countRows("users"));
    }

    @Test
    public void wrongPasswordAndUnknownUserReturnMinusOne() {
        assertEquals(UserRepository.RegisterResult.SUCCESS, users.register(EMAIL, PASSWORD));

        assertEquals(-1L, users.authenticate(EMAIL, "wrong-password"));
        assertEquals(-1L, users.authenticate("nobody@example.com", PASSWORD));
        assertEquals(-1L, users.authenticate("still-not-an-email", PASSWORD));
        assertEquals(1, countRows("users"));
    }

    @Test
    public void passwordIsStoredOnlyAsASaltedHash() {
        assertEquals(UserRepository.RegisterResult.SUCCESS, users.register(EMAIL, PASSWORD));

        Cursor cursor = DatabaseHelper.getInstance(context)
                .getReadableDatabase()
                .rawQuery("SELECT password_hash, salt FROM users WHERE email = ?",
                        new String[]{EMAIL});
        try {
            assertTrue("user row missing", cursor.moveToFirst());
            String hash = cursor.getString(0);
            String salt = cursor.getString(1);

            assertNotEquals(PASSWORD, hash);
            assertFalse(hash.contains(PASSWORD));
            assertFalse(salt.isEmpty());
            assertEquals(Passwords.hash(PASSWORD, salt), hash);
        } finally {
            cursor.close();
        }
    }
}
