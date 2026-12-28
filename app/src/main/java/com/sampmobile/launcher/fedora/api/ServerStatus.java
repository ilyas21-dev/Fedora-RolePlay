package com.sampmobile.launcher.fedora.api;

public final class ServerStatus {
    public final boolean online;
    public final int playersOnline;
    public final int playerCapacity;
    public final String gameMode;

    public ServerStatus(boolean online, int playersOnline, int playerCapacity, String gameMode) {
        if (playersOnline < 0 || playerCapacity < 0 || playersOnline > playerCapacity) {
            throw new IllegalArgumentException("Invalid player counts");
        }
        this.online = online;
        this.playersOnline = playersOnline;
        this.playerCapacity = playerCapacity;
        this.gameMode = gameMode == null ? "" : gameMode;
    }
}
