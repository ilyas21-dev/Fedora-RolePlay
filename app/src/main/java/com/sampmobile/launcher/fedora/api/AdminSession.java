package com.sampmobile.launcher.fedora.api;

import java.util.Arrays;

/** In-memory admin authorization issued by the backend; never persist or log this object. */
public final class AdminSession implements AutoCloseable {
    private char[] accessToken;

    AdminSession(char[] accessToken) {
        if (accessToken == null || accessToken.length == 0) throw new IllegalArgumentException("accessToken is required");
        this.accessToken = accessToken.clone();
    }

    synchronized char[] copyAccessToken() {
        if (accessToken == null) throw new IllegalStateException("Session is closed");
        return accessToken.clone();
    }

    @Override
    public synchronized void close() {
        if (accessToken != null) {
            Arrays.fill(accessToken, '\0');
            accessToken = null;
        }
    }

    @Override
    public String toString() {
        return "AdminSession{redacted}";
    }
}
