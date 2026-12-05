package com.phillaws.app.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

/**
 * Bundled law content, converted from the JavaScript dataset in the web app
 * so the app works entirely offline.
 */
final class SeedData {

    private SeedData() {
    }

    static void insert(SQLiteDatabase db) {
        long criminal = category(db, "Criminal Laws", "⚖️", "Crimes and penalties", 1);
        long humanRights = category(db, "Human Rights", "🛡️", "Rights and protection", 2);
        long labor = category(db, "Labor Laws", "💼", "Workers and employment", 3);
        long environment = category(db, "Environmental Laws", "🌿", "Nature and environment", 4);
        long education = category(db, "Education Laws", "🎓", "Students and schools", 5);

        law(db, criminal, "RA 9262",
                "Anti-Violence Against Women and Their Children Act of 2004",
                2004,
                "A law that protects women and their children from physical, sexual, psychological, and economic abuse by persons covered under the Act.",
                "To protect women and children from violence, provide legal remedies, and hold offenders accountable.",
                "This law provides protection for women and their children against different forms of abuse committed by persons covered by the Act.",
                "March 8, 2004",
                "See official legal source",
                "June 2004",
                "Penalties depend on the specific prohibited act under the law. Consult the official text for the applicable penalty.",
                "https://lawphil.net/statutes/repacts/ra2004/ra_9262_2004.html",
                true,
                "Recognizes different forms of abuse.",
                "Provides Barangay, Temporary, and Permanent Protection Orders.",
                "Establishes government responsibilities in assisting victims.");

        law(db, humanRights, "RA 7438",
                "Rights of Persons Arrested, Detained or Under Custodial Investigation",
                1992,
                "A law that protects the rights of people who are arrested, detained, or questioned during a criminal investigation.",
                "To protect human dignity and prevent violations of the rights of persons under custodial investigation.",
                "This law requires authorities to respect the rights of arrested and detained individuals, including their right to remain silent and obtain legal assistance.",
                "April 27, 1992",
                "See official legal source",
                "See official legal source",
                "The law provides penalties for violations of the rights and requirements established under the Act. Consult the official text for details.",
                "https://lawphil.net/statutes/repacts/ra1992/ra_7438_1992.html",
                false,
                "Protects the right to remain silent.",
                "Provides the right to competent and independent legal counsel.",
                "Requires authorities to explain a person's rights in a language they understand.");

        law(db, humanRights, "RA 10173",
                "Data Privacy Act of 2012",
                2012,
                "A law that protects the privacy of individuals and regulates the processing of personal information in the Philippines.",
                "To protect personal data and ensure the free flow of information while safeguarding the privacy of individuals.",
                "This law requires organizations to handle personal information responsibly and gives individuals rights over their own data.",
                "August 15, 2012",
                "See official legal source",
                "See official legal source",
                "The Act provides penalties for unauthorized processing, access, and breach of personal information. Consult the official text for details.",
                "https://lawphil.net/statutes/repacts/ra2012/ra_10173_2012.html",
                true,
                "Creates the National Privacy Commission.",
                "Requires consent and transparency when processing personal data.",
                "Grants the right to access, correct, and object to the processing of personal data.");

        law(db, labor, "RA 10911",
                "Anti-Age Discrimination in Employment Act",
                2016,
                "A law that prohibits discrimination against individuals in employment because of their age.",
                "To promote equal employment opportunities regardless of age.",
                "This law helps protect job applicants and employees from unfair treatment based on age, subject to the exceptions provided by law.",
                "July 21, 2016",
                "See official legal source",
                "See official legal source",
                "The Act establishes penalties for prohibited age discrimination. Consult the official text for the applicable penalties.",
                "https://lawphil.net/statutes/repacts/ra2016/ra_10911_2016.html",
                false,
                "Prohibits arbitrary age requirements in job advertisements.",
                "Protects applicants from age-based rejection.",
                "Promotes equal treatment in employment opportunities.");

        law(db, environment, "RA 9003",
                "Ecological Solid Waste Management Act of 2000",
                2000,
                "A law that establishes a systematic and environmentally responsible program for managing solid waste.",
                "To protect public health and the environment through proper waste management.",
                "This law encourages proper waste segregation, recycling, composting, and responsible disposal of garbage.",
                "January 26, 2001",
                "See official legal source",
                "See official legal source",
                "The Act provides different penalties depending on the prohibited waste management activity.",
                "https://lawphil.net/statutes/repacts/ra2001/ra_9003_2001.html",
                false,
                "Encourages waste segregation at the source.",
                "Promotes recycling, composting, and waste reduction.",
                "Requires local government solid waste management programs.");

        law(db, education, "RA 10931",
                "Universal Access to Quality Tertiary Education Act",
                2017,
                "A law that provides free tuition and other school fee benefits in qualified public higher education institutions.",
                "To make quality tertiary education more accessible to Filipino students.",
                "This law provides eligible Filipino students with access to free tuition and other school fee benefits in qualified public higher education institutions and other covered institutions.",
                "August 3, 2017",
                "See official legal source",
                "See official legal source",
                "Consult the official law for its applicable rules and consequences.",
                "https://lawphil.net/statutes/repacts/ra2017/ra_10931_2017.html",
                false,
                "Provides free higher education in qualified public institutions.",
                "Establishes the Tertiary Education Subsidy.",
                "Supports eligible students in public technical-vocational institutions.");
    }

    private static long category(SQLiteDatabase db,
                                 String name,
                                 String icon,
                                 String description,
                                 int sortOrder) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("icon", icon);
        values.put("description", description);
        values.put("sort_order", sortOrder);
        return db.insertOrThrow("categories", null, values);
    }

    private static void law(SQLiteDatabase db,
                            long categoryId,
                            String number,
                            String title,
                            int year,
                            String description,
                            String purpose,
                            String explanation,
                            String approved,
                            String published,
                            String effectivity,
                            String penalties,
                            String source,
                            boolean featured,
                            String... provisions) {
        ContentValues values = new ContentValues();
        values.put("category_id", categoryId);
        values.put("number", number);
        values.put("title", title);
        values.put("year", year);
        values.put("description", description);
        values.put("purpose", purpose);
        values.put("explanation", explanation);
        values.put("approved", approved);
        values.put("published", published);
        values.put("effectivity", effectivity);
        values.put("penalties", penalties);
        values.put("source", source);
        values.put("featured", featured ? 1 : 0);

        long lawId = db.insertOrThrow("laws", null, values);

        for (int i = 0; i < provisions.length; i++) {
            ContentValues provision = new ContentValues();
            provision.put("law_id", lawId);
            provision.put("body", provisions[i]);
            provision.put("sort_order", i);
            db.insertOrThrow("provisions", null, provision);
        }
    }
}
