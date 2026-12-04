import {
    auth,
    createUserWithEmailAndPassword,
    sendEmailVerification
} from "./firebase.js";

// PHILLAWS REGISTRATION
const registerForm = document.getElementById("registerForm");

registerForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    if (password.length < 6) {
        alert("Password must be at least 6 characters.");
        return;
    }

    if (password !== confirmPassword) {
        alert("Passwords do not match.");
        return;
    }

    try {
        const userCredential = await createUserWithEmailAndPassword(
            auth,
            email,
            password
        );

        await sendEmailVerification(userCredential.user);

        alert(
            "Account created successfully! Please check your email and verify your account."
        );

        window.location.href = "index.html";

    } catch (error) {
        console.error("Registration error:", error);

        if (error.code === "auth/email-already-in-use") {
            alert("This email is already registered.");
        } else if (error.code === "auth/invalid-email") {
            alert("Please enter a valid email address.");
        } else if (error.code === "auth/weak-password") {
            alert("Please choose a stronger password.");
        } else {
            alert("Registration failed: " + error.message);
        }
    }
});
