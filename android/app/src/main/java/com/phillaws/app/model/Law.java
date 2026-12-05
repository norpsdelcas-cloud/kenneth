package com.phillaws.app.model;

/**
 * A Republic Act loaded from the local SQLite database.
 */
public class Law {

    public final long id;
    public final String number;
    public final String title;
    public final int year;
    public final String description;
    public final String purpose;
    public final String explanation;
    public final String approved;
    public final String published;
    public final String effectivity;
    public final String penalties;
    public final String source;

    public Law(long id,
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
               String source) {
        this.id = id;
        this.number = number;
        this.title = title;
        this.year = year;
        this.description = description;
        this.purpose = purpose;
        this.explanation = explanation;
        this.approved = approved;
        this.published = published;
        this.effectivity = effectivity;
        this.penalties = penalties;
        this.source = source;
    }
}
