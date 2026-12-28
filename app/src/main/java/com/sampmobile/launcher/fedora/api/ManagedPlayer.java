package com.sampmobile.launcher.fedora.api;

public final class ManagedPlayer {
    public final String playerId;
    public final String displayName;
    public final boolean online;

    public ManagedPlayer(String playerId, String displayName, boolean online) {
        if (playerId == null || playerId.trim().isEmpty()) throw new IllegalArgumentException("playerId is required");
        if (displayName == null || displayName.trim().isEmpty()) throw new IllegalArgumentException("displayName is required");
        this.playerId = playerId;
        this.displayName = displayName;
        this.online = online;
    }
}
