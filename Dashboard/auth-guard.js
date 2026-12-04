
import {
    auth,
    onAuthStateChanged
} from "../Main%20Page/firebase.js";

onAuthStateChanged(auth, function(user) {
    if (!user || !user.emailVerified) {
        window.location.replace("../Main%20Page/index.html");
    }
});