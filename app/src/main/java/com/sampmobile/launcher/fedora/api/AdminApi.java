package com.sampmobile.launcher.fedora.api;

import java.util.List;

/**
 * Admin operations are deliberately separate from PlayerApi and require a backend-issued
 * session on every call. The eventual backend must authorize each request independently.
 */
public interface AdminApi {
    void getOverview(AdminSession session, ApiCallback<AdminOverview> callback);
    void getPlayers(AdminSession session, ApiCallback<List<ManagedPlayer>> callback);
    void getResources(AdminSession session, ApiCallback<ResourceManifest> callback);
    void getConsoleOutput(AdminSession session, ApiCallback<List<ServerLogEntry>> callback);
    void getBackups(AdminSession session, ApiCallback<List<BackupRecord>> callback);
}
