package com.sampmobile.launcher.fedora.api;

public final class ApiFailure {
    public final String code;
    public final String message;

    public ApiFailure(String code, String message) {
        if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("code is required");
        if (message == null || message.trim().isEmpty()) throw new IllegalArgumentException("message is required");
        this.code = code;
        this.message = message;
    }
}
