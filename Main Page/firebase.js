
import { initializeApp } from "https://www.gstatic.com/firebasejs/13.4.0/firebase-app.js";

import {
    getAuth,
    createUserWithEmailAndPassword,
    signInWithEmailAndPassword,
    signOut,
    onAuthStateChanged,
    sendEmailVerification
} from "https://www.gstatic.com/firebasejs/13.4.0/firebase-auth.js";

const firebaseConfig = {
    apiKey: "AIzaSyCUvVzdBG-OS2zdvzW3r2PUqZNwh2Mrfdw",
    authDomain: "phillaws-7d8cd.firebaseapp.com",
    projectId: "phillaws-7d8cd",
    storageBucket: "phillaws-7d8cd.firebasestorage.app",
    messagingSenderId: "323635880711",
    appId: "1:323635880711:web:b8ae5ee5b6381782f31ba2"
};

const app = initializeApp(firebaseConfig);
const auth = getAuth(app);

export {
    auth,
    createUserWithEmailAndPassword,
    signInWithEmailAndPassword,
    signOut,
    onAuthStateChanged,
    sendEmailVerification
};
