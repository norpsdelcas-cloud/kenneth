package com.phillaws.app.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.util.Base64;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PasswordsTest {

    private static final String PASSWORD = "secret123";

    @Test
    public void newSaltIsRandomAndFullLength() {
        String first = Passwords.newSalt();
        String second = Passwords.newSalt();

        assertNotEquals(first, second);
        assertEquals(16, Base64.decode(first, Base64.NO_WRAP).length);
    }

    @Test
    public void hashIsStableForTheSameSalt() {
        String salt = Passwords.newSalt();
        assertEquals(Passwords.hash(PASSWORD, salt), Passwords.hash(PASSWORD, salt));
    }

    @Test
    public void hashDiffersForDifferentSalts() {
        assertNotEquals(
                Passwords.hash(PASSWORD, Passwords.newSalt()),
                Passwords.hash(PASSWORD, Passwords.newSalt()));
    }

    @Test
    public void hashDoesNotContainThePlaintext() {
        String hash = Passwords.hash(PASSWORD, Passwords.newSalt());

        assertNotNull(hash);
        assertNotEquals(PASSWORD, hash);
        assertFalse(hash.contains(PASSWORD));
    }

    @Test
    public void verifyAcceptsTheCorrectPassword() {
        String salt = Passwords.newSalt();
        assertTrue(Passwords.verify(PASSWORD, salt, Passwords.hash(PASSWORD, salt)));
    }

    @Test
    public void verifyRejectsWrongOrMissingInput() {
        String salt = Passwords.newSalt();
        String hash = Passwords.hash(PASSWORD, salt);

        assertFalse(Passwords.verify("wrong-password", salt, hash));
        assertFalse(Passwords.verify(PASSWORD, salt, null));
        assertFalse(Passwords.verify(PASSWORD, salt, "not-a-hash"));
    }

    @Test
    public void unreadableSaltReturnsNullInsteadOfThrowing() {
        assertNull(Passwords.hash(PASSWORD, "!!! not base64 !!!"));
        assertFalse(Passwords.verify(PASSWORD, "!!! not base64 !!!", "any"));
    }
}
