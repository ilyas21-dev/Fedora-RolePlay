package com.sampmobile.launcher.fedora.api;

public final class AdminOverview {
    public final ServerStatus server;
    public final double cpuPercent;
    public final long memoryUsedBytes;
    public final long memoryTotalBytes;
    public final long storageUsedBytes;
    public final long storageTotalBytes;

    public AdminOverview(ServerStatus server, double cpuPercent, long memoryUsedBytes,
                         long memoryTotalBytes, long storageUsedBytes, long storageTotalBytes) {
        if (server == null) throw new IllegalArgumentException("server is required");
        if (Double.isNaN(cpuPercent) || Double.isInfinite(cpuPercent)
                || cpuPercent < 0 || cpuPercent > 100) {
            throw new IllegalArgumentException("Invalid CPU percentage");
        }
        requireUsage(memoryUsedBytes, memoryTotalBytes, "memory");
        requireUsage(storageUsedBytes, storageTotalBytes, "storage");
        this.server = server;
        this.cpuPercent = cpuPercent;
        this.memoryUsedBytes = memoryUsedBytes;
        this.memoryTotalBytes = memoryTotalBytes;
        this.storageUsedBytes = storageUsedBytes;
        this.storageTotalBytes = storageTotalBytes;
    }

    private static void requireUsage(long used, long total, String name) {
        if (used < 0 || total < 0 || used > total) throw new IllegalArgumentException("Invalid " + name + " usage");
    }
}
