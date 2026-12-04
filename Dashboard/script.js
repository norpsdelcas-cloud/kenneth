
import {
    auth,
    signOut
} from "../Main%20Page/firebase.js";

// ==========================================
// PHILLAWS - REPUBLIC ACT DATABASE
// ==========================================

const lawData = {

    "Criminal Laws": [
        {
            number: "RA 9262",
            title: "Anti-Violence Against Women and Their Children Act of 2004",
            year: "2004",

            description:
                "A law that protects women and their children from physical, sexual, psychological, and economic abuse by persons covered under the Act.",

            purpose:
                "To protect women and children from violence, provide legal remedies, and hold offenders accountable.",

            explanation:
                "This law provides protection for women and their children against different forms of abuse committed by persons covered by the Act.",

            approved: "March 8, 2004",
            published: "See official legal source",
            effectivity: "June 2004",

            keyInformation: [
                "Recognizes different forms of abuse.",
                "Provides Barangay, Temporary, and Permanent Protection Orders.",
                "Establishes government responsibilities in assisting victims."
            ],

            penalties:
                "Penalties depend on the specific prohibited act under the law. Consult the official text for the applicable penalty.",

            source:
                "https://lawphil.net/statutes/repacts/ra2004/ra_9262_2004.html"
        }
    ],

    "Human Rights": [
        {
            number: "RA 7438",
            title: "Rights of Persons Arrested, Detained or Under Custodial Investigation",
            year: "1992",

            description:
                "A law that protects the rights of people who are arrested, detained, or questioned during a criminal investigation.",

            purpose:
                "To protect human dignity and prevent violations of the rights of persons under custodial investigation.",

            explanation:
                "This law requires authorities to respect the rights of arrested and detained individuals, including their right to remain silent and obtain legal assistance.",

            approved: "April 27, 1992",
            published: "See official legal source",
            effectivity: "See official legal source",

            keyInformation: [
                "Protects the right to remain silent.",
                "Provides the right to competent and independent legal counsel.",
                "Requires authorities to explain a person's rights in a language they understand."
            ],

            penalties:
                "The law provides penalties for violations of the rights and requirements established under the Act. Consult the official text for details.",

            source:
                "https://lawphil.net/statutes/repacts/ra1992/ra_7438_1992.html"
        }
    ],

    "Labor Laws": [
        {
            number: "RA 10911",
            title: "Anti-Age Discrimination in Employment Act",
            year: "2016",

            description:
                "A law that prohibits discrimination against individuals in employment because of their age.",

            purpose:
                "To promote equal employment opportunities regardless of age.",

            explanation:
                "This law helps protect job applicants and employees from unfair treatment based on age, subject to the exceptions provided by law.",

            approved: "July 21, 2016",
            published: "See official legal source",
            effectivity: "See official legal source",

            keyInformation: [
                "Prohibits arbitrary age requirements in job advertisements.",
                "Protects applicants from age-based rejection.",
                "Promotes equal treatment in employment opportunities."
            ],

            penalties:
                "The Act establishes penalties for prohibited age discrimination. Consult the official text for the applicable penalties.",

            source:
                "https://lawphil.net/statutes/repacts/ra2016/ra_10911_2016.html"
        }
    ],

    "Environmental Laws": [
        {
            number: "RA 9003",
            title: "Ecological Solid Waste Management Act of 2000",
            year: "2000",

            description:
                "A law that establishes a systematic and environmentally responsible program for managing solid waste.",

            purpose:
                "To protect public health and the environment through proper waste management.",

            explanation:
                "This law encourages proper waste segregation, recycling, composting, and responsible disposal of garbage.",

            approved: "January 26, 2001",
            published: "See official legal source",
            effectivity: "See official legal source",

            keyInformation: [
                "Encourages waste segregation at the source.",
                "Promotes recycling, composting, and waste reduction.",
                "Requires local government solid waste management programs."
            ],

            penalties:
                "The Act provides different penalties depending on the prohibited waste management activity.",

            source:
                "https://lawphil.net/statutes/repacts/ra2001/ra_9003_2001.html"
        }
    ],

    "Education Laws": [
        {
            number: "RA 10931",
            title: "Universal Access to Quality Tertiary Education Act",
            year: "2017",

            description:
                "A law that provides free tuition and other school fee benefits in qualified public higher education institutions.",

            purpose:
                "To make quality tertiary education more accessible to Filipino students.",

            explanation:
                "This law provides eligible Filipino students with access to free tuition and other school fee benefits in qualified public higher education institutions and other covered institutions.",

            approved: "August 3, 2017",
            published: "See official legal source",
            effectivity: "See official legal source",

            keyInformation: [
                "Provides free higher education in qualified public institutions.",
                "Establishes the Tertiary Education Subsidy.",
                "Supports eligible students in public technical-vocational institutions."
            ],

            penalties:
                "Consult the official law for its applicable rules and consequences.",

            source:
                "https://lawphil.net/statutes/repacts/ra2017/ra_10931_2017.html"
        }
    ]

};


// ==========================================
// FIND A REPUBLIC ACT
// ==========================================

function findLaw(lawNumber) {

    for (const category in lawData) {

        const law = lawData[category].find(
            item => item.number === lawNumber
        );

        if (law) {
            return law;
        }
    }

    return null;
}


// ==========================================
// DASHBOARD CATEGORY NAVIGATION
// ==========================================

function openCategory(category) {

    window.location.href =
        "category.html?category=" +
        encodeURIComponent(category);
}

window.openCategory = openCategory;


// ==========================================
// OPEN LAW DETAILS
// ==========================================

function showLaw(lawNumber) {

    window.location.href =
        "law-detail.html?law=" +
        encodeURIComponent(lawNumber);
}

window.showLaw = showLaw;


// ==========================================
// CATEGORY PAGE DISPLAY
// ==========================================

const categoryTitle =
    document.getElementById("categoryTitle");

const lawList =
    document.getElementById("lawList");

const lawCount =
    document.getElementById("lawCount");

if (categoryTitle && lawList) {

    const params =
        new URLSearchParams(window.location.search);

    const category =
        params.get("category");

    const laws =
        lawData[category] || [];

    categoryTitle.textContent =
        category || "Law Category";

    if (lawCount) {
        lawCount.textContent =
            laws.length + " Republic Act(s)";
    }

    lawList.innerHTML = "";

    if (laws.length === 0) {

        lawList.textContent =
            "No Republic Acts available yet.";

    } else {

        laws.forEach(law => {

            const card =
                document.createElement("div");

            card.className = "featured-card";

            const label =
                document.createElement("span");

            label.className = "featured-label";
            label.textContent = "REPUBLIC ACT";

            const number =
                document.createElement("h3");

            number.textContent = law.number;

            const title =
                document.createElement("p");

            title.textContent = law.title;

            const year =
                document.createElement("p");

            year.textContent =
                "Year: " + law.year;

            year.style.marginTop = "10px";

            const button =
                document.createElement("button");

            button.textContent = "View Law →";

            button.addEventListener("click", function() {
                showLaw(law.number);
            });

            card.append(
                label,
                number,
                title,
                year,
                button
            );

            lawList.appendChild(card);

        });
    }
}


// ==========================================
// LAW DETAILS PAGE DISPLAY
// ==========================================

const detailNumber =
    document.getElementById("detailNumber");

if (detailNumber) {

    const params =
        new URLSearchParams(window.location.search);

    const lawNumber =
        params.get("law");

    const law =
        findLaw(lawNumber);

    const detailTitle =
        document.getElementById("detailTitle");

    const detailDescription =
        document.getElementById("detailDescription");

    const detailExplanation =
        document.getElementById("detailExplanation");

    const detailApproved =
        document.getElementById("detailApproved");

    const detailPublished =
        document.getElementById("detailPublished");

    const detailEffectivity =
        document.getElementById("detailEffectivity");

    const detailProvisions =
        document.getElementById("detailProvisions");

    const detailPenalties =
        document.getElementById("detailPenalties");

    const officialSource =
        document.getElementById("officialSource");


    if (law) {

        detailNumber.textContent =
            law.number;

        detailTitle.textContent =
            law.title;

        detailDescription.textContent =
            law.description;

        detailExplanation.textContent =
            law.explanation + " " + law.purpose;

        detailApproved.textContent =
            "Date Approved: " + law.approved;

        detailPublished.textContent =
            "Date Published: " + law.published;

        detailEffectivity.textContent =
            "Effectivity: " + law.effectivity;

        detailPenalties.textContent =
            law.penalties;

        detailProvisions.innerHTML = "";

        law.keyInformation.forEach(item => {

            const li =
                document.createElement("li");

            li.textContent = item;

            detailProvisions.appendChild(li);

        });

        officialSource.href =
            law.source;

    } else {

        detailNumber.textContent =
            "Law Not Found";

        detailTitle.textContent =
            "This Republic Act is not yet available.";

        detailDescription.textContent =
            "The requested law is not currently included in the PhilLaws database.";

        detailExplanation.textContent = "";
        detailApproved.textContent = "";
        detailPublished.textContent = "";
        detailEffectivity.textContent = "";
        detailProvisions.innerHTML = "";

        detailPenalties.textContent = "";

        officialSource.href = "#";
    }
}


// ==========================================
// LOGOUT FUNCTION
// ==========================================

async function logout() {

    if (confirm("Are you sure you want to log out?")) {

        try {

            await signOut(auth);

            window.location.href =
                "../Main%20Page/index.html";

        } catch (error) {

            console.error("Logout error:", error);

            alert(
                "Unable to log out. Please try again."
            );
        }
    }
}

window.logout = logout;


// ==========================================
// DASHBOARD SEARCH
// ==========================================

function showSearch() {

    const search =
        document.getElementById("lawSearch");

    if (search) {
        search.focus();
    }
}

window.showSearch = showSearch;


// ==========================================
// BOOKMARKS
// ==========================================

function showBookmarks() {

    alert(
        "Your saved Republic Acts will appear here soon!"
    );
}

window.showBookmarks = showBookmarks;


// ==========================================
// ABOUT PHILLAWS
// ==========================================

function showAbout() {

    alert(
        "PhilLaws\n" +
        "Philippine Law Information System\n\n" +
        "Learn and understand Philippine Republic Acts."
    );
}

window.showAbout = showAbout;


// ==========================================
// SEARCH CATEGORY CARDS
// ==========================================

const searchInput =
    document.getElementById("lawSearch");

if (searchInput) {

    searchInput.addEventListener("input", function() {

        const query =
            this.value.toLowerCase().trim();

        document.querySelectorAll(".category-card")
            .forEach(card => {

                const content =
                    card.textContent.toLowerCase();

                card.style.display =
                    content.includes(query) ? "" : "none";
            });
    });
}
