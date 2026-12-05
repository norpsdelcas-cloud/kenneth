package com.phillaws.app.model;

/**
 * A law category shown on the dashboard grid.
 */
public class Category {

    public final long id;
    public final String name;
    public final String icon;
    public final String description;

    public Category(long id, String name, String icon, String description) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.description = description;
    }
}
