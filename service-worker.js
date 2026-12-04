
const CACHE_NAME = "phillaws-v2";


const FILES_TO_CACHE = [
    "./manifest.json",
    "./icon.png",
    "./service-worker.js",

    "./Main%20Page/index.html",
    "./Main%20Page/register.html",
    "./Main%20Page/firebase.js",
    "./Main%20Page/register.js",
    "./Main%20Page/style.css",
    "./Main%20Page/script.js",

    "./Dashboard/dashboard.html",
    "./Dashboard/category.html",
    "./Dashboard/law-detail.html",
    "./Dashboard/auth-guard.js",
    "./Dashboard/style.css",
    "./Dashboard/script.js"
];

// INSTALL SERVICE WORKER
self.addEventListener("install", event => {
    event.waitUntil(
        caches.open(CACHE_NAME).then(cache => {
            return cache.addAll(FILES_TO_CACHE);
        })
    );

    self.skipWaiting();
});

// ACTIVATE SERVICE WORKER
self.addEventListener("activate", event => {
    event.waitUntil(
        caches.keys().then(keys => {
            return Promise.all(
                keys
                    .filter(key => key !== CACHE_NAME)
                    .map(key => caches.delete(key))
            );
        })
    );

    self.clients.claim();
});

// LOAD SAVED FILES
self.addEventListener("fetch", event => {
    if (event.request.method !== "GET") return;

    event.respondWith(
        caches.match(event.request).then(cachedFile => {
            if (cachedFile) {
                return cachedFile;
            }

            return fetch(event.request);
        })
    );
});
