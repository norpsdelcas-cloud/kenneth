package com.phillaws.app.session;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import androidx.test.core.app.ApplicationProvider;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SessionManagerTest {

    private Context context;
    private SessionManager session;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        session = new SessionManager(context);
    }

    @Test
    public void startsSignedOut() {
        assertFalse(session.isLoggedIn());
        assertEquals(-1L, session.getUserId());
    }

    @Test
    public void startingASessionPersistsAcrossInstances() {
        session.start(42L);

        assertTrue(session.isLoggedIn());
        assertEquals(42L, session.getUserId());

        SessionManager reloaded = new SessionManager(context);
        assertTrue(reloaded.isLoggedIn());
        assertEquals(42L, reloaded.getUserId());
    }

    @Test
    public void clearingASessionSignsTheUserOut() {
        session.start(7L);
        session.clear();

        assertFalse(session.isLoggedIn());
        assertEquals(-1L, session.getUserId());
    }
}
