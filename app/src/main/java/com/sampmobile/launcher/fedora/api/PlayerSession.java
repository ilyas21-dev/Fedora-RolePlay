package com.sampmobile.launcher.fedora.api;

import java.util.Arrays;

/** Short-lived, in-memory player session issued by the backend. */
public final class PlayerSession implements AutoCloseable {
    private char[] accessToken;

    PlayerSession(char[] accessToken) {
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
        return "PlayerSession{redacted}";
    }
}
