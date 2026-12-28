package com.sampmobile.launcher.fedora.api;

public final class Announcement {
    public final String id;
    public final String title;
    public final String body;
    public final long publishedAtEpochSeconds;

    public Announcement(String id, String title, String body, long publishedAtEpochSeconds) {
        this.id = required(id, "id");
        this.title = required(title, "title");
        this.body = required(body, "body");
        if (publishedAtEpochSeconds < 0) throw new IllegalArgumentException("Invalid published time");
        this.publishedAtEpochSeconds = publishedAtEpochSeconds;
    }

    private static String required(String value, String name) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(name + " is required");
        return value;
    }
}
