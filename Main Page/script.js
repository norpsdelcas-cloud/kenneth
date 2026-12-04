
import {
    auth,
    signInWithEmailAndPassword,
    signOut
} from "./firebase.js";

// ===================================
// PHILLAWS LOGIN CONNECTION
// ===================================

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        if (!email || !password) {
            alert("Please enter your email and password.");
            return;
        }

        try {
            const userCredential = await signInWithEmailAndPassword(
                auth,
                email,
                password
            );

            if (!userCredential.user.emailVerified) {
                alert("Please verify your email before logging in. Check your inbox.");

                await signOut(auth);
                return;
            }

            window.location.href = "../Dashboard/dashboard.html";

        } catch (error) {
            console.error("Login error:", error);

            if (error.code === "auth/invalid-credential" ||
                error.code === "auth/user-not-found" ||
                error.code === "auth/wrong-password") {
                alert("Incorrect email or password.");
            } else if (error.code === "auth/invalid-email") {
                alert("Please enter a valid email address.");
            } else if (error.code === "auth/too-many-requests") {
                alert("Too many attempts. Please try again later.");
            } else {
                alert("Login failed: " + error.message);
            }
        }
    });
}

// ===================================
// REGISTRATION LINK
// ===================================

const registerLink = document.getElementById("registerLink");

if (registerLink) {
    registerLink.addEventListener("click", function(event) {
        event.preventDefault();
        window.location.href = "register.html";
    });
}
