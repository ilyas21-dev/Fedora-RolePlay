package com.sampmobile.launcher.fedora.api;

public final class PlayerAccount {
    public final String accountId;
    public final String displayName;

    public PlayerAccount(String accountId, String displayName) {
        if (accountId == null || accountId.trim().isEmpty()) throw new IllegalArgumentException("accountId is required");
        if (displayName == null || displayName.trim().isEmpty()) throw new IllegalArgumentException("displayName is required");
        this.accountId = accountId;
        this.displayName = displayName;
    }
}
